#!/usr/bin/env python3
"""Approved Google Play production edits, isolated from the legacy closed-test path."""

from __future__ import annotations

import argparse
import hashlib
import os
import re
import sys
from contextlib import suppress
from pathlib import Path
from typing import Any

import android_release_notes as notes
import android_store_delivery as public
import httpx
import store_delivery as core

ENVIRONMENT = "google-play-production"
RELEASE_STATUSES = frozenset({"draft", "completed", "inProgress", "halted"})
VERSION_NAME, VERSION_CODE = notes.PRODUCTION_VERSION
ARTIFACT_STEM = f"TalentForge-{VERSION_NAME}-{VERSION_CODE}"
RELEASE_LABEL = f"{VERSION_NAME} ({VERSION_CODE})"
JOURNAL_TAG = f"play-production-{VERSION_CODE}"


def release_notes(repo: Path, gate: dict[str, Any], revision: str | None = None) -> dict[str, str]:
    name, code = notes.require_production(gate["android"])
    return notes.load(repo, name, code, tuple(notes.LIMITS), revision=revision)


def prepare(gate: dict[str, Any], directory: Path, repo: Path) -> dict[str, Any]:
    localized = release_notes(repo, gate)
    apk = directory / f"{ARTIFACT_STEM}.apk"
    aab = directory / f"{ARTIFACT_STEM}.aab"
    check = core.check_android_release(
        gate=gate,
        apk=apk,
        aab=aab,
        apk_report=core.read_json_object(directory / "apk-report.json"),
        aab_report=core.read_json_object(directory / "aab-report.json"),
    )
    return {
        "schema": "talentforge-play-production/1",
        "sourceSha": gate["sourceSha"],
        "workflowSha": gate["workflowSha"],
        "applicationId": core.APPLICATION_ID,
        "versionName": VERSION_NAME,
        "versionCode": VERSION_CODE,
        "apkSha256": core.file_sha256(apk),
        "aabSha256": core.file_sha256(aab),
        "releaseNotes": localized,
        "check": check,
    }


def digest(manifest: dict[str, Any]) -> str:
    return hashlib.sha256(public.canonical(manifest)).hexdigest()


def release_name(manifest: dict[str, Any]) -> str:
    # Stay below the Console release-name bound; full identity remains in the journal.
    return f"TalentForge {RELEASE_LABEL} " + digest(manifest)[:24]


def require_approval(github: public.GitHub, run_id: int) -> None:
    github.require_protected_approval(ENVIRONMENT)
    environment = public.obj(github.call("GET", "environments/" + ENVIRONMENT))
    eid = public.integer(environment.get("id"), minimum=1)
    reviews = public.items(github.call("GET", f"actions/runs/{run_id}/approvals"))
    owner = github.repository.split("/")[0].lower()
    matching = [
        r for r in reviews if any(e.get("id") == eid for e in public.items(r.get("environments")))
    ]
    if (
        not matching
        or any(r.get("state") == "rejected" for r in matching)
        or not any(
            r.get("state") == "approved"
            and public.obj(r.get("user")).get("login", "").lower() == owner
            for r in matching
        )
    ):
        raise public.DeliveryError("GATE", "repository owner has not approved Production")


class ProductionPlay(core.GooglePlay):
    """Preserve wire types before parsing; the legacy closed-test reader is unchanged."""

    def bundle_identity(self, body: Any) -> tuple[int, str]:
        value = public.obj(body)
        if set(value) - {"versionCode", "sha256", "sha1"}:
            raise public.DeliveryError("CONTRACT", "unknown Play upload response fields")
        code = public.integer(value.get("versionCode"), minimum=1)
        sha = public.string(value.get("sha256"))
        if not public.HASH.fullmatch(sha):
            raise public.DeliveryError("CONTRACT", "invalid Play upload digest")
        return code, sha

    def state(self, edit: str) -> core.PlayState:
        binaries = []
        for resource in ("bundles", "apks"):
            body = public.obj(self._call("GET", f"edits/{edit}/{resource}", retry=True).json())
            if set(body) - {"kind", resource}:
                raise public.DeliveryError("CONTRACT", "unknown Play binary response fields")
            rows = public.items(body.get(resource, []))
            parsed = {}
            for row in rows:
                allowed = (
                    {"versionCode", "sha1", "sha256"}
                    if resource == "bundles"
                    else {"versionCode", "binary"}
                )
                if set(row) - allowed:
                    raise public.DeliveryError("CONTRACT", "unknown Play binary fields")
                code = public.integer(row.get("versionCode"), minimum=1)
                if code in parsed:
                    raise public.DeliveryError("CONTRACT", "duplicate Play binary code")
                binary = row if resource == "bundles" else public.obj(row.get("binary"))
                parsed[code] = public.string(binary.get("sha256"))
            binaries.append(parsed)
        response = self._call("GET", f"edits/{edit}/tracks", retry=True)
        try:
            body = public.obj(response.json())
        except ValueError:
            raise public.DeliveryError("CONTRACT", "invalid Google Play tracks JSON") from None
        if set(body) - {"kind", "tracks"}:
            raise public.DeliveryError("CONTRACT", "unknown/incomplete Play tracks response")
        tracks = {}
        for row in public.items(body.get("tracks", [])):
            track = public.string(row.get("track"))
            if set(row) - {"track", "releases"} or track in tracks:
                raise public.DeliveryError("CONTRACT", "unknown/duplicate Play track")
            try:
                tracks[track] = public.items(row.get("releases", []))
            except public.DeliveryError:
                raise track_refusal("CONTRACT", track, None, "malformed release array") from None
        state = core.PlayState(binaries[0], binaries[1], tracks)
        validate_state(state)
        return state


def track_refusal(kind: str, track: str, status: Any, reason: str) -> public.DeliveryError:
    """Only public track/status identifiers and fixed reasons may enter reports/logs."""
    known_tracks = {"production", "alpha", "beta", "internal"}
    safe_track = (
        track
        if track in known_tracks or track in {"wear:" + name for name in known_tracks}
        else "<custom>"
    )
    if isinstance(status, str) and status in RELEASE_STATUSES | {"statusUnspecified"}:
        safe_status = status
    else:
        safe_status = "<missing>" if status is None else "<invalid>"
    return public.DeliveryError(kind, f"track={safe_track} status={safe_status}: {reason}")


def validate_state(state: core.PlayState) -> set[int]:
    codes = set(state.bundles) | set(state.apks)
    for code, sha in {**state.apks, **state.bundles}.items():
        public.integer(code, minimum=1)
        if not isinstance(sha, str) or not public.HASH.fullmatch(sha):
            raise public.DeliveryError("CONTRACT", "invalid Google Play binary digest")
    for track, releases in state.tracks.items():
        public.string(track)
        for release in public.items(releases):
            status = release.get("status")
            if set(release) - {
                "name",
                "versionCodes",
                "releaseNotes",
                "status",
                "userFraction",
                "countryTargeting",
                "inAppUpdatePriority",
                "controls",
            }:
                raise track_refusal("CONTRACT", track, status, "unknown Play release fields")
            if not isinstance(status, str) or status not in RELEASE_STATUSES:
                raise track_refusal("CONTRACT", track, status, "unknown/unspecified release status")
            # Play may omit the repeated field for a draft with no binaries yet.
            # Explicit null/wrong types still fail; only draft permits an empty list.
            values = release.get("versionCodes", [])
            if not isinstance(values, list) or (not values and status != "draft"):
                raise track_refusal("CONTRACT", track, status, "missing/invalid release codes")
            release_codes: set[int] = set()
            for code in values:
                # Release.versionCodes is string(int64), unlike binary.versionCode (integer).
                if (
                    not isinstance(code, str)
                    or not re.fullmatch(r"[1-9][0-9]{0,18}", code)
                    or int(code) > 9223372036854775807
                ):
                    raise track_refusal("CONTRACT", track, status, "invalid track versionCode")
                parsed = int(code)
                if parsed in release_codes:
                    raise track_refusal("CONTRACT", track, status, "duplicate track versionCode")
                release_codes.add(parsed)
            codes.update(release_codes)
    if "production" not in state.tracks:
        raise public.DeliveryError("CONFIG", "Google Play production track is unavailable")
    return codes


def observe(
    state: core.PlayState, manifest: dict[str, Any], journal: public.Journal
) -> dict[str, Any]:
    codes = validate_state(state)
    code = manifest["versionCode"]
    if any(c > code for c in codes):
        raise public.DeliveryError("CONFLICT", "Google Play contains a higher versionCode")
    for release in state.tracks["production"]:
        if release["status"] != "completed":
            raise track_refusal(
                "CONFLICT",
                "production",
                release["status"],
                "foreign production draft or rollout; nothing replaced",
            )
    matches = [r for r in state.tracks["production"] if str(code) in r.get("versionCodes", [])]
    if matches:
        expected = [{"language": k, "text": v} for k, v in manifest["releaseNotes"].items()]
        release = matches[0]
        if (
            len(matches) != 1
            or journal.get("play-commit-intent") is None
            or state.bundles.get(code) != manifest["aabSha256"]
            or release.get("name") != release_name(manifest)
            or sorted(release.get("releaseNotes", []), key=lambda x: x["language"])
            != sorted(expected, key=lambda x: x["language"])
        ):
            raise track_refusal(
                "CONFLICT",
                "production",
                release["status"],
                "production release is not this approved delivery",
            )
        return {
            "status": "SUBMITTED",
            "detail": "Committed to production; review/publication is controlled by Google",
        }
    if code in codes:
        for track, releases in state.tracks.items():
            for release in releases:
                if str(code) in release.get("versionCodes", []):
                    raise track_refusal(
                        "CONFLICT",
                        track,
                        release["status"],
                        "versionCode consumed in another track",
                    )
        raise public.DeliveryError(
            "CONFLICT", "versionCode consumed in another track or unassigned binary"
        )
    if journal.get("play-upload-intent") or journal.get("play-commit-intent"):
        raise public.DeliveryError(
            "UNKNOWN", "previous Play write uncertain; inspect Console, never upload again"
        )
    return {"status": "AVAILABLE"}


def deliver(
    play: core.GooglePlay,
    manifest: dict[str, Any],
    aab: Path,
    journal: public.Journal,
    *,
    verify: bool,
) -> dict[str, Any]:
    _, code = notes.require_production(manifest)
    notes.validate(manifest["releaseNotes"], ("play",))
    if core.file_sha256(aab) != manifest["aabSha256"]:
        raise public.DeliveryError("MISMATCH", "bundle differs from approved artifact")
    edit = play.insert_edit()
    committed = False
    try:
        state = play.state(edit)
        result = observe(state, manifest, journal)
        if result["status"] != "AVAILABLE":
            return result
        # An uncommitted no-op PUT probes production write permission BEFORE any upload.
        # Never commit this probe or silently fall back to draft/review bypass on API errors.
        play._call(
            "PUT",
            f"edits/{edit}/tracks/production",
            json={
                "track": "production",
                "releases": state.tracks["production"],
            },
        )
        play._call("POST", f"edits/{edit}:validate")
        if verify:
            return {
                "status": "VERIFIED",
                "detail": "Production permission and version checks passed; no upload",
            }
        public.write_once(
            journal,
            "play-upload",
            {"manifest": digest(manifest)},
            lambda: upload(play, edit, aab, manifest),
        )
        release = {
            "name": release_name(manifest),
            "versionCodes": [str(code)],
            "status": "completed",
            "releaseNotes": [
                {"language": k, "text": v} for k, v in manifest["releaseNotes"].items()
            ],
        }
        # Track writes affect only this private edit. Pending foreign releases were refused above.
        play.set_track(edit, "production", release)
        play._call("POST", f"edits/{edit}:validate")
        public.write_once(
            journal, "play-commit", {"manifest": digest(manifest)}, lambda: commit(play, edit)
        )
        committed = True
    finally:
        if not committed:
            with suppress(core.DeliveryError):
                play.delete_edit(edit)
    check = play.insert_edit()
    try:
        return observe(play.state(check), manifest, journal)
    finally:
        play.delete_edit(check)


def upload(play: core.GooglePlay, edit: str, aab: Path, manifest: dict[str, Any]) -> dict[str, Any]:
    code, sha = play.upload_bundle(edit, aab)
    if (code, sha) != (VERSION_CODE, manifest["aabSha256"]):
        raise public.DeliveryError("MISMATCH", "Google Play upload identity differs")
    return {"versionCode": code, "sha256": sha}


def commit(play: core.GooglePlay, edit: str) -> dict[str, Any]:
    play.commit(edit, changes_not_sent_for_review=False)
    return {"committed": True}


def journal_for(
    github: public.GitHub, manifest: dict[str, Any], *, create: bool = True
) -> public.Journal:
    notes.require_production(manifest)
    found = [r for r in github.pages("releases") if r.get("tag_name") == JOURNAL_TAG]
    if len(found) > 1:
        raise public.DeliveryError("CONFLICT", "duplicate Play production journal")
    if not found and not create:
        return public.MemoryJournal()
    remote = (
        found[0]
        if found
        else public.obj(
            github.call(
                "POST",
                "releases",
                json={
                    "tag_name": JOURNAL_TAG,
                    "target_commitish": manifest["sourceSha"],
                    "body": digest(manifest),
                    "name": f"Google Play production {RELEASE_LABEL}",
                    "draft": True,
                    "prerelease": False,
                },
            )
        )
    )
    if (
        remote.get("body") != digest(manifest)
        or remote.get("target_commitish") != manifest["sourceSha"]
        or public.obj(remote.get("author")).get("login") != "github-actions[bot]"
    ):
        raise public.DeliveryError(
            "CONFLICT", "Play production journal belongs to another delivery"
        )
    result = public.AssetJournal(
        github,
        public.integer(remote.get("id"), minimum=1),
        {
            "schema": "talentforge-play-checkpoint/1",
            "manifest": digest(manifest),
        },
    )
    if create:
        result.put_asset("manifest.json", public.canonical(manifest), "application/json")
    return result


def preflight_failure(manifest: dict[str, Any], *, outcome: str, run_id: int) -> dict[str, Any]:
    """An operational refusal, never a publication receipt or permission to upload."""
    if outcome not in {"failure", "cancelled"}:
        raise public.DeliveryError("CONFIG", "preflight failure needs a failed step outcome")
    public.integer(run_id, minimum=1)
    if (
        manifest.get("schema") != "talentforge-play-production/1"
        or manifest.get("versionName") != VERSION_NAME
        or type(manifest.get("versionCode")) is not int
        or manifest["versionCode"] != VERSION_CODE
    ):
        raise public.DeliveryError("CONTRACT", "invalid preflight alert release")
    for key in ("sourceSha", "workflowSha"):
        if not core.FULL_SHA.fullmatch(public.string(manifest.get(key))):
            raise public.DeliveryError("CONTRACT", "invalid preflight alert revision")
    return {
        "schema": "talentforge-play-preflight-failure/1",
        "phase": "ota-preflight",
        "status": "GATE",
        "outcome": outcome,
        "runId": run_id,
        "manifestSha256": digest(manifest),
        "manifest": manifest,
        "detail": f"Production OTA preflight {outcome}; no upload attempted. "
        "Full OTA verification must pass before delivery; inspect the preflight logs.",
    }


def preflight_alert_journal(github: public.GitHub, report: dict[str, Any]) -> public.AssetJournal:
    # An early refusal must not create or adopt a delivery journal.
    expected = preflight_failure(
        public.obj(report.get("manifest")),
        outcome=public.string(report.get("outcome")),
        run_id=public.integer(report.get("runId"), minimum=1),
    )
    if report != expected:
        raise public.DeliveryError("CONTRACT", "invalid preflight failure report")
    tag = f"play-preflight-alert-{report['runId']}"
    found = [r for r in github.pages("releases") if r.get("tag_name") == tag]
    if len(found) > 1:
        raise public.DeliveryError("CONFLICT", "duplicate preflight alert journal")
    remote = (
        found[0]
        if found
        else public.obj(
            github.call(
                "POST",
                "releases",
                json={
                    "tag_name": tag,
                    "target_commitish": report["manifest"]["workflowSha"],
                    "name": f"Blocked Play delivery (run {report['runId']})",
                    "body": report["manifestSha256"],
                    "draft": True,
                    "prerelease": False,
                },
            )
        )
    )
    if (
        remote.get("body") != report["manifestSha256"]
        or remote.get("target_commitish") != report["manifest"]["workflowSha"]
        or public.obj(remote.get("author")).get("login") != "github-actions[bot]"
    ):
        raise public.DeliveryError("GATE", "preflight alert journal identity differs")
    return public.AssetJournal(
        github,
        public.integer(remote.get("id"), minimum=1),
        {
            "schema": "talentforge-play-preflight-alert/1",
            "runId": report["runId"],
            "manifest": report["manifestSha256"],
        },
    )


def notify(report: dict[str, Any], client: httpx.Client) -> dict[str, Any]:
    config = core.require_env(
        os.environ,
        [
            "GITHUB_REPOSITORY",
            "GH_TOKEN",
            "TELEGRAM_BOT_TOKEN",
            "TELEGRAM_CHAT_ID",
        ],
    )
    github = public.GitHub(client, config["GITHUB_REPOSITORY"], config["GH_TOKEN"])
    if "schema" in report and report["schema"] != "talentforge-play-preflight-failure/1":
        raise public.DeliveryError("CONTRACT", "unknown Production notification report schema")
    if report.get("schema") == "talentforge-play-preflight-failure/1":
        journal = preflight_alert_journal(github, report)
        return public.write_once(
            journal,
            "telegram-preflight",
            report,
            lambda: public.send_telegram(
                client,
                config["TELEGRAM_BOT_TOKEN"],
                config["TELEGRAM_CHAT_ID"],
                f"Google Play Production {RELEASE_LABEL}: BLOCKED (OTA preflight)\n"
                + report["detail"]
                + "\n"
                + f"https://github.com/{github.repository}/actions/runs/{report['runId']}",
            ),
        )
    identity = public.string(report.get("manifestSha256"))
    found = [r for r in github.pages("releases") if r.get("tag_name") == JOURNAL_TAG]
    if not found:
        return {
            "status": "NOT_SENT",
            "detail": "No Production delivery journal; no store write started",
        }
    if (
        len(found) != 1
        or found[0].get("body") != identity
        or public.obj(found[0].get("author")).get("login") != "github-actions[bot]"
    ):
        raise public.DeliveryError("GATE", "Production notification journal differs")
    journal = public.AssetJournal(
        github,
        public.integer(found[0].get("id"), minimum=1),
        {
            "schema": "talentforge-play-checkpoint/1",
            "manifest": identity,
        },
    )
    event = {
        "status": public.string(report.get("status")),
        "detail": public.string(report.get("detail")),
    }
    name = "telegram-" + hashlib.sha256(public.canonical(event)).hexdigest()
    return public.write_once(
        journal,
        name,
        event,
        lambda: public.send_telegram(
            client,
            config["TELEGRAM_BOT_TOKEN"],
            config["TELEGRAM_CHAT_ID"],
            f"Google Play Production {RELEASE_LABEL}: " + event["status"] + "\n" + event["detail"],
        ),
    )


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "command", choices=("notes", "prepare", "run", "notify", "preflight-failure")
    )
    parser.add_argument("--gate", type=Path)
    parser.add_argument("--report", type=Path)
    parser.add_argument("--repo", type=Path, required=True)
    parser.add_argument("--source-repo", type=Path)
    parser.add_argument("--directory", type=Path)
    parser.add_argument("--legacy-closed", action="store_true")
    parser.add_argument("--outcome", choices=("failure", "cancelled"))
    parser.add_argument("--out", type=Path, required=True)
    args = parser.parse_args()
    if args.command == "preflight-failure":
        if args.directory is None or args.outcome is None:
            parser.error("preflight-failure requires --directory and --outcome")
        manifest = core.read_json_object(args.directory / "production-manifest.json")
        if digest(manifest) != os.environ.get("APPROVED_PRODUCTION_SHA256"):
            raise public.DeliveryError("GATE", "preflight failure approval digest differs")
        result = preflight_failure(
            manifest, outcome=args.outcome, run_id=int(os.environ["GITHUB_RUN_ID"])
        )
        core.write_json(args.out, result)
        public.summary(result)
        return 0
    if args.command == "notify":
        if args.report is None:
            parser.error("notify requires --report")
        try:
            with httpx.Client(timeout=120, follow_redirects=False) as client:
                result = notify(core.read_json_object(args.report), client)
        except (core.DeliveryError, OSError, ValueError, KeyError, TypeError) as error:
            result = {
                "status": error.code if isinstance(error, core.DeliveryError) else "CONFIG",
                "detail": "Production notification could not be confirmed",
            }
            core.write_json(args.out, result)
            return 1
        core.write_json(args.out, result)
        return 0
    if args.gate is None:
        parser.error("delivery commands require --gate")
    identity = None
    try:
        gate = core.read_json_object(args.gate)
        if args.command == "notes":
            if args.legacy_closed:
                version = gate["android"]
                name, code = version["versionName"], version["versionCode"]
                if "android" not in gate["platforms"] or all(
                    name != scoped_name and code != scoped_code
                    for scoped_name, scoped_code in notes.NOTES_DIRS
                ):
                    return 0
                value = notes.load(
                    args.repo, name, code, tuple(notes.LIMITS), revision=gate["sourceSha"]
                )
            else:
                value = release_notes(args.repo, gate, gate["sourceSha"])
        else:
            value = prepare(gate, args.directory, args.source_repo)
            identity = digest(value)
            if args.command == "prepare":
                core.set_outputs({"production_sha256": identity}, os.environ)
            else:
                if os.environ.get("GITHUB_REF") != core.MAIN_REF:
                    raise public.DeliveryError("GATE", "production runs only on main")
                if identity != os.environ.get("APPROVED_PRODUCTION_SHA256"):
                    raise public.DeliveryError("GATE", "production approval digest differs")
                config = core.require_env(
                    os.environ,
                    [
                        "GH_TOKEN",
                        "GITHUB_REPOSITORY",
                        "PLAY_PRODUCTION_SERVICE_ACCOUNT_JSON",
                        "PLAY_PRODUCTION_SERVICE_ACCOUNT_EMAIL",
                    ],
                )
                with httpx.Client(timeout=120, follow_redirects=False) as client:
                    github = public.GitHub(client, config["GITHUB_REPOSITORY"], config["GH_TOKEN"])
                    require_approval(github, int(os.environ["GITHUB_RUN_ID"]))
                    for sha in (gate["sourceSha"], gate["workflowSha"]):
                        core.resolve_revision(args.repo, sha, gate["workflowSha"])
                    core.check_ci(
                        core.GitHubApi(github.repository, config["GH_TOKEN"], client),
                        gate["sourceSha"],
                        platforms="android",
                    )
                    account = core.parse_service_account(
                        config["PLAY_PRODUCTION_SERVICE_ACCOUNT_JSON"]
                    )
                    if account.email != config["PLAY_PRODUCTION_SERVICE_ACCOUNT_EMAIL"]:
                        raise public.DeliveryError(
                            "CONFIG", "unexpected production service account"
                        )
                    verify = gate["mode"] == "verify"
                    if gate["mode"] not in core.MODES:
                        raise public.DeliveryError("GATE", "unknown delivery mode")
                    journal = journal_for(github, value, create=not verify)
                    value = deliver(
                        ProductionPlay(account, client),
                        value,
                        args.directory / f"{ARTIFACT_STEM}.aab",
                        journal,
                        verify=verify,
                    )
                    value["manifestSha256"] = identity
        core.write_json(args.out, value)
        public.summary(value)
    except (
        core.DeliveryError,
        OSError,
        ValueError,
        KeyError,
        TypeError,
    ) as error:
        value = {
            "status": error.code if isinstance(error, core.DeliveryError) else "CONFIG",
            "detail": error.message
            if isinstance(error, core.DeliveryError)
            else "invalid or missing production input",
        }
        if identity is not None:
            value["manifestSha256"] = identity
        core.write_json(args.out, value)
        public.summary(value)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
