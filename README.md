<div align="center">

# KomiKuru

Custom Android manga reader (`app.kokruin`) with a bespoke rounded tactile design system, frosted `haze` depth, Pure Dark AMOLED default, and performance-tuned navigation.

[![CI](https://img.shields.io/github/actions/workflow/status/asmodeus-oos/komikku/build_push.yml?labelColor=111114&label=CI)](https://github.com/asmodeus-oos/komikku/actions/workflows/build_push.yml)
[![License: Apache-2.0](https://img.shields.io/github/license/asmodeus-oos/komikku?labelColor=111114&color=f2551c)](/LICENSE)
[![Releases](https://img.shields.io/github/v/release/asmodeus-oos/komikku?labelColor=111114&label=Release)](https://github.com/asmodeus-oos/komikku/releases)

</div>

## Highlights

- **Bespoke Tactile Studio UI**: Zero generic Material / M3 Expressive components or sharp corners — rounded concentric cards, custom controls, dialogs, and bundled Plus Jakarta Sans + Inter typography.
- **Frosted Depth (`haze`)**: Hardware-accelerated frosted glass chrome across navigation dock/rail, top bars, tab pills, manga card footers, chapter badges, and floating action bars.
- **Pure Dark (AMOLED) Default**: Crisp `#000000` dark canvas with balanced contrast in both Light and Dark themes.
- **Modern Editorial Manga Detail**: Full-bleed hero artwork with panoramic support, ambient blur backdrop, curved diagonal sweep, frosted circular read CTA, and sleek action strip.
- **Smooth Navigation & Performance**: Zero-lag swipeable main tabs, instant Frame-0 navbar selection, optional hidden bottom-bar labels, and RenderNode-cached card blurs.

## Building

Requires JDK 21 and Android SDK (configured via `ANDROID_HOME`).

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

## Issues & Releases

- Repository: [github.com/asmodeus-oos/komikku](https://github.com/asmodeus-oos/komikku)
- Releases: [github.com/asmodeus-oos/komikku/releases](https://github.com/asmodeus-oos/komikku/releases)
- Issues: [github.com/asmodeus-oos/komikku/issues](https://github.com/asmodeus-oos/komikku/issues)

## License

Licensed under the [Apache License 2.0](/LICENSE).
