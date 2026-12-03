# W1.09.RC.HOTFIX.3 — Persistent Undo/Redo

Captured from the Android Debug app on a Pixel 9a emulator running API 35. Widths are
Android window widths before safe-area insets. Portrait screenshots use 100% system
font scale unless specified.

## Scroll indicator

| Window | Evidence |
| --- | --- |
| 320 dp RU · Hunter | [Start of the strip](320dp-ru-hunter-scroll-start.png) |
| 360 dp RU · Warlock | [Start of the strip](360dp-ru-warlock-scroll-start.png) · [End of the strip after a swipe](360dp-ru-warlock-scroll-end.png) |
| 740 × 360 dp RU · Hunter | [All tabs fit after rotation](740dp-ru-hunter-scroll-fit.png) |

The gray indicator sits along the top of the existing tab viewport. Its width
shows the fraction of tabs in view, and its horizontal position follows the
scroll offset. The active specialization keeps its underline below the tabs.

## Initial layout review

| Window | EN | RU |
| --- | --- | --- |
| 320 dp portrait | | [Hunter](320dp-ru-hunter-empty.png) |
| 360 dp portrait | [Warlock](360dp-en-warlock.png) | [Warlock](360dp-ru-warlock.png) |
| 390 dp portrait | [Hunter](390dp-en-hunter.png) | [Hunter](390dp-ru-hunter.png) |
| 412 dp portrait | | [Warlock](412dp-ru-warlock.png) |
| 740 × 360 dp landscape | | [Warlock with side inspector](740dp-ru-warlock-landscape.png) |

- At 320 dp, Hunter shows [empty history](320dp-ru-hunter-empty.png), [enabled Undo with
  the compact inspector](320dp-ru-hunter-undo.png), and [enabled Redo with the expanded
  inspector](320dp-ru-hunter-redo-expanded.png). The [actions sheet](320dp-ru-hunter-actions.png)
  shows the remaining build actions.
- A tap on a [partly visible tab](320dp-ru-hunter-empty.png) brings its
  [full label into view](320dp-ru-hunter-second-revealed.png). Swiping just the strip
  [reveals the last tab with the original inspector still open](320dp-ru-hunter-tabs-scrolled.png).
  Tapping the last tab [switches the tree](320dp-ru-hunter-third-selected.png).
- Warlock at [130% font scale](360dp-ru-warlock-font130.png) keeps full tab labels.
  At [200% font scale](360dp-ru-warlock-font200.png), the existing numbered tabs use
  localized accessibility labels and the build title ellipsizes to keep two rows.

The compact layout leaves a 220 dp tab viewport on a 320 dp window. At 360 dp in
Russian, Warlock shows two complete tabs and its third tab becomes visible after
a swipe.

Android touch input verified the points counter through Spend → Undo → Redo
(0 → 1 → 0 → 1), including Undo and Redo with the expanded inspector. Accessibility
bounds confirmed adjacent, non-overlapping 48 × 48 dp history targets at 320 dp.
Reopening the build restored the resulting 1 point.
