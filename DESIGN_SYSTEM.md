# Komikku Tactile Studio — Design System

> **Non-Negotiable Core Directives:**
> 1. **NEVER generic. NEVER Material. NEVER Material 3. NEVER Material 3 Expressive.** Every screen, bar, card, popup, dialog, sheet, toggle, checkbox, radio button, text field, chip, and progress indicator uses our custom `Kmk*` tactile studio language — zero stock M3 chrome.
> 2. **NEVER sharp corners.** Zero `RectangleShape`, zero `ZeroCornerSize`, zero `0.dp`–`4.dp` corners on visible UI elements. Every surface obeys concentric rounded nested-shell geometry (`8.dp` min for tiny badges/checkboxes, `10.dp`–`12.dp` covers/wells, `16.dp`–`20.dp` cards/tiles/inputs, `24.dp`–`28.dp` dialogs/sheets/docks, `999.dp` full pills & toggles).
> 3. **Deliberate Frosted Depth (`haze`).** Floating chrome (bottom capsule dock, navigation rail, cover lightbox, floating reader bars, floating action bars) uses `dev.chrisbanes.haze` frosted blur over scrolling content with crisp `1.dp` hairline borders and high-contrast foregrounds. Reading canvas, content cards, and text containers remain crisp and high-contrast.
> 4. **Pure Dark (AMOLED `#000000`) default in Dark Mode.** Both Light and Pure Dark modes maintain crisp WCAG AA/AAA text, icon, border, and control contrast.
> 5. **Zero Sponsor or Donation UI/Links.** No sponsor buttons, donation banners, BuyMeACoffee assets, or links anywhere in the app.

---

## 1. Visual Synthesis from Reference Board (`mimix4ymu/ui-design`, 68 Pins)

All 68 unique images downloaded from `https://www.pinterest.com/mimix4ymu/ui-design/` were inspected across 8 contact sheets (`#01`–`#68`). Key pillars of the **Komikku Tactile Studio** language:

| Visual Pillar | Reference Pins | How It Translates to Komikku |
|---|---|---|
| **Crisp Rounded Cards on Studio Canvas / Pure Dark AMOLED** | `#04`, `#05`, `#09`, `#11`, `#14`, `#15`, `#17`, `#19`, `#21`, `#29`, `#32`, `#36`, `#38`, `#39`, `#41`, `#44`, `#48`, `#50`, `#56`, `#61`, `#62`, `#65`, `#67` | Light mode: `#F3F3F6` neutral studio canvas + `#FFFFFF` cards with `1.dp` `#DFDFE6` hairline borders. Pure Dark AMOLED (default dark): `#000000` canvas + `#111114` cards with `1.dp` `#2A2A33` crisp borders. |
| **Frosted Floating Chrome (`haze`)** | `#06`, `#24`, `#29` (right), `#32` (right), `#35`, `#58`, `#68` | True floating capsule dock, tablet rail, cover lightbox, and floating reader chrome use `dev.chrisbanes.haze` blur (`18.dp`–`20.dp`) with balanced tinted fill (`0.78f` dark / `0.82f` light) and `1.dp` hairline border — zero full-width rectangular strip behind the dock! |
| **Concentric Nested-Shell Geometry (Never Sharp)** | `#05`, `#10`, `#14`, `#19`, `#21`, `#24`, `#33`, `#39`, `#47`, `#50`, `#65` | `innerRadius = max(8.dp, outerRadius - padding)`. Sheets/Dialogs/Dock `28.dp`, Large Bento Cards `22.dp`, Standard Cards `18.dp`, Action Tiles/Inputs `16.dp`, Covers/Wells `12.dp`, Badges/Checkboxes `8.dp`, CTAs/Tabs/Chips/Switches `999.dp`. |
| **High-Contrast Inverted Ink Capsules** | `#03`, `#04`, `#07`, `#09`, `#12`, `#14`, `#17`, `#23`, `#29`, `#33`, `#48`, `#49`, `#61`, `#62`, `#65` | Primary buttons, active category pills, active tab capsule, checked switches, and checked controls use Obsidian Ink (`#121214` / `#FFFFFF`) in light mode and Pure White (`#FAFAFA` / `#000000`) in pure dark mode. |
| **Surgical Signal Accent** | `#14`, `#24`, `#28`, `#40`, `#41`, `#44`, `#49` | Default theme primary is **Studio Vermilion** (`#F2551C` light / `#FF6A33` dark), reserved strictly for unread dots, favorites, error states, and high-signal badges — never flooding toolbars or backgrounds. |
| **Bespoke Non-M3 Controls & Dialogs** | `#05`, `#14`, `#15`, `#49`, `#62` | Custom `KmkDialog` (never M3 `AlertDialog`), `KmkTextField` (never M3 `OutlinedTextField`), `KmkSwitch` (never M3 `Switch`), `KmkCheckbox` / `KmkTriStateCheckbox` (never M3 `Checkbox`), `KmkRadioButton` (never M3 `RadioButton`), `KmkFilterChip` (never M3 `FilterChip`). |
| **Grouped Bento Rows & Inset Hairlines** | `#09`, `#14`, `#15`, `#24`, `#49` | Every settings tab, page, More menu, and picker groups rows inside `22.dp` rounded `KmkSurfaceContainer` cards separated by `16.dp`-inset `1.dp` `KmkHairlineDivider`s, with `38.dp` squircle icon wells and crisp trailing controls/chevrons. |
| **Crisp Editorial Typography + Tabular Numerals** | `#19`, `#21`, `#33`, `#39`, `#44`, `#65` | **Plus Jakarta Sans** (500–800, tight negative tracking) for display titles, headers, and CTAs; **Inter** (400–700) for body copy and labels; `fontFeatureSettings = "tnum"` for chapter numbers, counts, dates, and stats. |

---

## 2. The 10 Ironclad Design System Laws

1. **NEVER Generic, NEVER Material, NEVER Material 3, NEVER Material 3 Expressive.** Do not use `MaterialExpressiveTheme`, `DynamicMaterialExpressiveTheme`, stock M3 `AlertDialog`, `OutlinedTextField`, `Switch`, `Checkbox`, `TriStateCheckbox`, `RadioButton`, `FilterChip`, `TopAppBar`, edge-to-edge `NavigationBar`, skinny-underline `PrimaryTabRow`, or raw `ElevatedCard`.
2. **NEVER Sharp Corners.** Zero `RectangleShape`, zero `ZeroCornerSize`, zero `0.dp`–`4.dp` corners on visible UI elements. Use pre-allocated `KmkShapeTokens.*` / `KmkRadii.*` (`>= 8.dp` minimum).
3. **True Floating Frosted Chrome (`haze`).** Floating bottom capsule dock, navigation rail, cover lightbox, and floating reader bars use `dev.chrisbanes.haze` frosted blur over scrolling content with **zero** full-width opaque backing band behind floating docks.
4. **Pure Dark (AMOLED `#000000`) Default + Contrast Parity.** Default dark mode is Pure Dark AMOLED (`themeDarkAmoled = true`). Every text, icon, border, input, switch, and dialog must pass strong readability contrast in both Light and Pure Dark.
5. **1.dp Structural Hairline Borders.** Define card depth via surface value separation + `BorderStroke(1.dp, KmkTheme.colors.border)` — never blurry drop shadows or M3 `surfaceColorAtElevation(...)` mud.
6. **Inverted Ink Capsules for Primary Actions.** Primary CTAs, active tabs, checked switches/checkboxes/radios use `kmk.inkPill` / `kmk.onInkPill`. Reserve `kmk.accent` for surgical highlights.
7. **Framed Circular & Squircle Icon Actions.** Toolbar actions use `KmkCircleIconButton` (`40.dp` circle, `1.dp` border). Quick action clusters use `KmkActionTile` (`16.dp` squircle).
8. **Grouped Bento Lists & Exact Vertical/Horizontal Alignment.** Align icon wells, title/subtitle baselines, trailing switches/chevrons, and dialog buttons on strict shared vertical & horizontal axes inside `KmkSurfaceContainer` with `KmkHairlineDivider`.
9. **Editorial Display + Tabular Numerals.** Always use `KmkTypography` (`Plus Jakarta Sans` + `Inter`) via `MaterialTheme.typography.*` and `.tabular()` (`tnum`) for numbers, counts, chapter numbers, and dates.
10. **Zero Sponsor / Donation UI & Performance-First Rendering.** Zero sponsor/donation buttons, links, or assets. Pre-allocate shapes (`KmkShapeTokens`), annotate state models `@Immutable`, remember `HazeStyle`, and avoid leaks.

---

## 3. Token Reference (`KmkTheme`)

All tokens live in `presentation-core/src/main/java/tachiyomi/presentation/core/theme/KmkDesignSystem.kt`.

### Color Tokens (`KmkTheme.colors`)

| Token | Studio Light | Studio Dark | Studio Pure Dark AMOLED (Default Dark) | Purpose |
|---|---|---|---|---|
| `canvas` | `#F3F3F6` | `#0E0E10` | `#000000` | Screen background |
| `card` | `#FFFFFF` | `#17171A` | `#111114` | Primary cards, dock, sheets |
| `cardElevated` | `#FFFFFF` | `#1F1F24` | `#1A1A1F` | Dialogs, popups, nested raised cards |
| `well` | `#EBEBF0` | `#232328` | `#1D1D23` | Recessed tracks, icon wells, inputs, inactive pills |
| `wellActive` | `#E0E0E7` | `#2D2D34` | `#282830` | Pressed/highlighted recessed states |
| `border` | `#DFDFE6` | `#2A2A31` | `#2A2A33` | Default `1.dp` structural hairline |
| `borderStrong` | `#C5C5D0` | `#3C3C46` | `#3F3F4B` | Focused/dialog `1.dp` border & unchecked tracks |
| `inkPill` | `#121214` | `#FAFAFA` | `#FAFAFA` | High-contrast primary CTA, active tab, checked control |
| `onInkPill` | `#FFFFFF` | `#0E0E10` | `#000000` | Label/icon on `inkPill` |
| `textPrimary` | `#101014` | `#F5F5F7` | `#FFFFFF` | Primary headings and body |
| `textSecondary` | `#52535C` | `#AEAFB8` | `#AEAFB8` | Secondary descriptions and metadata |
| `textTertiary` | `#767782` | `#7B7C86` | `#7B7C86` | Disabled states, chevrons, muted hints |
| `accent` | `#F2551C` | `#FF6A33` | `#FF6A33` | Surgical signal accent (`colorScheme.primary`) |
| `onAccent` | `#FFFFFF` | `#1A0700` | `#1A0700` | Text/icon on `accent` |
| `accentSoft` | RGB lerp 14% | RGB lerp 18% | RGB lerp 16% | Soft accent surface |
| `plaque` | `#141417` | `#141417` | `#141417` | Dark cover plaque |
| `onPlaque` | `#FFFFFF` | `#FFFFFF` | `#FFFFFF` | Text/icon on cover plaque |

### Radii Tokens (`KmkRadii` & pre-allocated `KmkShapeTokens`)

| Token | Value | Use |
|---|---|---|
| `Sheet` / `Dialog` / `Dock` | `28.dp` | Adaptive sheets, dialogs, floating bottom dock & rail |
| `CardLarge` | `22.dp` | Bento section containers, hero info card, empty-state icon frame |
| `Card` | `18.dp` | Standard cards, manga rows, chapter cards, grouped menus |
| `Tile` / `Input` | `16.dp` | Quick action squircle tiles, text inputs, filter items, dropdown cards |
| `TileInner` / `Cover` | `12.dp` | Standard manga covers, inner icon wells, nested controls |
| `CoverSmall` | `10.dp` | Compact list thumbnails |
| `Badge` / `Checkbox` | `8.dp` | Minimum allowed radius: badges, checkboxes |
| `Pill` | `999.dp` | Buttons, tabs, search bars, chips, switches, counters, drag handles |

---

## 4. Core Reusable Primitives (`KmkPrimitives.kt` & `KmkControls.kt`)

| Component | Purpose |
|---|---|
| `KmkCard` | `18.dp` rounded card, `1.dp` border, `0.dp` shadow |
| `KmkSurfaceContainer` | Grouped bento section card (`22.dp` radius, `1.dp` border) |
| `KmkHairlineDivider` | `1.dp` `kmk.border` divider with configurable horizontal inset |
| `KmkCircleIconButton` | `40.dp` tactile circle button with `1.dp` border |
| `KmkActionTile` | Squircle `16.dp` quick-action tile with icon + compact label |
| `KmkPillTabRow` | Scrollable full-pill tab bar (`kmk.inkPill` active) |
| `KmkSegmentedControl` | `kmk.well` capsule track with `kmk.inkPill` active segment |
| `KmkInkButton` / `KmkTonalButton` | Full-pill primary obsidian/white CTA & secondary bordered button |
| `KmkIconWell` | `36.dp`–`72.dp` squircle container for row/empty-state icons |
| `KmkDialog` / `KmkAlertDialog` | Custom `28.dp` rounded dialog on `androidx.compose.ui.window.Dialog` (zero M3 `AlertDialog`) |
| `KmkTextField` | Custom `16.dp` rounded `BasicTextField` input (`TextFieldState` & `String` overloads) |
| `KmkSwitch` | Custom animated spring pill toggle (zero M3 `Switch`) |
| `KmkCheckbox` / `KmkTriStateCheckbox` | Custom `8.dp` rounded squircle checkbox (zero M3 `Checkbox`) |
| `KmkRadioButton` | Custom tactile concentric circle radio (zero M3 `RadioButton`) |
| `KmkFilterChip` | Custom `999.dp` full-pill filter chip (zero M3 `FilterChip`) |
| `KmkLinearProgressIndicator` / `KmkCircularProgressIndicator` | Minimalist pill bar & stroke arc spinner |
