# W1.09.RC.HOTFIX.1 — Editor header

Android debug captures of the same unnamed Warlock build on API 35. Before is
`main` at `9b782a25`. After is this hotfix. Phone captures used the Pixel 9a
emulator with a 320 dpi override. The Pixel Tablet used its native size and
density. Widths refer to the Android window before safe-area insets.

| Window | Language | System font | Before | After |
| --- | --- | --- | --- | --- |
| 320 dp, phone portrait | RU | 200% | [Before](before-phone-320dp-ru-portrait-2x.png) | [After](after-phone-320dp-ru-portrait-2x.png) |
| 360 dp, phone portrait | EN | 100% | [Before](before-phone-360dp-en-portrait-1x.png) | [After](after-phone-360dp-en-portrait-1x.png) |
| 740 dp, phone landscape | EN | 100% | [Before](before-phone-740dp-en-landscape-1x.png) | [After](after-phone-740dp-en-landscape-1x.png) |
| 1280 dp, tablet landscape | RU | 100% | [Before](before-tablet-1280dp-ru-landscape-1x.png) | [After](after-tablet-1280dp-ru-landscape-1x.png) |

Compose UI regression tests cover widths 320, 360, 390 and 412 dp, a 915 dp
landscape window and a 1280 dp tablet window. They check the rendered titles of
all nine classes and the full `51 / 51` counter in EN and RU at 100%, 130% and
200% font scale. The first-build journey covers renaming from the title and
the action sheet.
