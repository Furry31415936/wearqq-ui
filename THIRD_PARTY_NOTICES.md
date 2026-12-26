# Third-Party Notices / 第三方声明

This repository's own code is licensed under the MIT License (see `LICENSE`).
The following third-party assets / components are used or referenced:

本仓库自有代码采用 MIT 许可（见 `LICENSE`）。以下第三方素材/组件被使用或引用：

| Component / 组件 | Author / 作者 | License / 许可 | Usage / 用途 |
|---|---|---|---|
| Material Symbols (outlined, 24px) | Google | Apache License 2.0 | `ui/.../icons/WqIcons.kt` 中的矢量图标路径（`mood`、`mic`、`keyboard_tab`、`trophy` 等 29 个 Material Symbols；源自 `google/material-design-icons`，Apache-2.0） |
| Roboto Flex (`RobotoFlex.ttf`) | Google Fonts | SIL Open Font License 1.1 | `demo/src/main/assets/fonts/RobotoFlex.ttf` + `OFL.txt` |
| Jetpack Compose / Compose for Wear OS / Wear Material 3 / AndroidX | Google / JetBrains | Apache License 2.0 | Gradle 依赖（见 `ui/build.gradle.kts`），未随仓库分发源码 |
| QQ logo（`WqIcons.QqLogo`） | 腾讯 QQ（商标/形象） | 仅为 UI 演示重绘 | 自绘近似矢量，非官方素材；相关权利归腾讯所有 |
| 声明/许可文本 `demo/src/main/assets/wq/*.txt`（非商业化声明、免责声明、CN Wear Overlay 许可） | 上游 WearQQ 项目界面文案 | 仅作界面展示复刻 | 文本版权归原作者；如涉权利问题请提出，将替换为示意文本 |

Notes / 备注：

- `ui` module is an independent reimplementation of a Wear OS chat/social UI in Jetpack Compose.
  It contains no QQ protocol, engine code, or original APK resources.
- The UI was originally built as the standalone UI layer of the WearQQ remake project;
  Kotlin package / namespace names (`rebuild.shell.ui`) are kept for upstream synchronization.
- Material Symbols icons are embedded as path data in `WqIcons.kt`; Apache-2.0 requires keeping
  this notice. If you redistribute, keep this file.
