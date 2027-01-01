**简体中文** | [English](README.en.md)

# WearQQ UI

> [!NOTE]
> **AI 参与说明**：本项目在代码编写、文档撰写与测试过程中使用了 AI 辅助。如果你介意由 AI 参与的项目，可以选择不使用。

> [!NOTE]
> **维护时间说明**：作者平时住宿，只能在周末维护本项目，因此 Issue / PR 的回复与更新可能会延迟到周末，敬请理解。

> 一个独立的 Wear OS 聊天/社交客户端 UI 套件 —— Kotlin + Jetpack Compose for Wear OS + Wear Material 3 Expressive。

<p align="center">
  <img src="docs/screenshots/chats.png" width="150" alt="chats" />
  <img src="docs/screenshots/contacts.png" width="150" alt="contacts" />
  <img src="docs/screenshots/qzone.png" width="150" alt="qzone" />
  <img src="docs/screenshots/me.png" width="150" alt="me" />
  <br/>
  <img src="docs/screenshots/chat-detail.png" width="150" alt="chat detail" />
  <img src="docs/screenshots/compose-message.png" width="150" alt="compose message" />
  <img src="docs/screenshots/voice-input.png" width="150" alt="voice input" />
  <img src="docs/screenshots/chat-empty.png" width="150" alt="empty chat" />
  <img src="docs/screenshots/emoji.png" width="150" alt="emoji panel" />
  <img src="docs/screenshots/sticker-chat.png" width="150" alt="animated sticker in chat" />
  <img src="docs/screenshots/sticker-emoji.png" width="150" alt="animated sticker panel" />
  <img src="docs/screenshots/appearance.png" width="150" alt="appearance" />
  <img src="docs/screenshots/appearance-dark.png" width="150" alt="appearance dark" />
</p>

## 这是什么

这是仿照 WearQQ Next（一个 Wear OS 手表端第三方 QQ 客户端）进行重构的**独立的 UI 部分**，在复刻 UI 的同时进行一些改动；一套可直接运行、可复用的圆形表盘聊天/社交界面套件。

演示包按真实使用场景呈现界面，包括存储占用、功能支持和操作体验。演示包只提供界面演示，联网功能保持停用，不发起网络请求。

- **纯 UI 演示**：不含任何 QQ 内核、协议或账号能力；也不包含原版 APK 的代码与资源（唯一例外：为与 Launcher 图标一致而引入的原版应用图标）。仓库内所有界面代码均为自研 Compose 代码。演示数据为合成示例数据（`DemoBackend`）。界面按真实使用场景呈现。联网功能保持停用。
- **一个接口接世界**：UI 只依赖 `WqBackend`（`StateFlow<WqMainData>` + 动作方法）。本仓库自带 `demo` 模块，用 `DemoBackend` 即可离线跑起来；换成自己的实现即可接任意数据源。
- **为小圆屏而作**：Wear OS 手表（456×456 圆屏、Material You 动态取色、Wear M3 Expressive 动效）。
- **与原版 UI 的不同与改进**：详见 [docs/vs-original.md](docs/vs-original.md)（Material You 动态色、Roboto Flex、Material Symbols Outlined、空态小奖杯、**新增的「深色模式」开关**、原版同款 Launcher 图标、自研组件，以及尚未实现/演示边界等）。

## 下载

已签名的演示 APK（包名 `rebuild.shell.demo`）发布在 GitHub Releases：<https://github.com/Furry31415936/wearqq-ui/releases>（最新版 **v0.3.0**）。同一套 UI 的发布说明同时给出包名、版本、ABI、签名证书与 SHA-256。

## 功能一览

- **主界面四页**：聊天 / 好友群聊 / QQ 空间 / 我的（`HorizontalPager` + 顶部页头随列表滚动缩放；按钮胶囊/未读角标/分页圆点）。
- **导航**：系统返回逐级回退（设置子页页栈、详情路由与嵌套返回链、好友筛选、草稿均可保存，界面重建后保持）；默认不显示左上返回按钮，仅当设置打开「屏蔽返回键」时出现小胶囊「返回」作为退路。
- **会话列表**：置顶、免打扰、全部已读、长按全屏动作页（置顶 / 免打扰 / 标为已读 / 取消）；通知胶囊入口；未读角标与「全部已读」。
- **聊天页**：
  - 左右消息气泡（自己 / 对方）与长列表滚动；新消息到达时，自己发送或当前停在最新消息处才自动滚到底部，回看历史时不强制跳转。
  - 空态：`暂无消息` + `发条消息，和大家打个招呼吧` + 小奖杯（Pixel Watch 通知栏「You're all caught up」的奖杯梗，Material Symbols `trophy`）。
  - **底栏**：表情 / 按住录音 / 打开输入页 三枚胶囊（49.3×40dp、24dp 图标、间距 4dp、水平 36dp、距底 16dp）。
  - **按住录音**：按压展开整行胶囊 + 26 根音量波形（`spring(0.5, 400)`、两侧淡出 160ms）；松开时按住不足 **800ms** 弹 Toast「录音时间太短」且不发送；≥800ms 松手进入「语音输入」页（时长取自按住时长），在语音页点发送按钮发送「[语音消息]（演示）」；把手指移出按钮再松开为取消（弹「已取消发送」，不发送）；读屏用户可用语义点击切换开始/结束。
  - **滚动收起**：向下拖（回看历史）超过 16dp 底栏下滑自身高度 + 缩到 0.8 + 淡出；向最新方向滚动超过 16dp 或回到最新消息处恢复；始终停留在最新可见时保持展开。
  - 表情面板（4×4，点选直接发送）；**发消息页**（原版 `chatActions` 复刻）：居中标题「发消息」、输入卡（标签「消息」+ 多行输入 / 占位「输入消息」，自动聚焦，空文本时占位仍显示）、表情 / 按住录音 / 图片三键（图标 + 文案）、「插入语音文件」、「粘贴」（读系统剪贴板，空则吐司「剪贴板为空」）与「换行」（在光标处插入换行）、图标发送键（空文本禁用）；按住录音 ≥800ms 松手进入语音输入页；输入页与发动态支持草稿：返回/重进仍在（按会话保存），发送或发表成功后清空。
  - **语音输入页**（原版 `voiceInput` 复刻）：居中标题「语音输入」、亮色语音卡（▶ 录音完成 / 正在播放切换、32 根波形两端淡出、时长 `m:ss`）、文A「转文字」与圆箭头「重录」两枚图标键、浅色图标发送键；发送后回聊天页发「[语音消息]（演示）」；重录 / 返回回到调用页（聊天页或发消息页）。语音为演示：不真实录音 / 播放 / 转写，转文字、插入语音文件与图片选择弹吐司；两页右侧有细滚动条（按可见项比例绘制的装饰）。
  - **动态表情**（新增）：表情面板在 4×4 表情下方新增「动态表情」分区，3 个原创循环 GIF 贴纸（心跳 / 弹跳球 / 旋转星，`assets/stickers/`）；点选发送后聊天消息（96dp，直接显示在聊天页背景上、无气泡，透明区域透出页面背景）与面板缩略图（46dp）均由 Coil 3（`coil-compose` + `coil-gif` 3.7.0）的 `AsyncImage` / `AnimatedImageDecoder` 渲染并循环播放；会话列表预览显示「[动态表情]」。
  - **本地图片**（新增）：聊天静态图片消息（示例会话「陈屿」的封面图）、QQ空间动态图片缩略图与头像均由 Coil 3 的 `AsyncImage` 从 APK assets 加载本地原创图片（`assets/avatars/`、`assets/photos/`）；没有图片的头像回退首字占位。
- **通知中心 / 添加好友**：好友通知、群通知、已读、全部已读、同意/拒绝；碰一碰演示、搜索加好友、创建群聊演示（均为 UI 演示）。
- **联系人 / 群**：列表与详情；**空间**：页头三选项「发布动态 / 我的动态 / 动态消息」、动态列表、发布（纯文本演示）、点赞、详情、用户空间、动态消息（回复为外壳）；**我的**：资料卡、设置、声明与许可（assets 文本）、退出登录二次确认；**登录前引导**：欢迎、信号灯演示、选屏、隐私/非商业化声明/免责声明、二维码（隐私声明已按本项目实际改写：不读取 ANDROID_ID、不发起网络请求）。登录界面按真实使用场景呈现，联网登录保持停用。
- **设置**：按原版 1.8.7 的 18 条设置路由重建 17 页（首页 10 行 + 通用 / 外观主题 / 保活 / 通知 / 聊天 / 显示与缩放 / AI 功能设置 / 群聊 / 存储空间 / 开发者 / 猫娘助手及生效范围）；`wq_ui_settings` 持久化（写盘 300ms 节流）；已真实生效：长按触感反馈、保持屏幕常亮、屏蔽返回键（含确认框）、返回时先回消息、自定义主题色、调换输入和语音按钮、隐藏聊天页语音按钮、UI 大小缩放、聊天底栏上移、聊天文字大小、群聊显示头像、合并连续消息头等；其余为可操作并持久化的外壳。设置页顶部标注了本页哪些设置真实生效、哪些仅为演示（仅保存设置值）；**存储空间真实统计应用 cacheDir / filesDir**（当前占用 + 缓存/本地文件 + 图片/视频/语音/文件及其他分类），所选类型可真实清理缓存文件、所选会话可真实清理示例聊天记录（`WqBackend.clearChatMessages`）。AI 服务配置里 API Key 以「•」遮罩显示、留空不覆盖已保存的 Key；保存过的自定义服务可在「服务商与模型」里设为当前服务。联网功能保持停用。
- **外观主题**：按原版 `o50.a` 复刻强调色分组（「跟随系统强调色」单选行、12 色 3 列胶囊色块 + 选中态 18dp 圆角/2dp 描边/对勾、常显自定义颜色输入与「应用自定义颜色」行）与聊天背景区（选择/清除背景、变暗滑块）；另新增原版没有的**深色模式**三态选择（跟随系统 / 始终使用深色 / 始终使用浅色，持久化）。
- **主题**：`Wear MaterialTheme` 单一体系。优先 Wear 官方 `dynamicColorScheme()`（API 35+ 且开启表盘动态色），回退到内置浅/深色板（MCU seed `#4285F4`）；外观「深色模式」三态可显式强制深/浅（动态方案明暗不匹配时退回内置色板，自定义强调色仍生效）；**浅色模式下自定义/预设强调色会自动压暗到对浅色表面 ≥4.5:1（WCAG AA 对比度）**；Roboto Flex（`assets/fonts`）；`MotionScheme.expressive()`。
- **图标与 Launcher 图标**：Material Symbols outlined（内联 `ImageVector`，不依赖资源 ID）+ 外观主题页按原版使用 Material Symbols Filled（Palette / Image / Delete）+ `DarkMode` + 自绘 QQ logo（`WqIcons.QqLogo`）；**应用 Launcher 图标使用原版同款 QQ 企鹅自适应图标**（`ui/src/main/res/mipmap-*`，取自原版 APK，详见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)）。
- **圆屏适配经验**：`ScalingLazyColumn` 用 `autoCentering = null` 顶部对齐 + `initialCenterItemIndex = 0`；底部固定底栏 + 顶部胶囊滚动收放；布局尺寸全部按 456px 圆屏验证。

## 仓库结构

```
.
├─ ui/                     :ui —— Android Library，全部 UI 源码
│  ├─ build.gradle.kts
│  ├─ src/main/res/mipmap-*   应用 Launcher 图标（原版同款 QQ 企鹅自适应图标）
│  └─ src/main/kotlin/rebuild/shell/ui/
│     ├─ App.kt              WearQQApp / LocalWqBackend / StatementKind
│     ├─ backend/            WqBackend 接口 + NoopBackend
│     ├─ theme/              WearQQTheme（动态色/回退色板）、Typography（Roboto Flex）
│     ├─ icons/WqIcons.kt    Material Symbols outlined / 外观页 Filled 矢量图标 + QQ logo
│     ├─ login/              登录前引导流程（欢迎/声明/二维码）
│     ├─ main/               四页主界面 + 聊天页 + 详情页
│     │  ├─ MainScreen / ChatsPage / ContactsPage / QzonePage / MePage
│     │  ├─ ChatDetailScreen / ChatComposer（底栏+表情面板+输入页+波形）
│     │  ├─ AddFriendScreen / NotificationsScreen / SettingsScreen / …
│     │  ├─ components/      WqUi 通用组件（WqPillButton 等）
│     │  ├─ demo/DemoBackend.kt   合成示例数据（离线演示）
│     │  └─ model/MainModels.kt   数据模型
│     └─ screens/            M1-A 欢迎/声明/自检屏
├─ demo/                   :demo —— 演示 App（仅依赖 :ui）
│  └─ src/main/assets/       fonts/RobotoFlex.ttf、wq/*.txt（声明/许可文本）、stickers/*.gif、avatars/*.png、photos/*.jpg
└─ docs/screenshots/
```

> `ui` 的 Kotlin 包名 / namespace 保留为 `rebuild.shell.ui`（与上游原始工程一致，方便同步）；Fork 后可自行重命名。`demo` 的 applicationId 为 `rebuild.shell.demo`。

## 构建与运行

**环境要求**

- JDK 17+（本项目在 JDK 27 上验证）；
- Gradle 9.9.4（仓库带 `./gradlew`，首次会自动下载）；
- Android SDK Platform **API 37.2**（`compileSdk = 37.2`，AGP 9.5.3；Android Studio 需能识别该平台）；
- 设备/模拟器：Wear OS（minSdk 26 / targetSdk 37）
  - 最低支持 Android 8.0（API 26），对应 Wear OS 2.x（基于 Android 8.1 / API 27）及以上；Wear OS 1.x（Android 7.1 / API 25）不支持。Material You 动态取色需 Android 15+（API 35+）且表盘开启动态色，低版本自动回退到内置浅/深色板。
  - 同时打包 32 位与 64 位 ABI：`arm64-v8a`、`armeabi-v7a`、`x86_64`、`x86`。实际验证环境为 Wear OS 7.1 AVD（API 37.2，x86_64）；尚未在 Wear OS 2.x（API 27 左右）设备/模拟器上实测。

**从零准备环境（没有现成 Android 开发环境时）**

1. **JDK**：安装 JDK 17 或更高（本项目在 JDK 27 上验证），并设置 `JAVA_HOME`（或让 `java` 在 PATH 中）。
2. **Android SDK**：安装 Android Studio（首次启动按向导装 SDK），或只装 Android SDK Command-line Tools（解压到 `<sdk>/cmdline-tools/latest`，`sdkmanager` 在 `bin/` 下）。
3. **SDK 包**（Android Studio：Settings → Languages & Frameworks → Android SDK；命令行：`sdkmanager`）：
   - SDK Platform：**Android API 37.2**（`platforms;android-37.2`，`compileSdk = 37.2` 必需）；
   - Android SDK Platform-Tools（`platform-tools`，提供 `adb`）；
   - Android SDK Build-Tools **36.0.0**（`build-tools;36.0.0`；首次构建也会由 AGP 自动下载）；
   - 接受许可协议：`sdkmanager --licenses`。
4. **告诉 Gradle SDK 位置**（二选一）：
   - 设置环境变量 `ANDROID_HOME`（例如 Windows `C:\Users\<你>\AppData\Local\Android\Sdk`，macOS/Linux `$HOME/Android/Sdk`）；
   - 或在仓库根目录新建 `local.properties`（已在 `.gitignore` 中忽略），写入 `sdk.dir=<SDK 路径>`（Windows 的 `C:\...` 需转义为 `C\:\\...` 或改用正斜杠 `C:/...`）。
5. **Gradle**：无需单独安装；仓库自带 Gradle Wrapper 9.9.4，首次运行 `./gradlew` 会自动下载（需要联网）。首次构建还会从 Google Maven / Maven Central 下载依赖（包括 Coil 3 与 JUnit 4）。
6. **模拟器（可选）**：用 Android Studio Device Manager（或 `avdmanager`）创建 Wear OS 虚拟设备。实测环境为 **Wear OS 7.1、API 37.2、x86_64、圆形 454×454**（例如 Pixel Watch 3 45mm 配置）；也可使用 API 26 及以上的真实 Wear OS 设备。首次启动模拟器需要下载对应系统镜像。

**命令**

```bash
./gradlew :demo:assembleDebug
# 产物：demo/build/outputs/apk/debug/demo-debug.apk
adb install -r demo/build/outputs/apk/debug/demo-debug.apk

./gradlew :demo:assembleRelease
# 产物：demo/build/outputs/apk/release/demo-release-unsigned.apk（分发前需 zipalign + apksigner 签名）
```

也可以直接用 Android Studio 打开本仓库（根目录 `settings.gradle.kts` 已包含 `:ui` 与 `:demo`）并运行 `demo`。

> 说明：Compose 依赖使用了较新的 alpha/beta 版本（`compose 1.14.0-alpha03`、`wear-compose 1.8.0-beta01`、`material3 1.6.0-alpha03`），因此需要对应的新 compileSdk。见 `ui/build.gradle.kts`。动态表情使用 Coil 3（`io.coil-kt.coil3:coil-compose` + `coil-gif` 3.7.0，Apache-2.0）；只引入 GIF 解码与 Compose 渲染组件，不含 Coil 的网络组件，演示包不申请联网权限。

> Windows 下把命令中的 `./gradlew` 换成 `.\gradlew.bat`。

**构建检查（本地）**

```bash
./scripts/build-check.sh          # macOS / Linux
```

```powershell
pwsh -File scripts/build-check.ps1   # Windows PowerShell
```

脚本依次执行：`:ui:testDebugUnitTest`（`DemoBackend` 单元测试）→ `:demo:assembleDebug` → `:demo:assembleRelease`。CI 配置在 `.github/workflows/build.yml`（同样的 Gradle 任务；由 GitHub 托管 runner 执行，若其 SDK 源尚未提供 API 37.2，则以本地脚本的结果为准）。

## 接入自己的后端

1. 实现 `rebuild.shell.ui.backend.WqBackend`：
   - `val main: StateFlow<WqMainData>`：会话、消息、联系人、空间动态、通知、我的资料、动态表情（`stickers`）；
   - 动作方法（默认空实现）：`refreshMain` / `toggleChatPinned` / `toggleChatMuted` / `markChatRead` / `markAllChatsRead` / `sendChatMessage` / `sendChatSticker` / `toggleQzoneLike` / `publishQzonePost` / `markQzoneNoticesRead` / `markNoticeRead` / `markAllNoticesRead` / `handleNotice` / `sendFriendRequest` / `clearChatMessages` / `classExists`。
2. 参考 `ui/.../main/demo/DemoBackend.kt`（本地 `MutableStateFlow.update` 示例）与 `ui/.../main/model/MainModels.kt`（数据结构）。
3. 在入口调用 `WearQQApp(backend = YourBackend, startInMain = true)`（或从登录前流程开始 `startInMain = false`）。

服务端/协议/登录/录音/蓝牙等不在本仓库范围内。

> 资源由宿主提供：字体 `assets/fonts/RobotoFlex.ttf`（Google Fonts，OFL-1.1，随附 `OFL.txt`）、声明/许可文本 `assets/wq/*.txt`（沿用上游界面文案）、自绘素材 `assets/{stickers,avatars,photos}/`（本项目原创，`scripts/gen-demo-assets.py` 可重新生成头像与示例图片）。`:ui` 库不内置这些文件，宿主 App 需把它们打包进自己的 assets（示例见 `demo/src/main/assets/`）。

## 已知边界与说明

- 演示包按真实使用场景呈现界面，包括存储占用、功能支持和操作体验。演示包只提供界面演示，联网功能保持停用，不发起网络请求。
- 演示数据为合成数据，不代表任何真实账号。登录、语音、表情、碰一碰和创建群聊按真实使用场景呈现界面和操作体验。依赖联网的功能保持停用。
- `demo/src/main/assets/wq/*.txt` 为界面中「非商业化声明 / 免责声明 / CN Wear Overlay 许可」的展示文本（沿用自上游界面文案，版权归原作者）；字体 `RobotoFlex.ttf` 来自 Google Fonts（OFL-1.1，随附 `OFL.txt`）；`demo/src/main/assets/stickers/*.gif` 为本项目自绘的原创动态表情 GIF；`demo/src/main/assets/avatars/*.png` 与 `photos/*.jpg` 为本项目自绘的演示头像与示例图片（`scripts/gen-demo-assets.py` 生成）。详见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
- 本项目为个人学习/自用目的的 UI 复刻与重制，与腾讯 QQ 及原 WearQQ 作者无关；不提供 QQ 协议或账号能力，请勿用于商业用途或违反任何服务条款。
- 本仓库**不包含**：QQ 内核/协议、原版 APK、原版图标/图片资源（唯一例外：与原版一致的应用 Launcher 图标 `ui/src/main/res/mipmap-*`，权利归属见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)）、任何真实用户数据。

## 许可

[MIT](LICENSE)。第三方组件/素材许可见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
