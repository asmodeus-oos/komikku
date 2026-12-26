<div align="center">

# KomiKuru

**Custom-designed Android manga reader (`app.kokruin`) built with the Tactile Studio design system, grain-free frosted `haze` depth, Pure Dark AMOLED default, and performance-tuned navigation.**

[![CI](https://img.shields.io/github/actions/workflow/status/asmodeus-oos/komikku/build_push.yml?labelColor=111114&label=CI)](https://github.com/asmodeus-oos/komikku/actions/workflows/build_push.yml)
[![License: Apache-2.0](https://img.shields.io/github/license/asmodeus-oos/komikku?labelColor=111114&color=f2551c)](/LICENSE)
[![Releases](https://img.shields.io/github/v/release/asmodeus-oos/komikku?labelColor=111114&label=Release)](https://github.com/asmodeus-oos/komikku/releases)

[Download Latest Release](https://github.com/asmodeus-oos/komikku/releases/latest) · [Screenshots](#screenshots) · [Features](#features) · [Building](#building)

</div>

---

## Screenshots

| Screen | Pure Dark (AMOLED Default) | Light Mode |
|:------:|:--------------------------:|:----------:|
| **Library** | <img src="docs/screenshots/dark/01_library.png" width="260" alt="Library Dark" /> | <img src="docs/screenshots/light/01_library.png" width="260" alt="Library Light" /> |
| **Library Filters** | <img src="docs/screenshots/dark/02_library_filters.png" width="260" alt="Library Filters Dark" /> | <img src="docs/screenshots/light/02_library_filters.png" width="260" alt="Library Filters Light" /> |
| **Manga Detail** | <img src="docs/screenshots/dark/08_manga_detail.png" width="260" alt="Manga Detail Dark" /> | <img src="docs/screenshots/light/08_manga_detail.png" width="260" alt="Manga Detail Light" /> |
| **Updates (Activity Grid)** | <img src="docs/screenshots/dark/03_updates.png" width="260" alt="Updates Dark" /> | <img src="docs/screenshots/light/03_updates.png" width="260" alt="Updates Light" /> |
| **History (Activity Grid)** | <img src="docs/screenshots/dark/04_history.png" width="260" alt="History Dark" /> | <img src="docs/screenshots/light/04_history.png" width="260" alt="History Light" /> |
| **Browse → Sources** | <img src="docs/screenshots/dark/05_browse_sources.png" width="260" alt="Browse Sources Dark" /> | <img src="docs/screenshots/light/05_browse_sources.png" width="260" alt="Browse Sources Light" /> |
| **Browse → Extensions** | <img src="docs/screenshots/dark/06_browse_extensions.png" width="260" alt="Browse Extensions Dark" /> | <img src="docs/screenshots/light/06_browse_extensions.png" width="260" alt="Browse Extensions Light" /> |
| **Extension Stores** | <img src="docs/screenshots/dark/07_extension_stores.png" width="260" alt="Extension Stores Dark" /> | <img src="docs/screenshots/light/07_extension_stores.png" width="260" alt="Extension Stores Light" /> |
| **Settings → Appearance** | <img src="docs/screenshots/dark/09_settings_appearance.png" width="260" alt="Settings Appearance Dark" /> | <img src="docs/screenshots/light/09_settings_appearance.png" width="260" alt="Settings Appearance Light" /> |

---

## Features

### Tactile Studio Design System
- **Pure Dark (AMOLED) Default** (`ThemeMode.DARK` + `#000000` canvas) with crisp contrast across both Pure Dark and Light themes.
- **Zero generic Material / M3 Expressive UI**: bespoke `Kmk*` components for dialogs, sheets, inputs, switches, checkboxes, radio buttons, sliders, and filter chips with bundled **Plus Jakarta Sans** + **Inter** typography.
- **Zero sharp corners**: concentric rounded card, sheet, cover, and button geometry (minimum `8.dp` radius).
- **Theme-coherent selection top bars**: multi-select/action mode uses frosted tinted `kmkActionModeHazeStyle` with an accent count pill and bottom hairline (never harsh light/dark inversion).
- **Symmetrical floating bottom sheets**: edge-to-edge scrim with equal `left == right == bottom == 14.dp` margins on gesture navigation (and automatic 3-button nav clearance).
- **Zero sponsor or donation clutter** anywhere in the app.

### Frosted Depth (`haze`) & Smooth 90Hz Performance
- **Grain-free frosted blur** (`noiseFactor = 0f`, `HazeInputScale.Fixed(0.5f)`) across top app bars, floating bottom navigation dock, Browse bottom sub-tab dock, Manga Detail buttons/tags/recommendations, and reader bars.
- **Zero-lag swipeable navigation** with Frame-0 tab highlighting, deferred `settledPage` sync, and an optional **Hide bottom bar labels** toggle in Settings → Appearance.
- **RenderNode-cached blurred cover footers** (`Modifier.blur(16.dp)` clipped strictly to title strips on API 31+) for smooth 90fps scrolling with zero per-card `HazeState` overhead.
- Non-cyclic haze architecture and off-main-thread Updates grouping.

### Editorial Screens & Merged Activity
- **Manga Detail**: full-bleed diagonal hero artwork with panoramic cover support, ambient blur backdrop, divider-free layout, frosted glass tags/buttons, and sleek action strip.
- **Updates & History Grids**: responsive 2–4 column `GridCells.Adaptive(156.dp)` poster cards with full-span date headers, unread/bookmark/`+N` group pills, floating download/delete/favorite circles, and accent Resume Play controls.
- **Merge Updates & History**: optional toggle in Settings → Appearance to combine both into a single **Activity** tab.

### Browse & Pre-Shipped Extension Stores
- **Bottom-docked Browse sub-tabs** (`Sources`, `Feed`, `Extensions`, `Migrate`) floating right above the main navigation bar for effortless thumb reach.
- Generous full-width CTAs across Extensions and Extension Stores (`Add extension store`, `Update all`, `Restore default stores`).
- **Pre-shipped live extension stores** (auto-seeded and indexed on first launch with offline-safe retry):
  - **Keiyoushi** (`index.pb`)
  - **Yūzōnō** (`repo.json`)

### Reliability & Upstream Fixes
Synced with upstream bug, security, and stability improvements:
- **Cloudflare & WebView**: `WebViewProxy` matching OkHttp IP, partitioned `cf_clearance` cleanup, redirect-target solving, client hints & Chrome version alignment, Android phone UA fallback, deadlock prevention, and WebView renderer-crash isolation.
- **Discord & Incognito**: token scrubbing from logs, safer login/account removal with confirmation dialog (`KmkAlertDialog`), account-switch stability, backup privacy filtering, NSFW/unknown hiding, and incognito respect for merged entries.
- **Storage, Export & Logging**: UniFile full-overwrite update, atomic local cover updates, persistent backup/export choices across process recreation, and idle log file closing to prevent background kills.

---

## Downloads

Download signed APKs from the [Releases page](https://github.com/asmodeus-oos/komikku/releases):

| APK | Recommended For |
|-----|-----------------|
| `KomiKuru-*-arm64-v8a.apk` | Most modern Android phones (64-bit ARM) |
| `KomiKuru-*-armeabi-v7a.apk` | Older 32-bit ARM devices |
| `KomiKuru-*-x86_64.apk` | Emulators / Chromebooks (64-bit x86) |
| `KomiKuru-*-x86.apk` | Legacy 32-bit x86 emulators |
| `KomiKuru-*-universal.apk` | Universal (all architectures) |

- **Package ID:** `app.kokruin` (installs cleanly alongside other readers)
- **Signing Certificate SHA-256:** `8298bd0284c5b3aa9cd01c1f18fa83026cccdc3e118367986a51593e2d30fbbf`

---

## Building

Requires **JDK 21** and the **Android SDK** (`ANDROID_HOME`).

```bash
./gradlew spotlessCheck
./gradlew testDebugUnitTest
./gradlew assembleRelease
```

For signed release builds, set:
- `KOMIKURU_KEYSTORE_PATH`
- `KOMIKURU_KEYSTORE_PASSWORD`
- `KOMIKURU_KEY_ALIAS`
- `KOMIKURU_KEY_PASSWORD`

---

## Links & License

- **Repository:** [github.com/asmodeus-oos/komikku](https://github.com/asmodeus-oos/komikku)
- **Releases:** [github.com/asmodeus-oos/komikku/releases](https://github.com/asmodeus-oos/komikku/releases)
- **Issues:** [github.com/asmodeus-oos/komikku/issues](https://github.com/asmodeus-oos/komikku/issues)

Licensed under the [Apache License 2.0](/LICENSE).
