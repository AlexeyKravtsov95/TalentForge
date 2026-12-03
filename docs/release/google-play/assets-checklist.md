# Google Play graphics and assets checklist

| | |
|---|---|
| Status | Icon file **prepared**, with L-6 still pending. The W1.10.2 feature graphics and 1.2.0 screenshot sets are **prepared for owner visual review**. [Gallery](assets/w1-10-2/README.md) |
| Requirements | [Add preview assets](https://support.google.com/googleplay/android-developer/answer/9866151) and [Metadata policy](https://support.google.com/googleplay/android-developer/answer/9898842), checked 2026-12-03 |
| Rule | No invented screenshots, mock-ups or edited game UI. Every screenshot is an unmodified capture of the running release build |
| Related | [listing EN](store-listing-en.md) · [listing RU](store-listing-ru.md) · [RuStore/AppGallery assets](../appgallery/assets-checklist.md) |

## 1. Requirements (Google Play) and status

| Asset | Requirement | Status |
|---|---|---|
| App icon | 512 × 512 px, **32-bit PNG with alpha**, at most 1024 KB. Play applies the round mask; no badges or third-party logos | **Prepared**: `assets/TalentForge-GooglePlay-512.png` (§2) |
| Feature graphic | 1024 × 500 px, JPEG or **24-bit PNG without alpha**; alt text ≤ 140 characters. No "Best", "#1", "Top", "New", "Sale", no calls to action ("Download now"), no store badges, no third-party trademarked characters or logos without permission. Important content away from the edges | **EN and RU drafts prepared and format-checked** (§3) |
| Phone screenshots | at least 2 (across device types) to publish, at most 8 per device type. JPEG or **24-bit PNG without alpha**. Each side 320–3840 px; the long side at most 2.3 × the short side. For promotion eligibility: at least 4 screenshots of at least 1080 px, e.g. 9:16 at 1080 × 1920 | **8 en-US and 8 ru-RU captures validated** (§4) |
| 7-inch / 10-inch tablet screenshots | optional. Large-screen promotion wants at least 4 screenshots of 1080–7680 px | outside the W1.10.2 phone sequence |
| Promo video (YouTube) | optional | not planned |

## 2. App icon: format check and conversion

The approved M5.RC.2a store icon is
`docs/release/rc2a-evidence/source/TalentForge-RuStore-512.png`. Its **actual** format, read from
the PNG `IHDR` chunk:

| File | Size | IHDR | Alpha | Bytes | SHA-256 |
|---|---|---|---|---|---|
| `rc2a-evidence/source/TalentForge-RuStore-512.png` | 512 × 512 | bit depth 8, colour type **2 (RGB)** | **none** (no `tRNS`) | 185 254 | `f14541d824492b6deb03b6b11b1389e8c0cddf4c2b47b2cdcc074b92798bc85a` |
| `google-play/assets/TalentForge-GooglePlay-512.png` | 512 × 512 | bit depth 8, colour type **6 (RGBA)** | opaque (A = 255 everywhere) | 206 368 | `02b671ca08e92ff36f46ad6ffbc27e966bc8dff628126e9c7fac2d7269955855` |

The RuStore icon is a 24-bit PNG. Google Play asks for a 32-bit PNG with alpha. The Play file is
the same image with an opaque alpha channel added: every RGB byte is identical (checked below), so
the image itself is unchanged. RuStore and AppGallery keep the RGB file.

Reproduce and verify (Pillow 12.3.0, the version pinned in `pyproject.toml`):

```bash
python3 - <<'PY'
from PIL import Image
src = "docs/release/rc2a-evidence/source/TalentForge-RuStore-512.png"
dst = "docs/release/google-play/assets/TalentForge-GooglePlay-512.png"
with Image.open(src) as image:
    assert image.mode == "RGB" and image.size == (512, 512)
    image.convert("RGBA").save(dst, format="PNG", optimize=True)
with Image.open(src) as a, Image.open(dst) as b:
    assert b.mode == "RGBA" and b.getchannel("A").getextrema() == (255, 255)
    assert a.tobytes() == b.convert("RGB").tobytes()  # pixels identical
PY
```

Whether the icon's rights review was recorded is still owner item L-6
([LEGAL.1 options §5](../legal1-release-options.md#5-owner-decisions)): the concept was AI-assisted.

## 3. W1.10.2 feature graphic

- [en-US](assets/w1-10-2/en-US/feature-graphic.png) and
  [ru-RU](assets/w1-10-2/ru-RU/feature-graphic.png) use the existing TalentForge mark on an
  original dark background with gold accents and localized descriptors.
- Both files passed PNG validation at 1024 × 500, RGB 8-bit per channel, with no alpha.
  See the [gallery for localized alt text](assets/w1-10-2/README.md#feature-graphic).
- Owner visual approval is pending. The artwork contains no game logos, class art,
  ratings, store badges, or download buttons.

## 4. W1.10.2 phone screenshot sequence

Capture two portrait sets, en-US and ru-RU, from the signed Android 1.2.0 (7) release with production OTA enabled. Use a 1080 × 1920 capture surface and export 24-bit RGB PNG. Keep the actual app UI intact and set up a clean device state with sample builds. Review each set at store thumbnail size. Use the same class and equivalent UI states in both languages. The phrases below are draft alt text for the real captures and can be adjusted to match what is visible.

| # | Screen and capture state | Alt text EN | Alt text RU |
| --- | --- | --- | --- |
| 1 | Open a named build with points allocated. Keep the tree, specialization tabs, total points and a selected talent's controls visible. | Edit a build in the talent tree | Редактирование билда в дереве талантов |
| 2 | Open All Builds with several saved builds. Apply a class filter and show a starred build, the search field and the sort control. | Find and organize saved builds | Поиск и фильтрация сохранённых билдов |
| 3 | Open New Build. Use a viewport that fits the nine class choices at legible size. | Choose from nine classes | Выбор одного из девяти классов |
| 4 | Expand the inspector for a locked talent with a prerequisite. Capture its description, the requirement and the Show action. | Read a talent and see what unlocks it | Описание таланта и условие его разблокировки |
| 5 | In All Builds, open the older build's menu and preview a copy to a newer active patch. Use a sample with partial transfer so the rank changes and the copy action are visible. | Preview rank changes before copying a build | Предпросмотр изменений рангов перед копированием билда |
| 6 | Confirm the copy and return to All Builds. Show the original and the copy with distinct names and visible version labels where the UI displays them. | Keep the original and the updated copy | Исходный билд и копия для новой версии |
| 7 | Open Share for the sample build. Keep the text code and the copy action visible inside TalentForge. | Share a build as a text code | Экран отправки билда текстовым кодом |
| 8 | Open About after a successful OTA check. Show the current talent data version and the update controls. | Check for talent data updates | Проверка обновлений данных талантов |

For frames 5–6, prepare a sample build on an older local dataset before activating the newer patch. The source and target data must be present on the device. Follow the [W1.04 preview and confirmation flow](../../qa/w1-04-build-migration.md). For frame 8, verify the release configuration and the final UI state using the [Android OTA enablement guide](../../ota/android-production-enablement.md).

Check that each localized set has eight files in order, each 1080 × 1920 with no alpha. Keep alt text at 140 characters or fewer and match it to the finished capture. Keep game and publisher names out of alt text and graphic text for Variant A. Screenshots may show game icons, talent texts or class artwork and are subject to the existing LR-1 and LR-3 review regardless of the listing text. The owner's recorded decision to continue preparation carries the existing risk and leaves the rights findings open. [Legal constraints](readiness.md#6-legal-constraints-m5legal1)

The [W1.10.2 gallery](assets/w1-10-2/README.md) records the source APK, the actual capture states, and the local validation results.

## 5. Checklist

- [x] Icon file is 512 × 512, 32-bit PNG with alpha, ≤ 1024 KB, and RGB pixels match the approved source (§2)
- [ ] Icon rights review recorded (L-6)
- [ ] Feature graphic is approved, 1024 × 500, original art only, with localized alt text (§3)
- [x] EN phone screenshots captured and validated from the signed 1.2.0 release (§4)
- [x] RU phone screenshots captured and validated from the signed 1.2.0 release (§4)
- [ ] Game content and screenshots reviewed under the existing LR-1/LR-3 rules
- [ ] Final EN and RU listing copy approved by the owner, with LR-2 approval required for Variant B
- [ ] Privacy policy URL and App access wording checked against the OTA ON release configuration
