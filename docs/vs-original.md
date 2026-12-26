# 与原应用 UI 的不同之处与改进 / Differences & Improvements vs. the Original App

> 对照对象：WearQQ Next 1.8.7（Wear OS 第三方 QQ 客户端）的界面。本仓库是其**独立的 UI 部分**的重构（不含内核、协议与账号）。
> 原则：参考原版的能力面、尺寸与动效参数，但**界面布局、组件、视觉与示例数据均为自研原创**，不复制原版代码与资源。
>
> Compared with: the UI of WearQQ Next 1.8.7 (a third-party QQ client for Wear OS). This repository is a reimplementation of its **standalone UI part** (no engine, protocol or account logic).
> Principle: we reference the original's capability surface, dimensions and motion parameters, while all layout, components, visuals and demo data are our own original work — no original code or assets are copied.

---

## 中文

### 一、总体定位

| | 原版 WearQQ Next | 本项目（WearQQ UI） |
|---|---|---|
| 形态 | 完整客户端：72 条路由 + QQ 内核 / 登录 / 收发消息 / 保活 / 通知 | 纯 UI 库（`:ui`）+ 离线演示 App（`:demo`） |
| 数据 | 真实 QQ 账号与业务数据 | `WqBackend` 唯一接口；演示用 `DemoBackend` 合成数据 |
| 工程 | Compose 代码与业务强耦合、随 APK 分发、混淆 | 独立、无混淆的 Kotlin/Compose 源码；MIT 开源 |

### 二、改进与新设计（与原版不同之处）

1. **设计系统迁移到 Wear Material 3 / Material You（Expressive）**
   - 原版：自有颜色常量与字阶/圆角（`li8/j12`、`ntc/ltc/mtc`、`v9b`），大量手写尺寸与颜色。
   - 现在：单一 Wear `MaterialTheme` + 官方 ColorScheme 全套 token；**动态取色**（API 35+ 且表盘动态色开启时走 `dynamicColorScheme()`，否则使用 seed `#4285F4` 的浅/深静态色板）；`MotionScheme.expressive()` 弹簧动效；组件内不写死颜色/字号（全部走 `MaterialTheme.colorScheme.*` 与 typography 槽位）。
   - 结果：浅色/深色/表盘动态色统一，观感更贴近现代 Wear OS 与 Material You（原版使用固定配色）。

2. **图标与字体换成 Google 公开资源**
   - 图标：原版为 Material Icons（Filled 风格，如 `EmojiEmotions` / `Mic` / `KeyboardTab`）；本应用使用 **Material Symbols Outlined**（24px 路径内联为 `ImageVector`，不依赖 material-icons 库或资源 ID），共 30 枚；QQ logo 为自绘近似矢量。
   - 字体：原版自带字阶；本应用 **Roboto Flex**（OFL-1.1）+ Wear typography 字号槽位；中文回退系统 Noto。

3. **聊天空态新增「小奖杯」**（原创，原版没有）
   - 原版空态只有「暂无消息」+「发条消息，和大家打个招呼吧」。
   - 本应用在副标题下增加 Material Symbols `trophy`（28dp，primary 着色）——致敬 Pixel Watch 清空通知 *You're all caught up!* 的小奖杯。

4. **自研的 Material 3 组件与交互**
   - 通用组件全部自研并 token 化：`WqPillButton`、`WqPillTabs`、`WqTopCapsule`、`WqAvatar`、`WqPageHeader`、`WqUnreadBadge`、`WqActionRow`、`WqEmptyState` 等。
   - 主界面四页：Wear `HorizontalPager` + `HorizontalPagerScaffold`（自带页点）；页头与顶部胶囊作为列表首项，随滚动缩放；`autoCentering = null` 顶部锚定 + 圆屏安全区 padding；切页/从详情返回保留当前页与筛选。
   - 会话列表：长按菜单（置顶 / 免打扰 / 标为已读 / 取消）、全部已读、进入会话自动已读、未读角标与静音/置顶标记。
   - 其它页面：通知中心（好友/群通知、已读、全部已读、同意/拒绝）、添加好友（碰一碰演示 / 搜索加好友 / 创建群聊演示）、联系人/群列表与详情、QQ 空间（动态、点赞、详情）、我的（资料、设置、声明与许可、退出登录）、登录前引导流程。以上均为本地状态演示。

5. **聊天页细节：对齐原版参数 + 少量补强**
   - 三胶囊底栏照原版 `pf1.f` 尺寸：键宽 `(W−8)/3`、间距 4dp、水平 36dp、距底 16dp、图标 24dp（实测 456px 屏下键底 416px ≈ 原版 415px）。
   - 按住录音照原版 `pf1.h / pf1.i / pf1.j` 动效：行高 48↔72dp、键高 40↔64dp、麦克风变宽整行、两侧 160ms 淡出并禁用、`spring(0.5, 400)`、26 根 3dp 波形条（高 `6 + level×26`dp、不足前置 0.08f）。
   - 滚动收起照原版 `ka1 / ia1`：向下回看（≥16dp）收起——下移自身高度 + 缩到 0.8 + 淡出到 0；向最新方向滚动（≥16dp）或回到最新可见处恢复；短会话恒展开。
   - 补强：按住不足 **800ms** → Toast「录音时间太短」且不发送（对齐原版 `o8d / c8d` 的时长规则）；4×4 表情面板（点选发送）；输入页（自动聚焦、`ImeAction.Send` + 发送按钮，`doSend` 读取最新文本，避免输入法组合态旧闭包）；发送后自动滚到最后一条。

6. **工程与开源改进**
   - `:ui` 纯 UI 库 + `WqBackend` 单一缝（`StateFlow<WqMainData>` + 动作方法）：零内核依赖，可嵌入任意后端；`NoopBackend` / `DemoBackend` 可切换。
   - `:demo` 独立演示 App（`rebuild.shell.demo`），仅携带字体与声明文本；仓库**不含原版 APK、原版图片/图标/闭源资源**。
   - 干净可读的 Kotlin / Compose 源码（无混淆）；MIT 许可；中英双语 README、截图与第三方声明。
   - 纯 UI 运行开销小：开发包进程 PSS ≈ 34MB（整合内核版 ≈ 483MB，仅作对比参考）。
   - 圆屏回归工具：`round_audit.py`（uiautomator dump 文本四角 vs R=228）+ 真机手势走查（Pixel Watch 3 45mm / Wear OS 7.1 / 456×456）。

### 三、与原版保持一致的部分（有意复刻）

- 登录前流程的结构与文案：欢迎 → 信号灯（选屏/刷新率）→ 隐私声明 / 非商业化声明 / 免责声明 → 二维码（UI 演示）。
- 聊天空态文案「暂无消息」「发条消息，和大家打个招呼吧」。
- 聊天底栏三键的含义与布局（表情 / 按住录音 / 打开输入页）、录音展开与滚动收起动效参数、波形参数。
- 四页信息架构：聊天 / 好友群聊 / QQ空间 / 我的；以及通知、联系人、动态、设置、声明与许可等入口。
- 456px 圆屏的尺寸与安全区体系、底栏 16dp 底距、图标 24dp 等。

### 四、尚未实现 / 演示边界（与原版的差距）

- **无内核**：不登录、不收发真实消息、不接 QQ 协议；全部数据为 `DemoBackend` 合成示例（青柠、林可、陈屿、周小满、苏木……）。
- **语音为演示**：不申请麦克风权限、不真正录音；按住时以合成音量驱动波形，松手发送「[语音消息]（演示）」文本消息。
- **登录为演示**：二维码为占位不可扫码；无 wlogin / 多态登录。
- **页面覆盖**：原版 72 条路由中的大部分子页面尚未实现——收藏表情管理、群设置/群管理、图片/视频消息与播放器、文件/语音收藏、红包、动态发布/评论编辑等。
- **设置**：仅少量占位（原版 18 个设置路由）；原版聊天底栏的可选项（仅用输入 EdgeButton、调换输入/语音、隐藏语音按钮、底栏上移 `chat_bottom_bar_lift`、`back_to_bottom`、禁言时隐藏输入栏等）尚未实现，目前只做默认三键布局。
- **真实体验**：头像/图片为色块/首字占位（原版加载真实图片）；动图与收藏表情、消息撤回/重发/已读回执等未复刻。
- **有意的视觉差异**：图标 Outlined（原版 Filled）、Roboto Flex（原版自带字族）、颜色跟随 Material You 动态色（可能随表盘变化）。
- **素材说明**：声明/许可文本沿用原版界面文案（版权归原作者）；QQ logo 为自绘近似矢量；详见 `THIRD_PARTY_NOTICES.md`。

---

## English

### 1. Scope

| | Original WearQQ Next | This project (WearQQ UI) |
|---|---|---|
| Form | Full client: 72 routes + QQ engine / login / messaging / keep-alive / notifications | Pure UI library (`:ui`) + offline demo app (`:demo`) |
| Data | Real QQ account & service data | Single `WqBackend` interface; `DemoBackend` synthetic data for the demo |
| Code | Compose UI coupled with business logic, shipped inside the APK, obfuscated | Standalone, unobfuscated Kotlin/Compose sources; MIT-licensed |

### 2. Improvements & new design (differences from the original)

1. **Design system migrated to Wear Material 3 / Material You (Expressive)**
   - Original: own colour constants, typography and corner radii (`li8/j12`, `ntc/ltc/mtc`, `v9b`), many hand-written sizes and colours.
   - Now: a single Wear `MaterialTheme` with the official ColorScheme tokens; **dynamic colour** (`dynamicColorScheme()` on API 35+ with watch dynamic colour enabled, otherwise the light/dark static palette seeded from `#4285F4`); `MotionScheme.expressive()` spring motion; no hard-coded colours/font sizes inside components (everything via `MaterialTheme.colorScheme.*` / typography slots).
   - Result: light / dark / watch-dynamic colours unified — a modern Wear OS + Material You look (the original uses a fixed palette).

2. **Icons and font switched to Google's public resources**
   - Icons: original uses Material Icons (Filled style, e.g. `EmojiEmotions`, `Mic`, `KeyboardTab`); this app uses **Material Symbols Outlined** (24px paths inlined as `ImageVector`s — no material-icons library or resource IDs), 30 icons; the QQ logo is a hand-drawn approximation.
   - Font: original brings its own type scale; this app uses **Roboto Flex** (OFL-1.1) + Wear typography slots; Chinese falls back to system Noto.

3. **A little trophy in the empty chat state** (new; not in the original)
   - The original empty state has only 「暂无消息」 + 「发条消息，和大家打个招呼吧」.
   - This app adds Material Symbols `trophy` (28dp, primary) below the subtitle — a nod to Pixel Watch's *You're all caught up!* trophy.

4. **Our own Material 3 components and interactions**
   - All shared components are self-written and token-based: `WqPillButton`, `WqPillTabs`, `WqTopCapsule`, `WqAvatar`, `WqPageHeader`, `WqUnreadBadge`, `WqActionRow`, `WqEmptyState`, …
   - Four main tabs: Wear `HorizontalPager` + `HorizontalPagerScaffold` (page dots); header and top capsule are the first list items and scale as you scroll; `autoCentering = null` top anchor + round-screen safe-area padding; switching tabs / returning from details preserves the current page and filter.
   - Chat list: long-press menu (pin / mute / mark read / cancel), mark-all-read, auto-read on entering a chat, unread badges, pin/mute marks.
   - Other screens: notification centre (friend/group notices, mark read, mark all read, accept/decline), add friend (bump demo / search add / create group demo), contacts & groups (list + detail), Qzone (feed, like, detail), Me (profile, settings, statements & licences, logout), and the pre-login onboarding flow. All of these are local-state demos.

5. **Chat details: matched to original parameters, plus a few extras**
   - Three-pill bottom bar follows the original `pf1.f` dimensions: pill width `(W−8)/3`, 4dp gaps, 36dp horizontal padding, 16dp from the bottom, 24dp icons (measured 456px screen: pill bottom 416px ≈ original 415px).
   - Hold-to-record follows the original `pf1.h / pf1.i / pf1.j` motion: row height 48↔72dp, button height 40↔64dp, mic expands to the whole row, side buttons fade in 160ms and are disabled, `spring(0.5, 400)`, 26 waveform bars 3dp wide (height `6 + level×26`dp, zero-padded with 0.08f).
   - Collapse-on-scroll follows the original `ka1 / ia1`: dragging down into history (≥16dp) collapses the bar — slide down by its own height, scale to 0.8, fade to 0; scrolling toward the newest (≥16dp) or reaching the newest message brings it back; short chats stay expanded.
   - Extras: holding for less than **800ms** shows the Toast 「录音时间太短」 and sends nothing (matching the original `o8d / c8d` duration rule); a 4×4 emoji panel (tap to send); an input page (auto-focus, `ImeAction.Send` + send button, `doSend` reads the latest text so IME composing state cannot send stale text); auto-scroll to the newest message after sending.

6. **Engineering & open-source improvements**
   - `:ui` pure UI library + a single `WqBackend` seam (`StateFlow<WqMainData>` + action methods): zero engine dependency, pluggable into any backend; `NoopBackend` / `DemoBackend` interchangeable.
   - `:demo` standalone demo app (`rebuild.shell.demo`) carrying only fonts and statement texts; the repository contains **no original APK, images, icons or proprietary resources**.
   - Clean, readable Kotlin/Compose sources (unobfuscated); MIT licence; bilingual README, screenshots and third-party notices.
   - Small UI-only footprint: dev build process PSS ≈ 34MB (the engine-integrated build ≈ 483MB, for reference only).
   - Round-screen regression tooling: `round_audit.py` (text-node corners from a uiautomator dump vs R=228) + real-gesture walkthroughs (Pixel Watch 3 45mm / Wear OS 7.1 / 456×456).

### 3. Kept faithful to the original (intentional fidelity)

- Onboarding flow structure and wording: welcome → signal (screen-fit / refresh rate) → privacy / non-commercial statement / disclaimer → QR (UI demo).
- Empty-chat copy 「暂无消息」 and 「发条消息，和大家打个招呼吧」.
- Chat bottom bar key meanings and layout (emoji / hold-to-record / open input), recording expansion and scroll-collapse motion parameters, waveform parameters.
- Four-tab information architecture: Chats / Contacts & Groups / Qzone / Me, plus notifications, contacts, Qzone, settings, statements & licences.
- 456px round-screen dimension and safe-area conventions: 16dp bottom margin, 24dp icons, etc.

### 4. Not yet implemented / demo boundaries (gaps vs. the original)

- **No engine**: no login, no real messaging, no QQ protocol; all data comes from synthetic `DemoBackend` samples (青柠, 林可, 陈屿, 周小满, 苏木, …).
- **Voice is a demo**: no microphone permission and no real recording; synthetic volume drives the waveform, and releasing sends the text message 「[语音消息]（演示）」.
- **Login is a demo**: the QR code is a placeholder; no wlogin / multi-mode login.
- **Screen coverage**: most of the original's 72 routes are not implemented yet — favourite-emoji management, group settings/management, image/video messages and player, file/voice favourites, red packets, post publishing/comment editing, etc.
- **Settings**: only a few placeholders (the original has 18 settings routes); the original's chat-bar options (EdgeButton-only send, swap input/voice, hide voice button, `chat_bottom_bar_lift`, `back_to_bottom`, hide input bar when muted, …) are not implemented — only the default three-key layout exists.
- **Real-world experience**: avatars/images are colour blocks / initials (the original loads real images); animated images & favourite emoji, message recall/resend/read receipts, etc. are not reproduced.
- **Deliberate visual differences**: Outlined icons (original: Filled), Roboto Flex (original: own typeface), colours follow Material You dynamic colour (may vary with the watch face).
- **Assets**: statement/licence texts follow the original's on-screen copy (rights belong to the original author); the QQ logo is a hand-drawn approximation — see `THIRD_PARTY_NOTICES.md`.
