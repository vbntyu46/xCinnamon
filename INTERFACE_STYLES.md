# Cinnamon: interface styles (ZeroUI / Material 3) and fixes

## 1. Interface style switch

**Settings → Look & feel → Appearance → Interface style**: `ZeroUI` or `Material 3`.

Confirming the dialog saves the choice (DataStore key `UI_STYLE`, values `zeroui` / `material3`)
and recreates the Activity (`Activity.restartUi()`). This is a full UI reset: every composable,
remembered state, popup, dialog and backdrop recording is rebuilt with the other component family.
ViewModels survive, so lists, drafts and the back stack are kept. The style is read synchronously
before the first frame (`readUiStyleBlocking()`), so the old style never flashes on screen.
Other activities (in-call screen, contact picker) pick the style up when they are created.

| | ZeroUI (default) | Material 3 |
|---|---|---|
| Top bars | Miuix glass top bar, liquid buttons | `LargeTopAppBar` (exit-until-collapsed) |
| Bottom navigation | Kyant liquid-glass tab capsule | `NavigationBar` + `NavigationBarItem` |
| Search | liquid capsule + `GlassTextField` | tonal full-rounded search field |
| FAB | liquid glass button | `FloatingActionButton` |
| Buttons / icon buttons | Miuix | Material 3 Expressive (`shapes = …Defaults.shapes()`) |
| Dialogs / sheets | `GlassDialog`, `WindowDialog`, `WindowBottomSheet` | `AlertDialog`, `Dialog`, `ModalBottomSheet` |
| Menus | `GlassPopup`, `WindowListPopup` | `DropdownMenu` |
| Settings | Miuix `Card`, `SwitchPreference`, `ArrowPreference` | tonal cards + `ListItem`, `Switch` |
| Progress / checkbox | Miuix | `LoadingIndicator`, `LinearProgressIndicator`, `TriStateCheckbox` |
| Glass recording | on (Android 13+) | off (opaque Material surfaces) |

### Architecture (from ZeroUI)
ZeroUI's rule is "pages are written once, components dispatch on the active style". The same
rule is applied here:

* `core/ui/style/UiStyle.kt`: `UiStyle`, `LocalUiStyle`, `isMaterial()`, persistence, `restartUi()`.
* `core/ui/Theme.kt`: `CinnamonTheme` provides `LocalUiStyle` and keys the tree by it.
* Every shared layer dispatches on `isMaterial()`: `core/ui/miuix/*` (buttons, dialogs, FAB,
  settings rows, menus, text field), `core/ui/glass/*` (scaffold, root, top bar, search, menus,
  pill, toolbar actions, dialogs), `core/ui/glass/liquid/LiquidGlass.kt` (capsule, buttons),
  `ScreenSelection.kt` (tabs), `MainSearchbar.kt` (FAB).
* `core/ui/style/StyledComponents.kt`: small parts that exist in both families
  (`StyledCard`, `StyledOptionCard`, `StyledDialogButton`, `StyledLinearProgressIndicator`,
  `StyledCheckbox`, `StyledLabelTextField`, `StyledBottomSheet`, `StyledListRow`,
  `Modifier.stylePress`, `rememberMainTopBarScrollBehavior`).

Screens did not need to change except where they called a Miuix component directly.
New UI should use these components or branch with `isMaterial()`.

The ZeroUI `:kit` module itself is not added as a dependency: ZeroUI is a template (its kit only
publishes to a local build folder) and pins miuix 0.9.4, while Cinnamon's glass UI needs
miuix 0.9.5-rc01. The liquid-glass code was already adapted from ZeroUI (see
`THIRD_PARTY_NOTICES_GLASS.md`); this change adds ZeroUI's dual-style dispatch on top of it.

## 2. "+" button in Contacts and Messages
The FAB used to share a row with the bottom tab bar and overlapped it. It now has its own
end-aligned row **above the search bar** (both styles), and still hides in selection mode.

## 3. Dialer number animation
`features/phone/presentation/dialer/AnimatedDialNumber.kt` replaces the text field of the dialpad:
* each new digit fades in, rises from below and pops slightly (spring);
* the number re-centers smoothly when digits are added or removed;
* a caret blinks after the last digit; it stays solid while you type;
* the text shrinks for long numbers; long press pastes a number from the clipboard.
The ViewModel's `TextFieldState` is still the single source of truth (T9 search unchanged).

## 4. Blocking numbers
What went wrong before:
* failures were swallowed: no message when it didn't work, nothing asked the user to make
  Cinnamon a default app (Android only lets the default phone/SMS app write blocked numbers);
* all numbers were inserted in one batch, so a single bad, empty or already-blocked entry could
  make the whole operation fail;
* the contact menu always showed "Block", even for a blocked contact;
* `BlockedNumberContract.isBlocked` could throw when Cinnamon was not a default app.

What changed (`core/utils/Extensions.kt`):
* `blockNumbersWithResult()` / `unblockNumbersWithResult()` return `SUCCESS`, `NOT_ALLOWED` or
  `FAILED`. They check the role first, insert numbers one at a time (normalized; emails kept
  as-is), skip numbers that are already blocked, and notify observers;
* `isNumberBlocked()` is a safe check used by the repositories;
* contact details, conversations and call logs show a toast with the result and open the
  default-app request when blocking is not allowed;
* the contact menu switches between **Block** and **Unblock** (unblocks every number and blocked email).

## 5. "Block" in the call log menu
Each call log entry's ⋮ menu has **Block / Unblock** (red, before Delete) with a confirmation
dialog (`CallLogsAction.BlockNumber` / `UnblockNumber`). The current state is read when the
menu opens, so the list does not run a provider query for every row.

## 6. Press feedback and glass hit-testing
Surfaces that only drew, and therefore felt dead or leaky:

* **Dialpad keys / SIM & number dialogs** — `GlassCard(onClick = …)` defaults to
  `pressFeedbackType = PressFeedbackType.None` and `showIndication = false`, and it builds its
  interaction source internally, so a caller cannot add anything on top. Both went through the new
  `GlassPressableCard` (`core/ui/glass/GlassControls.kt`): `glassPress` sink + a fill that brightens
  towards `onSurfaceContainer` while the finger is down, so it reads as a press in either theme.
  `StyledOptionCard`'s ZeroUI branch uses it too; the Material branch keeps its ripple.
* **Clickable `StyledCard` dropped its colour** — the Miuix branch passed no `colors`, so every tile
  asked to paint itself `surfaceContainerHigh` / `primaryContainer` came out the same as the page.
  It now forwards `MiuixCardDefaults.defaultColors(color)`.
* **"Invisible square" around backspace** — `InteractiveHighlight` paints its finger light with
  `drawRect`, i.e. the node's whole bounding box, and `LiquidButton`'s `layerBlock` translated the
  glass by `size.minDimension` with no cap, while the drag modifier was installed even when
  `enabled = false`. The highlight now takes the surface's `shape` and clips to it, the follow is
  capped to 12% of the shorter side, the drag gesture is only attached when enabled, and a button
  that becomes disabled cancels its press instead of freezing it lit.
* **Taps falling through glass** — `drawBackdrop` is a drawing modifier: nothing on a liquid bar
  consumed input, so a tap on a gap between keys or on the number field's background reached the
  contact row recorded behind the panel. `Modifier.blockStrayTouches()`
  (`core/ui/glass/liquid/LiquidMotion.kt`) swallows touches on the bar's own background — it runs
  after the children, so keys, fields and tabs keep their gestures. Applied to `LiquidCapsule`, the
  dialpad panel (which is also clipped to its shape now) and both bottom-tab bars.
  `AnimatedDialNumber` additionally passes `onTap = { }` so the field owns its full area.
* **Focus hairline** — `Modifier.border(0.dp, …)` is not a no-op: `ceil(0f.toPx())` is 0, Skia
  strokes width 0 as a hairline, so a field with a transparent container (the caller draws its own
  chrome) grew a 1px accent outline when focused. `MiuixTextField` only borders when
  `borderWidth > 0.dp`.
* **Contact editor under ZeroUI** — the corner morph (2dp ↔ 16dp) and the group's 24dp rounded-rect
  clip are Material-only now; HyperOS keeps one stable 16dp squircle per field. The photo tile's
  empty state is the card's own accent fill reaching the tile edges with the glyph centred on it
  (an unpinned `Box` had glued the placeholder to the top), and its caption uses a Miuix footnote
  instead of `labelLargeEmphasized`.
* **Blocked marker animation** — `DefaultContactIcon` wraps `BlockedBadge` in `AnimatedVisibility`:
  it scales in from 0.3 with `EaseOutBack` (260ms) and shrinks away with `FastOutSlowIn` (160ms),
  so blocking or unblocking reads as an action on the row.

## Build
`./gradlew assembleDebug` (JDK 17, `ANDROID_HOME` pointing at the SDK) is the check used here;
`compileDebugKotlin` catches the rest. Both interface styles still need a pass on a device.
