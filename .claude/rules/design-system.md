# Komikku Custom Design System Rules (Mandatory)

Follow `DESIGN_SYSTEM.md` for every UI, Compose, XML, and widget edit in this repository.

## Zero Generic, Zero Material / M3 / M3 Expressive (Hard Ban)
- **NEVER** use generic Material, Material 3, or Material 3 Expressive styling anywhere in the app — including ALL popups, dialogs, settings pages, forms, toggles, pickers, and chips.
- **NEVER** use `MaterialExpressiveTheme`, `DynamicMaterialExpressiveTheme`, stock M3 `AlertDialog`, `OutlinedTextField`, `Switch`, `Checkbox`, `TriStateCheckbox`, `RadioButton`, `FilterChip`, `PrimaryTabRow`, edge-to-edge `NavigationBar`, `surfaceColorAtElevation(...)`, or raw `ElevatedCard`.
- **ALWAYS** use bespoke `Kmk*` components from `presentation-core`: `KmkDialog`, `KmkAlertDialog`, `KmkTextField`, `KmkSwitch`, `KmkCheckbox`, `KmkTriStateCheckbox`, `KmkRadioButton`, `KmkFilterChip`, `KmkCard`, `KmkSurfaceContainer`, `KmkHairlineDivider`, `KmkCircleIconButton`, `KmkActionTile`, `KmkPillTabRow`, `KmkSegmentedControl`, `KmkInkButton`, `KmkTonalButton`, `KmkIconWell`.

## Zero Sharp Corners (Hard Ban)
- **NEVER** use sharp corners (`RectangleShape`, `ZeroCornerSize`, `0.dp`, `2.dp`, `4.dp`) on any visible UI surface, badge, card, sheet, popup, bar, button, input, or chip.
- **ALWAYS** use pre-allocated `KmkShapeTokens.*` / `KmkRadii.*` concentric rounded geometry (minimum `8.dp` for tiny badges/checkboxes, `10.dp`–`12.dp` covers/wells, `16.dp`–`20.dp` tiles/cards/inputs, `24.dp`–`28.dp` sheets/dialogs/floating docks, `999.dp` full pills/toggles).

## Frosted Depth (`haze`) & Floating Chrome
- Use `dev.chrisbanes.haze` frosted blur (`kmkHazeStyle`) on floating chrome: bottom capsule dock, navigation rail, cover lightbox, floating reader bars, and floating action bars.
- **NEVER** paint a full-width opaque background strip behind floating docks/rails — scrolling content must flow visibly behind the dock margins and rounded corners.
- Keep `hazeSource` wrapping only content (never wrapping the `hazeEffect` node itself) and `remember(kmk)` every `HazeStyle` for smooth 60–120fps scrolling.

## Pure Dark Default, Contrast, Alignment & Zero Sponsors
- **Pure Dark (AMOLED `#000000`)** is the default in dark mode (`themeDarkAmoled = true`). Every text, icon, border, control, and popup must maintain crisp high contrast in both Light and Pure Dark modes.
- Align icons, text baselines, trailing toggles/chevrons, and dialog buttons on strict shared vertical & horizontal axes.
- **ZERO** sponsor or donation UI, buttons, drawables, or links anywhere in the app.
- Use `KmkTypography` (`Plus Jakarta Sans` + `Inter`) and `.tabular()` for numbers, counts, chapter numbers, and dates.
- Wrap modifications to upstream files in `// KMK -->` … `// KMK <--` markers (never inside Kotlin `import` sections).
