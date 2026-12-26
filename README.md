# WearQQ UI

> 一个独立的 Wear OS 聊天/社交客户端 UI 套件 —— Kotlin + Jetpack Compose for Wear OS + Wear Material 3 Expressive。  
> A standalone Wear OS chat / social client UI kit built with Kotlin, Jetpack Compose for Wear OS and Wear Material 3 Expressive.

[中文](#中文) · [English](#english)

<p align="center">
  <img src="docs/screenshots/chats.png" width="150" alt="chats" />
  <img src="docs/screenshots/contacts.png" width="150" alt="contacts" />
  <img src="docs/screenshots/qzone.png" width="150" alt="qzone" />
  <img src="docs/screenshots/me.png" width="150" alt="me" />
  <br/>
  <img src="docs/screenshots/chat-detail.png" width="150" alt="chat detail" />
  <img src="docs/screenshots/chat-empty.png" width="150" alt="empty chat" />
  <img src="docs/screenshots/emoji.png" width="150" alt="emoji panel" />
</p>

---

## 中文

### 这是什么

这是仿照 WearQQ Next（一个 Wear OS 手表端第三方 QQ 客户端）进行重构的**独立的 UI 部分**，在复刻 UI 的同时进行一些改动：一套可直接运行、可复用的圆形表盘聊天/社交界面套件。

- **纯 UI**：不含任何 QQ 内核、协议、账号、网络逻辑；也不包含原版 APK 的代码与资源。仓库内所有界面代码均为自研 Compose 代码，演示数据全部是合成的示例数据（`DemoBackend`）。
- **一个接口接世界**：UI 只依赖 `WqBackend`（`StateFlow<WqMainData>` + 动作方法）。本仓库自带 `demo` 模块，用 `DemoBackend` 即可离线跑起来；换成自己的实现即可接任意数据源。
- **为小圆屏而作**：Wear OS 手表（456×456 圆屏、Material You 动态取色、Wear M3 Expressive 动效）。
- **与原版 UI 的不同与改进**：详见 [docs/vs-original.md](docs/vs-original.md)（Material You 动态色、Roboto Flex、Material Symbols Outlined、空态小奖杯、自研组件，以及尚未实现/演示边界等）。

### 功能一览

- **主界面四页**：聊天 / 好友群聊 / QQ 空间 / 我的（`HorizontalPager` + 顶部页头随列表滚动缩放；按钮胶囊/未读角标/分页圆点）。
- **会话列表**：置顶、免打扰、全部已读、长按菜单；通知胶囊入口；未读角标与「全部已读」。
- **聊天页**：
  - 左右消息气泡（自己 / 对方）、发送后自动滚到最后一条、长列表滚动。
  - 空态：`暂无消息` + `发条消息，和大家打个招呼吧` + 小奖杯（Pixel Watch 通知栏「You're all caught up」的奖杯梗，Material Symbols `trophy`）。
  - **底栏**：表情 / 按住录音 / 打开输入页 三枚胶囊（49.3×40dp、24dp 图标、间距 4dp、水平 36dp、距底 16dp）。
  - **按住录音**：按压展开整行胶囊 + 26 根音量波形（`spring(0.5, 400)`、两侧淡出 160ms）；松开时按住不足 **800ms** 弹 Toast「录音时间太短」且不发送；≥800ms 发送演示语音消息。
  - **滚动收起**：向下拖（回看历史）超过 16dp 底栏下滑自身高度 + 缩到 0.8 + 淡出；向最新方向滚动超过 16dp 或回到最新消息处恢复；始终停留在最新可见时保持展开。
  - 表情面板（4×4，点选直接发送）、输入页（`ImeAction.Send` + 发送按钮，自动聚焦）。
- **通知中心 / 添加好友**：好友通知、群通知、已读、全部已读、同意/拒绝；碰一碰演示、搜索加好友、创建群聊演示（均为 UI 演示）。
- **联系人 / 群**：列表与详情；**空间**：动态列表、点赞、详情；**我的**：资料卡、设置、声明与许可（assets 文本）；**登录前引导**：欢迎、信号灯演示、选屏、隐私/非商业化声明/免责声明、二维码占位。
- **主题**：`Wear MaterialTheme` 单一体系。优先 Wear 官方 `dynamicColorScheme()`（API 35+ 且开启表盘动态色），回退到内置浅/深色板（MCU seed `#4285F4`）；Roboto Flex（`assets/fonts`）；`MotionScheme.expressive()`。
- **图标**：Material Symbols outlined（内联 `ImageVector`，不依赖资源 ID）+ 自绘 QQ logo（`WqIcons.QqLogo`），共 30 个。
- **圆屏适配经验**：`ScalingLazyColumn` 用 `autoCentering = null` 顶部对齐 + `initialCenterItemIndex = 0`；底部固定底栏 + 顶部胶囊滚动收放；布局尺寸全部按 456px 圆屏验证。

### 仓库结构

```
.
├─ ui/                     :ui —— Android Library，全部 UI 源码
│  ├─ build.gradle.kts
│  └─ src/main/kotlin/rebuild/shell/ui/
│     ├─ App.kt              WearQQApp / LocalWqBackend / StatementKind
│     ├─ backend/            WqBackend 接口 + NoopBackend
│     ├─ theme/              WearQQTheme（动态色/回退色板）、Typography（Roboto Flex）
│     ├─ icons/WqIcons.kt    Material Symbols outlined 矢量图标 + QQ logo
│     ├─ login/              登录前引导流程（欢迎/声明/二维码占位）
│     ├─ main/               四页主界面 + 聊天页 + 详情页
│     │  ├─ MainScreen / ChatsPage / ContactsPage / QzonePage / MePage
│     │  ├─ ChatDetailScreen / ChatComposer（底栏+表情面板+输入页+波形）
│     │  ├─ AddFriendScreen / NotificationsScreen / SettingsScreen / …
│     │  ├─ components/      WqUi 通用组件（WqPillButton 等）
│     │  ├─ demo/DemoBackend.kt   合成示例数据（离线演示）
│     │  └─ model/MainModels.kt   数据模型
│     └─ screens/            M1-A 欢迎/声明/自检屏
├─ demo/                   :demo —— 演示 App（仅依赖 :ui）
│  └─ src/main/assets/       fonts/RobotoFlex.ttf、wq/*.txt（声明/许可文本）
└─ docs/screenshots/
```

> `ui` 的 Kotlin 包名 / namespace 保留为 `rebuild.shell.ui`（与上游原始工程一致，方便同步）；Fork 后可自行重命名。`demo` 的 applicationId 为 `rebuild.shell.demo`。

### 构建与运行

**环境要求**

- JDK 17+（本项目在 JDK 27 上验证）；
- Gradle 9.9.4（仓库带 `./gradlew`，首次会自动下载）；
- Android SDK Platform **API 37.2**（`compileSdk = 37.2`，AGP 9.5.3；Android Studio 需能识别该平台）；
- 设备/模拟器：Wear OS（minSdk 26 / targetSdk 37）

**命令**

```bash
./gradlew :demo:assembleDebug
# 产物：demo/build/outputs/apk/debug/demo-debug.apk
adb install -r demo/build/outputs/apk/debug/demo-debug.apk
```

也可以直接用 Android Studio 打开本仓库（根目录 `settings.gradle.kts` 已包含 `:ui` 与 `:demo`）并运行 `demo`。

> 说明：Compose 依赖使用了较新的 alpha/beta 版本（`compose 1.14.0-alpha03`、`wear-compose 1.8.0-beta01`、`material3 1.6.0-alpha03`），因此需要对应的新 compileSdk。见 `ui/build.gradle.kts`。

### 接入自己的后端

1. 实现 `rebuild.shell.ui.backend.WqBackend`：
   - `val main: StateFlow<WqMainData>`：会话、消息、联系人、空间动态、通知、我的资料；
   - 动作方法（默认空实现）：`refreshMain` / `toggleChatPinned` / `toggleChatMuted` / `markChatRead` / `markAllChatsRead` / `sendChatMessage` / `toggleQzoneLike` / `markNoticeRead` / `markAllNoticesRead` / `handleNotice` / `sendFriendRequest` / `classExists`。
2. 参考 `ui/.../main/demo/DemoBackend.kt`（本地 `MutableStateFlow.update` 示例）与 `ui/.../main/model/MainModels.kt`（数据结构）。
3. 在入口调用 `WearQQApp(backend = YourBackend, startInMain = true)`（或从登录前流程开始 `startInMain = false`）。

服务端/协议/登录/录音/蓝牙等不在本仓库范围内。

### 已知边界与说明

- 演示数据为合成数据，不代表任何真实账号；登录二维码为占位、语音为合成波形（不申请录音权限、不真正录音）、表情以文本 emoji 发送、碰一碰/创建群聊为入口演示。
- `demo/src/main/assets/wq/*.txt` 为界面中「非商业化声明 / 免责声明 / CN Wear Overlay 许可」的展示文本（沿用自上游界面文案，版权归原作者）；字体 `RobotoFlex.ttf` 来自 Google Fonts（OFL-1.1，随附 `OFL.txt`）。详见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
- 本项目为个人学习/自用目的的 UI 复刻与重制，与腾讯 QQ 及原 WearQQ 作者无关；不提供 QQ 协议或账号能力，请勿用于商业用途或违反任何服务条款。
- 本仓库**不包含**：QQ 内核/协议、原版 APK、原版图标/图片资源、任何真实用户数据。

### 许可

[MIT](LICENSE)。第三方组件/素材许可见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。

---

## English

### What is this

This is the **standalone UI part** rebuilt by re-creating WearQQ Next (a third-party QQ client for Wear OS), with some changes made while recreating the UI: a self-contained, reusable UI kit for circular smartwatches — chat & social screens built with Kotlin and Jetpack Compose for Wear OS.

- **Pure UI**: no QQ engine, protocol, account or network logic; no original APK code or assets. Every screen is our own Compose code, and every piece of demo data is synthetic (`DemoBackend`).
- **One interface to the world**: the UI only talks to `WqBackend` (`StateFlow<WqMainData>` plus action methods). The bundled `demo` module runs offline with `DemoBackend`; implement your own backend to feed real data.
- **Made for small round screens**: 456×456, Wear Material You dynamic color, Wear M3 Expressive motion.
- **Differences & improvements vs. the original**: see [docs/vs-original.md](docs/vs-original.md) (Material You dynamic colour, Roboto Flex, Material Symbols Outlined, the empty-state trophy, our own components, and what is not yet implemented / demo boundaries).

### Features

- **Four main tabs**: Chats / Contacts & Groups / Qzone / Me — `HorizontalPager` with a header that scrolls & scales, pill buttons, unread badges, page dots.
- **Chat list**: pin, mute, mark-all-read, long-press menu, notification capsule, unread badges.
- **Chat screen**:
  - Left/right message bubbles, auto-scroll to the newest message, long histories scroll.
  - Empty state: `暂无消息` / `发条消息，和大家打个招呼吧` + a little trophy (the Pixel Watch "You're all caught up!" trophy gag; Material Symbols `trophy`).
  - **Bottom bar**: three pills — emoji / hold-to-record / open-input (49.3×40dp, 24dp icons, 4dp gaps, 36dp horizontal padding, 16dp from the bottom).
  - **Hold to record**: the whole row expands into a capsule with a 26-bar waveform (`spring(0.5, 400)`, side buttons fade out in 160ms). Releasing before **800ms** shows a Toast "录音时间太短" and sends nothing; ≥800ms sends a demo voice message.
  - **Collapse on scroll**: dragging down into history by 16dp slides the bar down by its own height, scales it to 0.8 and fades it out; scrolling toward the newest (or reaching the latest message) brings it back; it stays visible while the newest message is visible.
  - Emoji panel (4×4, tap to send) and input page (`ImeAction.Send` + send button, auto-focused).
- **Notifications / Add friend**: friend & group notices, mark read, accept/decline; bump demo, search-add, create-group demo (all UI-only).
- **Contacts & groups**, **Qzone** feed / likes / post detail, **Me** profile / settings / statements & licenses, and a **pre-login onboarding** flow (welcome, signal demo, screen-fit, privacy / non-commercial statement / disclaimer, QR placeholder).
- **Theme**: single `Wear MaterialTheme`; Wear `dynamicColorScheme()` when available (API 35+ with watch dynamic color enabled), otherwise built-in light/dark schemes (MCU seed `#4285F4`); Roboto Flex (`assets/fonts`); `MotionScheme.expressive()`.
- **Icons**: Material Symbols outlined as inline `ImageVector`s (no resource IDs) + a hand-drawn QQ logo, 30 icons total.

### Repository layout

```
.
├─ ui/      :ui   Android library — all UI sources (rebuild.shell.ui.*)
├─ demo/    :demo Demo app (applicationId rebuild.shell.demo, assets: Roboto Flex, statement texts)
├─ docs/screenshots/
└─ gradlew, settings.gradle.kts, build.gradle.kts
```

### Build & run

**Requirements**

- JDK 17+ (verified on JDK 27);
- Gradle 9.9.4 (the `./gradlew` wrapper downloads it);
- Android SDK Platform **API 37.2** (`compileSdk = 37.2`, AGP 9.5.3);
- Device/emulator: Wear OS (minSdk 26 / targetSdk 37)

```bash
./gradlew :demo:assembleDebug
# -> demo/build/outputs/apk/debug/demo-debug.apk
adb install -r demo/build/outputs/apk/debug/demo-debug.apk
```

Or open the repository root in Android Studio and run the `demo` configuration.

> Note: the Compose dependencies are recent alpha/beta versions (`compose 1.14.0-alpha03`, `wear-compose 1.8.0-beta01`, `material3 1.6.0-alpha03`) and require the matching compileSdk — see `ui/build.gradle.kts`.

### Plug in your own backend

1. Implement `rebuild.shell.ui.backend.WqBackend`:
   - `val main: StateFlow<WqMainData>` — chats, messages, contacts, qzone posts, notifications, profile;
   - actions (no-op defaults): `refreshMain`, `toggleChatPinned`, `toggleChatMuted`, `markChatRead`, `markAllChatsRead`, `sendChatMessage`, `toggleQzoneLike`, `markNoticeRead`, `markAllNoticesRead`, `handleNotice`, `sendFriendRequest`, `classExists`.
2. See `ui/.../main/demo/DemoBackend.kt` for a local `MutableStateFlow` reference implementation and `ui/.../main/model/MainModels.kt` for the models.
3. Call `WearQQApp(backend = YourBackend, startInMain = true)` (or `startInMain = false` to begin with onboarding).

Networking, accounts, recording and Bluetooth are out of scope for this repository.

### Scope & notes

- Demo data is synthetic; the QR code is a placeholder; voice is a synthetic-waveform demo (no recording permission, no real recording); emoji are sent as text; bump / create-group are UI-only demos.
- `demo/src/main/assets/wq/*.txt` are the on-screen texts for the non-commercial statement / disclaimer / CN Wear Overlay license (kept from the upstream app; rights belong to their author); `RobotoFlex.ttf` is from Google Fonts (OFL-1.1, `OFL.txt` included). See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
- A personal, non-commercial UI recreation. Not affiliated with Tencent QQ or the original WearQQ author; no QQ protocol/account capability is provided.
- **Not included**: QQ engine/protocol, original APK, original image assets, real user data.

### License

[MIT](LICENSE). Third-party components/assets: see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
