[简体中文](THIRD_PARTY_NOTICES.md) | **English**

# Third-Party Notices

This repository's own code is licensed under the MIT License (see `LICENSE`). The following third-party assets/components are used or referenced:

| Component | Author | License | Usage |
|---|---|---|---|
| Material Symbols (outlined, 24px) | Google | Apache License 2.0 | Icon paths in `ui/.../icons/WqIcons.kt` (`mood`, `mic`, `keyboard_tab`, `trophy`, `dark_mode` and more Material Symbols; from `google/material-design-icons`, Apache-2.0) |
| Roboto Flex (`RobotoFlex.ttf`) | Google Fonts | SIL Open Font License 1.1 | `demo/src/main/assets/fonts/RobotoFlex.ttf` + `OFL.txt` |
| Jetpack Compose / Compose for Wear OS / Wear Material 3 / AndroidX | Google / JetBrains | Apache License 2.0 | Gradle dependencies (see `ui/build.gradle.kts`); source not redistributed |
| Coil 3 (`coil-compose` / `coil-gif` 3.7.0) | coil-kt | Apache License 2.0 | animated stickers (GIF) and local image decoding/playback (Gradle dependencies in `ui/build.gradle.kts`; source not redistributed) |
| Animated sticker GIFs (`demo/src/main/assets/stickers/*.gif`) | this project (script-drawn, original) | MIT (part of this project) | three original looping stickers (heartbeat / bouncing ball / spinning star; 96×96 transparent GIF); no third-party artwork |
| QQ logo (`WqIcons.QqLogo`) | Tencent QQ (trademark/image) | redrawn for UI demo only | hand-drawn approximation, not an official asset; rights belong to Tencent |
| App launcher icon (`ui/src/main/res/mipmap-*/ic_launcher*`, QQ penguin adaptive icon) | upstream WearQQ / Tencent QQ (trademark/image) | used only to reproduce the UI | taken from the original app's resources (`mipmap-anydpi/ic_launcher.xml` + background/foreground/monochrome PNGs) so the launcher icon matches the original; rights belong to the original author / Tencent |
| Statement/licence texts `demo/src/main/assets/wq/*.txt` (non-commercial statement, disclaimer, CN Wear Overlay licence) | upstream WearQQ UI copy | used only to reproduce the UI | copyright belongs to the original author; replace with placeholder text if notified |

## Notes

- `ui` module is an independent reimplementation of a Wear OS chat/social UI in Jetpack Compose. It contains no QQ protocol or engine code; apart from the app launcher icon matching the original (`mipmap-*/ic_launcher*`), it contains no original APK resources.
- The UI was originally built as the standalone UI layer of the WearQQ remake project; Kotlin package / namespace names (`rebuild.shell.ui`) are kept for upstream synchronization.
- Material Symbols icons are embedded as path data in `WqIcons.kt`; Apache-2.0 requires keeping this notice. If you redistribute, keep this file.
