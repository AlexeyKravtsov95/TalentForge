"""Release-scoped UTF-8 notes. No fallback to a previous release's text."""

from __future__ import annotations

import subprocess
from pathlib import Path
from typing import Any

import store_delivery as core

PRODUCTION_VERSION = ("1.2.0", 7)
NOTES_DIRS = {
    ("1.1.0", 6): Path("docs/release/m7-android-1.1.0"),
    PRODUCTION_VERSION: Path("docs/release/w1-android-1.2.0"),
}
LANGUAGES = ("ru-RU", "en-US")
LIMITS = {"play": 500, "rustore": 5000, "appgallery": 500}


def require_production(version: dict[str, Any]) -> tuple[str, int]:
    name, code = PRODUCTION_VERSION
    if (
        type(version.get("versionCode")) is not int
        or (version.get("versionName"), version["versionCode"]) != PRODUCTION_VERSION
    ):
        raise core.DeliveryError("GATE", f"production requires Android {name} ({code})")
    return PRODUCTION_VERSION


def validate(notes: Any, stores: tuple[str, ...]) -> dict[str, str]:
    if not isinstance(notes, dict) or set(notes) != set(LANGUAGES):
        raise core.DeliveryError("CONFIG", "release notes require exactly ru-RU and en-US")
    for language, value in notes.items():
        if (
            not isinstance(value, str)
            or not value.strip()
            or value != value.strip()
            or any(ord(c) < 32 and c not in "\n\t" for c in value)
            or "\ufeff" in value
        ):
            raise core.DeliveryError("CONFIG", f"invalid UTF-8 release notes: {language}")
        for store in stores:
            if store not in LIMITS or len(value) > LIMITS[store]:
                raise core.DeliveryError(
                    "CONFIG", f"release notes exceed {store} limit: {language}"
                )
    return dict(notes)


def load(
    repo: Path,
    version_name: str,
    version_code: int,
    stores: tuple[str, ...],
    *,
    revision: str | None = None,
) -> dict[str, str]:
    version = (version_name, version_code)
    if type(version_name) is not str or type(version_code) is not int or version not in NOTES_DIRS:
        raise core.DeliveryError("GATE", "Android release does not have approved scoped notes")
    try:
        notes = {}
        for language, short in zip(LANGUAGES, ("ru", "en"), strict=True):
            path = NOTES_DIRS[version] / f"notes-{short}.txt"
            if revision is None:
                data = (repo / path).read_bytes()
            else:
                data = subprocess.run(
                    ["git", "-C", str(repo), "show", f"{revision}:{path}"],
                    check=True,
                    capture_output=True,
                ).stdout
            notes[language] = data.decode("utf-8").strip()
    except (OSError, UnicodeError, subprocess.CalledProcessError):
        raise core.DeliveryError("CONFIG", "missing or non-UTF-8 release notes") from None
    return validate(notes, stores)
