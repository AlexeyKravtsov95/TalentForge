# W1.10.1 — Google Play listing draft (en-US)

**Draft for owner and legal review.** Target is the [Android 1.2.0 (7) release candidate](../w1-09-android-1.2.0-rc.md) with production OTA enabled. These fields are proposed for review. The [OTA privacy and store declarations](../ota-prod3-privacy-and-stores.md) and [production privacy wording](../../legal/ota-on/README.md) apply to this configuration.

## 1. Fields and limits

Counts include spaces, punctuation and internal line breaks in each copy block. Play limits are 30 characters for app name, 80 for short description and 4,000 for full description. [Play listing fields](https://support.google.com/googleplay/android-developer/answer/9859152) · [Metadata policy](https://support.google.com/googleplay/android-developer/answer/9898842)

| Copy set | App name / 30 | Short / 80 | Full / 4,000 |
| --- | ---: | ---: | ---: |
| A · Trademark-free | 27 | 72 | 1331 |
| B · Names the game | 27 | 70 | 1503 |

## 2. Variant A — trademark-free

Default candidate for submission after owner and legal review. The independence disclaimer applies alongside the existing content and asset review under LR-1 and LR-3. [Legal constraints](readiness.md#6-legal-constraints-m5legal1)

**App name**

```text
TalentForge: Talent Planner
```

**Short description**

```text
Plan talents for nine classes. Save, organize and share builds as codes.
```

**Full description**

```text
TalentForge is an independent mobile talent calculator and build planner. Choose from nine classes and plan how to spend your points across three talent trees per class.

Edit talents on your phone
Pan and zoom the tree, select a talent to read its ranks and requirements, and use the + and − buttons to spend or refund points. Jump to a prerequisite directly from the talent details.

Find your builds
TalentForge saves your edits automatically on your device. Name your builds, find them with search, sort by last edited, name or class, and filter by class or favorites.

Carry builds forward
When newer talent data is active, preview which ranks can transfer and create a copy for the newer version. Your original stays in the library.

Share and import
Copy or share a build as a text code. Paste a code into TalentForge and preview the build before adding it to your library.

Use the talent data you already have offline
Talent data updates download in the app when you're online, without an app update. You can keep planning with data already on your device. A build may require a download if its data version is missing.

English and Russian interface. No ads. No account required.

TalentForge is an independent, unofficial project. It is not affiliated with, endorsed by or sponsored by the game's developer or publisher.
```

## 3. Variant B — names the game

Use only after LR-2 approval and the owner's decision. LR-1 still applies to game content. The disclaimer states the project's relationship to the rights holder. [Legal constraints](readiness.md#6-legal-constraints-m5legal1) · [Intellectual property](https://support.google.com/googleplay/android-developer/answer/9888072) · [Impersonation](https://support.google.com/googleplay/android-developer/answer/9888374)

**App name**

```text
TalentForge: Talent Planner
```

**Short description**

```text
Unofficial WoW Forever talent calculator. Plan, save and share builds.
```

**Full description**

```text
TalentForge is an unofficial mobile talent calculator and build planner for World of Warcraft: Forever. Choose from nine classes and plan how to spend your points across three talent trees per class.

Edit talents on your phone
Pan and zoom the tree, select a talent to read its ranks and requirements, and use the + and − buttons to spend or refund points. Jump to a prerequisite directly from the talent details.

Find your builds
TalentForge saves your edits automatically on your device. Name your builds, find them with search, sort by last edited, name or class, and filter by class or favorites.

Carry builds forward
When newer talent data is active, preview which ranks can transfer and create a copy for the newer version. Your original stays in the library.

Share and import
Copy or share a build as a text code. Paste a code into TalentForge and preview the build before adding it to your library.

Use the talent data you already have offline
Talent data updates download in the app when you're online, without an app update. You can keep planning with data already on your device. A build may require a download if its data version is missing.

English and Russian interface. No ads. No account required.

TalentForge is an independent, unofficial project. It is not affiliated with, endorsed by or sponsored by Blizzard Entertainment. World of Warcraft and Blizzard Entertainment are trademarks or registered trademarks of Blizzard Entertainment, Inc. in the U.S. and/or other countries.
```

## 4. App access notes for review

TalentForge requires no account or sign-in. Editing and the local build library work offline with talent data already on the device. Internet access is used to download talent data updates and to fetch the version needed by a build when that data is missing locally.

## 5. Release notes and assets

Use the [existing 1.2.0 release notes](../w1-android-1.2.0/notes-en.txt). See the [W1.10.2 screenshot sequence](assets-checklist.md#4-w1102-phone-screenshot-sequence) and the [Russian copy](store-listing-ru.md).

## 6. Category and tags (owner decision)

Proposed type **App**, category **Tools**. The owner selects applicable Play tags and confirms the public contact email and [privacy policy URL](data-safety.md#3-privacy-policy).
