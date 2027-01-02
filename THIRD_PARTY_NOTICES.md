**简体中文** | [English](THIRD_PARTY_NOTICES.en.md)

# 第三方声明

本仓库自有代码采用 MIT 许可（见 `LICENSE`）。以下第三方素材/组件被使用或引用：

| 组件 | 作者 | 许可 | 用途 |
|---|---|---|---|
| Material Icons for Compose（`androidx.compose.material:material-icons-core` / `material-icons-extended` 1.7.8） | Google | Apache License 2.0 | `WqIcons.X` 的官方图标（Outlined / AutoMirrored.Outlined / Filled）；Gradle 依赖，未随仓库分发源码。`material-icons-extended` 已被 Google 标记 deprecated，但仍是官方完整图标集 |
| GitHub 图标（`WqIcons.GitHub`） | Simple Icons | CC0 1.0 | 关于页「本项目仓库」行的 GitHub 标识（path 来自 `simple-icons/simple-icons` 的 `github.svg`，CC0-1.0）；GitHub 是 GitHub, Inc. 的商标，仅作指向仓库的标识使用，与 GitHub 无关联 |
| Roboto Flex | Google Fonts | SIL Open Font License 1.1 | `demo/src/main/assets/fonts/RobotoFlex.ttf` + `OFL.txt` |
| Jetpack Compose / Compose for Wear OS / Wear Material 3 / AndroidX | Google / JetBrains | Apache License 2.0 | Gradle 依赖（见 `ui/build.gradle.kts`），未随仓库分发源码 |
| Coil 3（`coil-compose` / `coil-gif` 3.7.0） | coil-kt | Apache License 2.0 | 动态表情（GIF）与本地图片解码/播放（`ui/build.gradle.kts` 依赖，未随仓库分发源码） |
| Wear Compose Navigation（`androidx.wear.compose:compose-navigation` 1.8.0-beta01） | Google | Apache License 2.0 | 预拉取依赖（`ui/build.gradle.kts`；当前代码未引用，未随仓库分发源码） |
| Horologist Compose Layout（`com.google.android.horologist:horologist-compose-layout` 0.7.15） | Google | Apache License 2.0 | 预拉取依赖（`ui/build.gradle.kts`；当前未接入，未随仓库分发源码） |
| Media3 ExoPlayer（`androidx.media3:media3-exoplayer` 1.11.2） | Google | Apache License 2.0 | 预拉取依赖（`ui/build.gradle.kts`；当前未接入，未随仓库分发源码；其清单合并带入 `ACCESS_NETWORK_STATE` / `WAKE_LOCK` 权限，无 `INTERNET`） |
| ZXing core（`com.google.zxing:core` 3.6.0） | ZXing Authors | Apache License 2.0 | 登录前二维码页本地生成演示码（`login/LoginPages.kt`；未随仓库分发源码） |
| Wear Remote Interactions（`androidx.wear:wear-remote-interactions` 1.2.0） | Google | Apache License 2.0 | `:demo` 关于页仓库栏把链接发到已配对手机（宿主实现；依赖 Play Services Wearable / Guava 等传递库，未随仓库分发源码） |
| 动态表情 GIF（`demo/src/main/assets/stickers/*.gif`） | 本项目自绘（脚本生成） | MIT（随本项目） | 3 个原创循环动画贴纸（心跳 / 弹跳球 / 旋转星，96×96 透明 GIF），未使用第三方素材 |
| 演示头像与示例图片（`demo/src/main/assets/avatars/*.png`、`photos/*.jpg`） | 本项目自绘（`scripts/gen-demo-assets.py` 生成） | MIT（随本项目） | 10 个几何抽象头像（128×128）与 4 张示例图片（480×360），供 Coil 从本地 asset 加载；未使用第三方素材或真实照片 |
| 演示语音 WAV（`demo/src/main/assets/audio/*.wav`） | 本项目生成（`scripts/gen-voice-assets.py` 合成纯音） | MIT（随本项目） | 3 段演示音频（3 / 6 / 10 秒，8 kHz 单声道 16-bit WAV），供「插入语音文件」选择器与语音页播放；不含第三方录音或素材 |
| QQ logo（`WqIcons.QqLogo`） | 腾讯 QQ（商标/形象） | 仅为 UI 演示重绘 | 自绘近似矢量，非官方素材；相关权利归腾讯所有 |
| 应用图标（`ui/src/main/res/mipmap-*/ic_launcher*`，QQ 企鹅自适应图标） | 上游 WearQQ / 腾讯 QQ（商标/形象） | 仅作界面复刻展示 | 取自原版应用资源（`mipmap-anydpi/ic_launcher.xml` + background/foreground/monochrome PNG），用于 Launcher 图标与原版一致；相关权利归原权利人/腾讯所有 |
| 声明/许可文本 `demo/src/main/assets/wq/*.txt`（非商业化声明、免责声明、CN Wear Overlay 许可） | 上游 WearQQ 项目界面文案 | 仅作界面展示复刻 | 文本版权归原作者；如涉权利问题请提出，将替换为示意文本 |
| 关于页原开发者头像（`demo/src/main/assets/avatars/original/moye.jpg` / `qinxian.webp`） | 上游 WearQQ 1.8.7 原作者 | 版权归原作者；不适用本项目 MIT 许可 | 从原版 1.8.7 `res/drawable` 取得的原开发者头像，用于「原开发者」署名展示；宿主未提供时回退文字头像 |

## 备注

- `ui` 模块是 Wear OS 聊天/社交 UI 的独立重实现（Jetpack Compose），不包含 QQ 协议或内核代码，也不包含原版 APK 代码。仓库包含少量与原版界面一致的视觉资源（应用 Launcher 图标 `mipmap-*/ic_launcher*`、关于页原开发者头像 `demo/src/main/assets/avatars/original/`）以及上游界面/声明文案，权利归属见上表。
- 该 UI 源自 WearQQ 重制项目的独立 UI 层；Kotlin 包名 / namespace（`rebuild.shell.ui`）为与上游同步而保留。
- 图标改用官方 Compose Material Icons 依赖（Apache-2.0）；仅 QQ logo 与 GitHub 图标仍为 `WqIcons.kt` 内联矢量，前者版权归腾讯、后者为 CC0。再分发时请保留本文件。
