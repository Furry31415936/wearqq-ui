**简体中文** | [English](README.en.md)

# WearQQ Nova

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
  <img src="docs/screenshots/chat-info.png" width="150" alt="chat info page (swipe left from chat)" />
  <img src="docs/screenshots/compose-message.png" width="150" alt="compose message" />
  <img src="docs/screenshots/compose-message-bottom.png" width="150" alt="compose message with the official EdgeButton" />
  <img src="docs/screenshots/compose-reply.png" width="150" alt="reply card in the compose page" />
  <img src="docs/screenshots/contacts-select.png" width="150" alt="multi-select on the contacts page" />
  <img src="docs/screenshots/about.png" width="150" alt="about page (WearQQ Nova)" />
  <img src="docs/screenshots/about-licenses.png" width="150" alt="open-source components and libraries" />
  <img src="docs/screenshots/accounts.png" width="150" alt="account management" />
  <img src="docs/screenshots/favorites.png" width="150" alt="my favorites" />
  <img src="docs/screenshots/voice-input.png" width="150" alt="voice input with the official EdgeButton" />
  <img src="docs/screenshots/voice-ready.png" width="150" alt="voice recording ready with the official EdgeButton" />
  <img src="docs/screenshots/voice-playing.png" width="150" alt="voice recording playing" />
  <img src="docs/screenshots/media-picker.png" width="150" alt="image picker with the official EdgeButton" />
  <img src="docs/screenshots/audio-picker.png" width="150" alt="audio picker" />
  <img src="docs/screenshots/chat-voice.png" width="150" alt="voice message in chat" />
  <img src="docs/screenshots/chat-reply.png" width="150" alt="reply message in chat" />
  <img src="docs/screenshots/chat-empty.png" width="150" alt="empty chat" />
  <img src="docs/screenshots/emoji.png" width="150" alt="emoji panel" />
  <img src="docs/screenshots/sticker-chat.png" width="150" alt="animated sticker in chat" />
  <img src="docs/screenshots/sticker-emoji.png" width="150" alt="animated sticker panel" />
  <img src="docs/screenshots/appearance.png" width="150" alt="appearance" />
  <img src="docs/screenshots/appearance-dark.png" width="150" alt="appearance dark" />
  <br/>
  <img src="docs/screenshots/login-welcome.png" width="150" alt="welcome (WearQQ Nova)" />
  <img src="docs/screenshots/login-statement.png" width="150" alt="statement page with the official EdgeButton" />
  <img src="docs/screenshots/login-privacy.png" width="150" alt="privacy statement with the official EdgeButton" />
  <img src="docs/screenshots/login-qr.png" width="150" alt="local demo QR code" />
</p>

## 这是什么

这是仿照 WearQQ Next（一个 Wear OS 手表端第三方 QQ 客户端）进行重构的**独立的 UI 部分**，在复刻 UI 的同时进行一些改动；一套可直接运行、可复用的圆形表盘聊天/社交界面套件。（软件自本次更新起更名为 **WearQQ Nova**；GitHub 仓库名仍为 `wearqq-ui`。）

演示包按真实使用场景呈现界面，包括存储占用、功能支持和操作体验。演示包只提供界面演示，联网功能保持停用，不发起网络请求。

- **纯 UI 演示**：不含任何 QQ 内核、协议或账号能力；不包含原版 APK 的代码/内核；界面所需的少量原版视觉资源（与原版一致的 Launcher 图标、关于页原开发者头像、上游声明文本）按署名使用。关于页原开发者头像（`avatars/original/moye.jpg` / `qinxian.webp`）已随公开 demo 提供，宿主未提供时回退文字头像。仓库内所有界面代码均为自研 Compose 代码。演示数据为合成示例数据（`DemoBackend`）。界面按真实使用场景呈现。联网功能保持停用。
- **一个接口接世界**：UI 只依赖 `WqBackend`（`StateFlow<WqMainData>` + 动作方法）。本仓库自带 `demo` 模块，用 `DemoBackend` 即可离线跑起来；换成自己的实现即可接任意数据源。
- **为小圆屏而作**：Wear OS 手表（456×456 圆屏、Material You 动态取色、Wear M3 Expressive 动效）。
- **与原版 UI 的不同与改进**：详见 [docs/vs-original.md](docs/vs-original.md)（Material You 动态色（登录前欢迎/引导页同步）、Roboto Flex、官方 Material Icons、空态小奖杯、**新增的「深色模式」三态选择**、原版同款 Launcher 图标、官方 Wear M3 组件、列表回顶 EdgeButton、Wear OS 7 单手手势，以及尚未实现/演示边界等）。

## 下载

已签名的演示 APK（包名 `rebuild.shell.demo`）发布在 GitHub Releases：<https://github.com/Furry31415936/wearqq-ui/releases>（最新版 **v0.3.0**）。同一套 UI 的发布说明同时给出包名、版本、ABI、签名证书与 SHA-256。

## 功能一览

- **主界面四页**：聊天 / 好友群聊 / QQ 空间 / 我的（`HorizontalPager` + 顶部页头随列表滚动缩放；按钮胶囊/未读角标/分页圆点——页点按原版由官方 `AnimatedIndicator` 在空闲约 2 秒后自动淡出、翻页时淡入，`pageIndicatorAnimationSpec = spring(1f, 400f)`）。
- **导航**：系统返回逐级回退（设置子页页栈、详情路由与嵌套返回链、好友筛选、草稿均可保存，界面重建后保持）；默认不显示左上返回按钮，仅当设置打开「屏蔽返回键」时出现小胶囊「返回」作为退路。
- **列表滚动指示**：所有列表页统一使用官方 Wear M3 `ScreenScaffold` 默认的 `ScrollIndicator`（右侧贴合圆边的弧形轨道 + 滑块；滚动时显示当前列表位置与可见比例，停止滚动后由官方 `AnimatedIndicator` 自动淡出；颜色随浅色 / 深色 / 动态色主题；不可触摸）。覆盖登录前 7 页、发消息 / 语音输入 / 图片选择页（带底部 `EdgeButton`）与插入语音文件页，以及主界面四页、聊天详情、会话长按动作页、通知中心、动态消息、用户空间、添加好友子页、设置各页与选项页、表情页；动态详情、发动态、声明正文等 `verticalScroll` 页面使用官方 `ScrollIndicator(ScrollState)`。自绘 `WqScrollThumb` 已移除。
- **列表边缘按钮**：按原版页面策略——聊天与好友群聊滚到末尾显示回顶 `EdgeButton`（向上箭头，`回到顶部`，点击 `scrollToItem(0, 0)`）；空间动态、聊天信息页按原版 `r7a.b` 不显示 EdgeButton，我的页保留回顶 EdgeButton；设置页各子页按原版 `s5b.s` 使用「返回」EdgeButton，存储空间保留回顶，设置选项弹层按原版 `tpa.a` 无 EdgeButton；登录前 7 页、账号管理、联系人多选、发消息/语音/选图发送保留主操作。所有点击型 EdgeButton 默认注册 Wear OS 7 单手点击手势并显示官方捏合提示（`holdGesture` 与禁用态除外）。主界面页点按原版由官方 `AnimatedIndicator` 在空闲约 2 秒后自动淡出、翻页时淡入；展开的 EdgeButton 可能遮住底部页点，与原版一致不做隐藏。
- **Wear OS 7 单手手势**：`WqEdgeScaffold` 与 `WqListScaffold` 的 `ScalingLazyColumn` 列表都接入官方 `onehandedgesture`（Primary + Scrollable，`OneHandedGestureDefaults.scrollDown`，50% 视口/到头回卷；无 EdgeButton 的聊天页也支持）；列表滚动指示器换成官方 `OneHandedGestureScrollIndicator`。所有点击型 `EdgeButton`（欢迎/长文/二维码、会话与好友群聊回顶、设置返回、账号添加、联系人多选、发消息/语音/选图发送、存储空间回顶）默认注册 Primary + Clickable 与官方 `OneHandedGestureClickIndicator` 捏合提示；外层列表 Scrollable 与按钮 Clickable 按官方优先级先滚动到按钮可见再点击。Dismiss（WristTurn）不接管，沿用系统返回/现有 BackHandler。不支持时官方库自动 no-op。Pager 邻页、AnimatedContent 退出页、全屏 overlay 背景页与聊天录音中通过 `LocalOneHandedGestureEnabled` 禁用。
- **会话列表**：置顶、免打扰、全部已读、长按全屏动作页（置顶 / 免打扰 / 标为已读 / 取消）；通知胶囊入口；未读角标与「全部已读」。
- **聊天页**：
  - **聊天信息页（左滑）**：复刻原版 `chat/{chatId}` 的两页水平 Pager——聊天页第 0 页，手指向左滑进入聊天信息页（第 1 页），向右滑回聊天页；表情/输入/语音/媒体/音频/插入表情仍为整屏二级页。聊天页去掉顶部标题栏，左右 5.2% 屏宽；顶部将圆屏安全内边距（按圆弧与消息起始 x 计算，228dp 圆屏约 56dp；方屏回退 10% 屏高）作为列表的初始顶部留白，回看历史时消息可滚动到屏幕上缘并按原版自然渐隐，底部保留固定底栏避让；初始仅在最新消息不在视口内时滚到末尾，短会话保持顶部完整显示；仅「屏蔽返回键」开启时保留顶部小胶囊「返回」。信息页无标题栏、无底部 EdgeButton（原版 `r7a.b`）：60dp 头像 + 名称（`TitleMedium`、居中、最多 2 行）+ 号码（`LabelSmall`、单行；空值显示「暂未获取」），下方为圆角卡片行（36dp 圆形图标底 + 24dp 图标 + 16dp 间距 + 标题 `LabelSmall` + 副标题 `BodySmall` + chevron；跑马灯单行最小行高 52dp，换行模式（副标题最多 2 行）最小行高 64dp）；副标题默认单行横向滚动显示（全应用所有行副标题共用「设置 → 显示与缩放 → 副标题滚动」全局开关，默认开启；滚动参数对齐原版信息页副标题：Compose `basicMarquee`，`iterations = 3`、`animationMode = Immediately`、初始/重复延时 1200ms、间距 = 内容宽度 1/3、速度 30dp；标题不滚动）；好友 8 行：查找聊天记录 / 总结历史 / 个人资料 / TA 的空间 / 语音通话 / 视频通话 / 删除好友 / 清空聊天记录；群聊 7 行：查找聊天记录 / AI总结 / 群成员列表 / 群公告 / 精华消息 / 群设置 / 清空聊天记录（顺序、文案与图标对齐原版 `us1.d`）。信息页列表按原版 `r7a.b` 无底部回顶 EdgeButton，保留 Wear OS 7 单手滚动手势（Pager 当前页门控）。个人资料打开联系人详情、TA 的空间打开对方 QQ 空间，返回后仍回到信息页；语音/视频通话、删除好友、清空聊天记录弹确认框（文案对齐原版），确认后吐司/删除/清空（清空后聊天页显示空态）；查找聊天记录、AI总结/总结历史、群成员列表、群公告、精华消息、群设置以吐司占位（演示边界）。
  - 左右消息气泡（自己 / 对方）与长列表滚动；新消息到达时，自己发送或当前停在最新消息处才自动滚到底部，回看历史时不强制跳转。
  - 空态：`暂无消息` + `发条消息，和大家打个招呼吧` + 小奖杯（Pixel Watch 通知栏「You're all caught up」的奖杯梗，官方 Material Icons `EmojiEvents`）。
  - **底栏**：表情 / 按住录音 / 打开输入页 三枚胶囊（49.3×40dp、24dp 图标、间距 4dp、水平 36dp、距底 16dp）。配色对齐原版：表情 `secondaryContainer` / `onSecondaryContainer`、打开输入页 `primaryContainer` / `onPrimaryContainer`、按住录音 `primary` / `onPrimary`；录音中变 `errorContainer` / `onErrorContainer` 并展开成整行波形胶囊。
  - **按住录音**：按压展开整行胶囊 + 26 根实时音量波形（`spring(0.5, 400)`、两侧淡出 160ms；来自 `MediaRecorder` 的真实振幅）；按住不足 **800ms** 吐司「录音时间太短」且不发送；≥800ms 松手进入「语音输入」页并展示这次真实录音；把手指移出按钮再松开为取消（吐司「已取消发送」，不发送）；读屏用户可用语义点击切换开始/结束。首次录音时请求 `RECORD_AUDIO` 运行时权限。
  - **滚动收起**：向下拖（回看历史）超过 16dp 底栏下滑自身高度 + 缩到 0.8 + 淡出；向最新方向滚动超过 16dp 或回到最新消息处恢复；始终停留在最新可见时保持展开。
  - 表情面板（4×4，点选直接发送）；**发消息页**（原版 `chatActions` 复刻）：居中标题「发消息」、输入卡（标签「消息」+「N 字」计数 + 多行输入 / 占位「输入消息」）、回复卡（长按聊天消息 →「回复消息」→ 输入页显示「回复 名字」与摘要，可关闭）、表情 / 按住录音 / 图片三键（图标 + 文案）、「插入语音文件」「粘贴」（读系统剪贴板，空则吐司「剪贴板为空」）与「换行」（在光标处插入换行）、群聊且未 @ 时显示「@全体成员」；输入内容由文本、图片、动态表情、@ 成员 token 组成（显示为 `[图片]` / `[动态表情]` / `@全体成员 `，不参与「N 字」计数）；底部**官方 Wear M3 `EdgeButton`** 发送键（空内容禁用，有内容启用），仅当滚到列表末尾时随弧形边缘展开；设置开启「快速发送按钮」时输入卡右下另有小发送键，开启「隐藏输入工具语音入口」时隐藏「按住录音」；按住录音 ≥800ms 松手进入语音输入页；输入页与发动态支持草稿：返回/重进仍在（按会话保存，含 token 与回复），发送或发表成功后清空。发消息页布局与配色已按原版 `ky1` 对齐：标题 `primary`、列表项间距 4dp、输入卡 20dp 圆角 + 快速发送 28dp 圆钮（文本尾部 30dp 让位）、三键图标在上文案在下（两侧键 `surfaceContainer` / 录音键 `primaryContainer`，录音中 58↔84dp 整行 `errorContainer` 波形）、回复卡 18dp 圆角 `secondaryContainer`、粘贴/换行半宽 6dp 间距、发送 EdgeButton 禁用态 `surfaceContainerHigh` + `onSurfaceVariant`。
  - **语音输入页**（原版 `voiceInput` 复刻）：七态（空闲 / 录音中 / 停止中 / 录音完成 / 正在转写 / 识别结果 / 出错），底部统一使用官方 `EdgeButton`：空闲「按住录音」、录音中（真实录音，最长 2 分钟自动停止）显示实时波形与 `m:ss`、「松开完成」为错误色、停止中「处理中」禁用、录音完成「发送语音」、转写中「取消转换」、识别结果「发送文字」、出错「按住重录」；录音完成卡可点击真实播放 / 暂停（`MediaPlayer`），下方「转文字 / 重录」等宽胶囊；「转文字」1.6s 后完成（示例识别文本），聊天入口按原版默认 `autoInsert=true` 自动回填输入页并返回，`autoInsert=false` 时显示可编辑的「识别结果」；发送语音后回聊天页并把真实录音（时长 + 波形）作为语音消息发送；转写为演示文本，不联网 ASR；聊天内语音气泡不内嵌播放。页面滚动指示使用官方 `ScreenScaffold` 默认的 `ScrollIndicator`（滚动时显示列表位置，停滚淡出）。
  - **动态表情**（新增）：表情面板在 4×4 表情下方新增「动态表情」分区，3 个原创循环 GIF 贴纸（心跳 / 弹跳球 / 旋转星，`assets/stickers/`）；点选发送后聊天消息（96dp，直接显示在聊天页背景上、无气泡，透明区域透出页面背景）与面板缩略图（46dp）均由 Coil 3（`coil-compose` + `coil-gif` 3.7.0）的 `AsyncImage` / `AnimatedImageDecoder` 渲染并循环播放；会话列表预览显示「[动态表情]」。
  - **本地图片**（新增）：聊天静态图片消息（示例会话「陈屿」的封面图）、QQ空间动态图片缩略图与头像均由 Coil 3 的 `AsyncImage` 从 APK assets 加载本地原创图片（`assets/avatars/`、`assets/photos/`）；没有图片的头像回退文字占位（与原版一致取前 2 字符，空白为 `Q`）。
- **通知中心 / 添加好友**：好友通知、群通知、已读、全部已读、同意/拒绝；碰一碰演示、搜索加好友、创建群聊演示（均为 UI 演示）。
- **好友群聊多选**（新增，原版联系页无此功能）：页头右侧「多选」进入选择模式（页头换成「全选 / 取消全选」胶囊 + 圆形「退出多选」键；行内显示 22dp 选择圆，选中行 `primaryContainer` 高亮）；底部 `EdgeButton`「操作 (N)」打开全屏动作页：静音 / 取消静音（按所选状态出现）、退出群聊 (N)、删除好友 (N)；退出群聊 / 删除好友二次确认后出 RoundToast 并退出选择模式。静音与关联会话免打扰双向同步；退出群聊 / 删除好友同时移除关联会话与本地消息。
- **我的页底部**：按原版复刻为 5 行纯图标胶囊行 —— 我的收藏 / 账号管理 / 设置 / 关于 / 退出登录（`errorContainer` 红色）；移除旧版底部「WearQQ Next · UI 预览版」页脚。
- **关于**（原「声明与许可」升级，原版 `j1` 结构）：关于软件（QQ 图标、WearQQ Nova、versionName.versionCode、设备型号）→ 软件简介 → 「WearQQ Next 停更说明」（改写标题/正文并在末尾换行追加「但这里是 WearQQ Nova，Nova 项目没有停更哦~ 您可以自行获取、修改或以其他方式改动 Nova 项目。」）→ 本项目仓库行（GitHub 图标、primary 取色标题 + `Furry31415936/wearqq-ui`；点击经官方 `RemoteActivityHelper` 把链接发到已配对手机，完成后显示官方 Wear M3 全屏 `SuccessConfirmationDialog`「已发送到手机」/ `FailureConfirmationDialog`「发送失败」）→ 非商业化声明 / 免责声明 / CN Wear Overlay 1.3.0 · Star_ZER0 三条声明行（点开正文阅读页；原版 `zu7` 样式：标题 + 逐行正文 + 中文序号小标题 + `•` 列表，无底部按钮）→ 开发者（Furry31415936，文字头像）/ 原开发者（爅峫、琴弦上的小医生；默认使用原版头像 `avatars/original/moye.jpg` / `qinxian.webp`，缺省时回退文字）/ 特别鸣谢（Ryokuryuneko，QQ 2411273874；按原版 `jp0.a` 为文字头像「Ry」、primaryContainer 底）→ 版本记录「更新内容」卡 + 查看历史更新 / 收起历史版本 → 开源许可（MIT 全文卡）+ 开源组件与开发库清单（含版本 / 许可 / 说明；单测校验 `:ui` / `:demo` 全部直接依赖坐标）。
- **账号管理**（原版 `o6`）：当前账号行 `primaryContainer` 高亮且不可点，其余账号 `surfaceContainer` 点击切换（我的页资料同步变化）；行向右滑显示 `errorContainer`「删除」背景 → 确认弹窗（当前账号文案说明会自动切换）→ 删除并吐司；仅剩 1 个账号时禁止滑动删除；底部 `EdgeButton`「添加账号」（演示版点击吐司「演示版本不支持添加账号」）。
- **我的收藏**（原版 `fm7`）：本地示例数据 5 条（文字 / 链接 / 图片等类型），卡片显示类型 · 星标 / 时间 / 标题 / 摘要 / 首图 + 「+N」角标 / 来源；点卡片进详情（类型标签、标题、摘要、来自 · 收藏于 · 星标收藏、1:1 图片、原始链接卡），点图进全屏查看器（Fit + 标题 + i/N）；空列表显示「暂无收藏」。列表与详情；**空间**：页头三选项「发布动态 / 我的动态 / 动态消息」、动态列表、发布（纯文本演示）、点赞、详情、用户空间、动态消息（回复为外壳）；**我的**：资料卡、我的收藏、账号管理、设置、关于、退出登录（`errorContainer` 红色）二次确认；**登录前引导**（7 页，列表 + 官方 `ScreenScaffold` / `EdgeButton` 重建，表冠或滚轮可滚动列表）：欢迎 → 卡顿声明（5 秒后可继续）→ 选屏（自动检测 / 圆形 / 方形）→ 隐私声明 → 非商业化声明 → 免责声明（10 秒后可继续）→ 二维码。欢迎 / 选屏 / 二维码页底部为图标键 `EdgeButton`（下一步 / 刷新二维码）；三份长篇声明页底部为带文案 `EdgeButton`（「下一步」/「已了解」；倒计时中显示「等待 N 秒」、语义「请等待 N 秒」并禁用）；二维码页另有紧凑「进入主界面（演示）」胶囊（离线演示入口）。二维码由 ZXing 在本地生成演示码（载荷 `WearQQ-UI-DEMO-QR`，不可用于真实登录）；隐私声明已按本项目实际改写：不读取 ANDROID_ID、不发起网络请求。登录界面按真实使用场景呈现，联网登录保持停用。
- **设置**：按原版 1.8.7 的 18 条设置路由重建 17 页（首页 10 行 + 通用 / 外观主题 / 保活 / 通知 / 聊天 / 显示与缩放 / AI 功能设置 / 群聊 / 存储空间 / 开发者 / 猫娘助手及生效范围）；`wq_ui_settings` 持久化（写盘 300ms 节流）；已真实生效：长按触感反馈、保持屏幕常亮、屏蔽返回键（含确认框）、返回时先回消息、自定义主题色、调换输入和语音按钮、隐藏聊天页语音按钮、隐藏输入工具语音入口、启用快速发送按钮、UI 大小缩放、聊天底栏上移、聊天文字大小、副标题滚动（全局，默认开启：信息页 `WqActionRow`、设置/关于/存储等 `WqOptionRow`、开关行 `SettingSwitchRow` 的行副标题统一单行横向滚动，参数对齐原版信息页副标题；关闭后全部换行显示：设置/开关行最多 3 行、信息页最多 2 行，超出省略号；持久化键 `wq_subtitle_scroll`，兼容旧 `wq_info_subtitle_wrap`）、群聊显示头像、合并连续消息头等；其余为可操作并持久化的外壳。设置页顶部标注了本页哪些设置真实生效、哪些仅为演示（仅保存设置值）；**存储空间真实统计应用 cacheDir / filesDir**（顶部「WearQQ Nova 当前占用」+ 缓存/本地文件拆分），四个分类行（图片 / 视频 / 语音 / 文件及其他，行尾为标准 Material 3 系统勾选框）默认全选；下方两行动作对齐原版 1.8.7 `enb.c`：四类全选时「清理所选内容」副标题为「全部清除，包含聊天文字」，需先选会话，确认后经 `WqBackend.clearChatLocalData` 清空所选会话的聊天记录并删除该会话的 `cacheDir/chat_media/<chatId>/` 媒体缓存（不影响其他会话）；未全选类型时同一行显示「仅清理全部会话中所选类型的缓存，保留聊天文字」，只删所选类型缓存文件，会话行与「选择全部会话 / N/M 个会话」行禁用；设置页各子页按原版 `s5b.s` 底部为「返回」EdgeButton（存储空间保留回顶）；设置选项弹层按原版 `tpa.a` 无 EdgeButton。分类行不再显示每类大小。AI 服务配置里 API Key 以「•」遮罩显示、留空不覆盖已保存的 Key；保存过的自定义服务可在「服务商与模型」里设为当前服务。联网功能保持停用。
- **外观主题**：按原版 `o50.a` 复刻强调色分组（「跟随系统强调色」单选行、12 色 3 列胶囊色块 + 选中态 18dp 圆角/2dp 描边/对勾、常显自定义颜色输入与「应用自定义颜色」行）与聊天背景区（选择/清除背景、变暗滑块）；另新增原版没有的**深色模式**三项（跟随系统 M3 开关 + 深色模式 / 浅色模式圆圈单选；跟随系统开启时两行灰显不可点，关闭后恢复；持久化）。聊天页在开启「合并连续消息头」时连续消息气泡按原版 18/6dp 圆角衔接（单条消息保持现有样式）；进入/退出二级页采用 Wear OS 导航的滑动 + 缩放 + 淡入淡出过渡。
- **主题**：`Wear MaterialTheme` 单一体系。优先 Wear 官方 `dynamicColorScheme()`（API 35+ 且开启表盘动态色；登录前欢迎/引导页同样生效并叠加自定义强调色），回退到内置浅/深色板（MCU seed `#4285F4`；登录页回退原版深色板）；外观「深色模式」三态可显式强制深/浅（动态方案明暗不匹配时退回内置色板，自定义强调色仍生效）；**浅色模式下自定义/预设强调色会自动压暗到对浅色表面 ≥4.5:1（WCAG AA 对比度）**；Roboto Flex（`assets/fonts`）；`MotionScheme.expressive()`。
- **图标与 Launcher 图标**：全部改用官方 Compose Material Icons（`androidx.compose.material:material-icons-core` + `material-icons-extended` 1.7.8，Apache-2.0）：`WqIcons.X` 保留原名称，内部指向官方 `Icons.Outlined` / `Icons.AutoMirrored.Outlined`；外观主题页按原版使用 `Icons.Filled`（Palette / Image / Delete）；奖杯为 `Icons.Outlined.EmojiEvents`。仅品牌图标例外：QQ logo 为自绘近似矢量（`WqIcons.QqLogo`），GitHub 为 Simple Icons（CC0）。**应用 Launcher 图标使用原版同款 QQ 企鹅自适应图标**（`ui/src/main/res/mipmap-*`，取自原版 APK，详见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)）。
- **圆屏适配经验**：`ScalingLazyColumn` 用 `autoCentering = null` 顶部对齐 + `initialCenterItemIndex = 0`；底部固定底栏 + 顶部胶囊滚动收放；所有列表 / 可滚动页用官方 `ScreenScaffold` 托管官方滚动指示器（`WqEdgeScaffold` 默认 edge = 回顶 `EdgeButton`，页面可传 `edge=null` 或自定义返回/主操作；`WqListScaffold` 与 `WqEdgeScaffold` 都托管单手滚动与指示器，聊天页用 `WqListScaffold`；文本/表单页用 `WqScrollScaffold`）；布局尺寸全部按 456px 圆屏验证。

### Wear OS 7 单手手势（模拟器/ADB 测试）

需要 Wear OS 7（API 37）及支持该框架的设备/镜像（模拟器通常映射 `PrimaryAction=DoublePinch`、`DismissAction=WristTurn`；不支持时库自动 no-op）。用 `adb` 的 `IWearGestureService` 模拟手势，不必真的转动手腕：

```bash
adb shell getprop ro.build.version.sdk           # 应为 37+
adb shell cmd IWearGestureService get-supported-actions -readable
adb shell cmd IWearGestureService override-constraints offbody-state  # 离体/充电约束覆盖
adb shell input keyevent KEYCODE_WAKEUP          # 必须亮屏且应用在前台，ambient 不派发
adb shell cmd IWearGestureService get-active-gestures -readable       # 应含 DoublePinch
adb shell cmd IWearGestureService gesture DoublePinch                 # 列表滚动 / 主按钮点击
adb shell cmd IWearGestureService gesture WristTurn                   # 系统返回
adb shell cmd IWearGestureService hint clear <applicationId>          # userdebug/emulator 清除提示节奏
adb shell cmd IWearGestureService override-constraints reset          # 测试后恢复
```

零售设备的 `hint clear` 受系统权限限制，可改用 `adb shell pm clear <applicationId>` 重置提示历史。应用侧：列表注册 `Primary+Scrollable`；主操作按钮注册 `Primary+Clickable`；不注册 `Dismiss`（交给系统返回/现有 `BackHandler`）。同一屏幕只允许一个 `Primary` 注册，Pager 邻页/AnimatedContent 退出页/overlay 背景页通过 `LocalOneHandedGestureEnabled` 关闭。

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
│     ├─ icons/WqIcons.kt    官方 Material Icons 别名（Outlined / AutoMirrored / Filled）+ QQ / GitHub 品牌矢量
│     ├─ login/              登录前引导流程（欢迎/卡顿声明/选屏/隐私/非商业化/免责/二维码）
│     ├─ main/               四页主界面 + 聊天页 + 详情页
│     │  ├─ MainScreen / ChatsPage / ContactsPage / QzonePage / MePage
│     │  ├─ ChatDetailScreen / ChatComposer（底栏+表情面板+发消息页+实时波形）
│     │  ├─ VoiceInputPane / MediaPickerPane / AudioPickerPane
│     │  ├─ AboutScreen / AccountManagementScreen / FavoritesScreen / ContactsSelection
│     │  ├─ about/AboutData.kt   关于页数据（开源组件清单 / 更新历史）
│     │  ├─ composer/        输入稿与 token（WqComposerDraft / WqComposerTokens）
│     │  ├─ voice/           录音控制器（MediaRecorder / MediaPlayer）与语音状态
│     │  ├─ settings/        设置各页与持久化（WqSettings）
│     │  ├─ storage/         WqStorage（真实缓存 / 文件统计与清理）
│     │  ├─ AddFriendScreen / NotificationsScreen / SettingsScreen / …
│     │  ├─ components/      WqUi 通用组件（内部改用官方 Wear M3 Button / CompactButton / TextToggleButton / Card / RadioButton / Surface；官方 ScreenScaffold 脚手架 WqEdgeScaffold / WqListScaffold / WqScrollScaffold；原版 RoundToast 保留）
│     │  ├─ demo/DemoBackend.kt   合成示例数据（离线演示）
│     │  └─ model/MainModels.kt   数据模型
│     └─ screens/            StatementScreen（声明正文阅读页）
├─ demo/                   :demo —— 演示 App（仅依赖 :ui）
│  └─ src/main/assets/       fonts/RobotoFlex.ttf、wq/*.txt（声明/许可文本）、stickers/*.gif、avatars/*.png、photos/*.jpg、audio/*.wav（语音演示素材；含关于页原版开发者头像 avatars/original/）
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

> 说明：Compose 依赖使用了较新的 alpha/beta 版本（`compose 1.14.0-alpha03`、`wear-compose 1.8.0-beta01`、`material3 1.6.0-alpha03`），因此需要对应的新 compileSdk。见 `ui/build.gradle.kts`。图标使用官方 `androidx.compose.material:material-icons-core` 与 `material-icons-extended` 1.7.8（Apache-2.0；extended 已被 Google 标记 deprecated，但仍是官方完整图标集）；`:demo` 的 debug 包未做 R8 裁剪，体积会因此增大，发布包可按需启用 minify。动态表情使用 Coil 3（`io.coil-kt.coil3:coil-compose` + `coil-gif` 3.7.0，Apache-2.0）；只引入 GIF 解码与 Compose 渲染组件，不含 Coil 的网络组件，演示包不申请 `INTERNET` 权限。登录前二维码页用 ZXing core（`com.google.zxing:core` 3.6.0，Apache-2.0）在本地生成演示二维码；另预拉取了 `androidx.wear.compose:compose-navigation` 1.8.0-beta01、`com.google.android.horologist:horologist-compose-layout` 0.7.15、`androidx.media3:media3-exoplayer` 1.11.2 供后续功能使用（当前代码未引用）。

> Windows 下把命令中的 `./gradlew` 换成 `.\gradlew.bat`。

**构建检查（本地）**

```bash
./scripts/build-check.sh          # macOS / Linux
```

```powershell
pwsh -File scripts/build-check.ps1   # Windows PowerShell
```

脚本依次执行：`:ui:testDebugUnitTest`（`:ui` 单元测试，当前 71 条）→ `:demo:assembleDebug` → `:demo:assembleRelease`。CI 配置在 `.github/workflows/build.yml`（同样的 Gradle 任务；由 GitHub 托管 runner 执行，若其 SDK 源尚未提供 API 37.2，则以本地脚本的结果为准）。

## 接入自己的后端

1. 实现 `rebuild.shell.ui.backend.WqBackend`：
   - `val main: StateFlow<WqMainData>`：会话、消息、联系人、空间动态、通知、我的资料、动态表情（`stickers`）；
- 动作方法（默认空实现）：`refreshMain` / `toggleChatPinned` / `toggleChatMuted` / `markChatRead` / `markAllChatsRead` / `setContactsMuted` / `removeContacts` / `switchAccount` / `deleteAccount` / `sendChatMessage` / `sendChatSticker` / `sendChatContent` / `sendChatVoice` / `toggleQzoneLike` / `publishQzonePost` / `markQzoneNoticesRead` / `markNoticeRead` / `markAllNoticesRead` / `handleNotice` / `sendFriendRequest` / `clearChatLocalData` / `classExists`。
2. 参考 `ui/.../main/demo/DemoBackend.kt`（本地 `MutableStateFlow.update` 示例）与 `ui/.../main/model/MainModels.kt`（数据结构）。
3. 在入口调用 `WearQQApp(backend = YourBackend, startInMain = true)`（或从登录前流程开始 `startInMain = false`）。

录音使用 `MediaRecorder`（`RECORD_AUDIO`），宿主 App 需在自己的 `AndroidManifest.xml` 声明该权限（`demo` 模块已声明），运行时由 UI 请求。语音转写为演示文本，不接真实 ASR；服务端/协议/登录/蓝牙不在本仓库范围内。

> 资源由宿主提供：字体 `assets/fonts/RobotoFlex.ttf`（Google Fonts，OFL-1.1，随附 `OFL.txt`）、声明/许可文本 `assets/wq/*.txt`（沿用上游界面文案）、自绘素材 `assets/{stickers,avatars,photos}/` 与演示语音 `assets/audio/*.wav`（本项目原创，`scripts/gen-demo-assets.py` / `scripts/gen-voice-assets.py` 可重新生成）。`:ui` 库不内置这些文件，宿主 App 需把它们打包进自己的 assets（示例见 `demo/src/main/assets/`）。关于页原开发者头像来自上游 1.8.7 的 `moye.jpg` / `qinxian.webp`，已放入公开 demo 的 `assets/avatars/original/`；宿主未提供时自动回退文字头像。

## 已知边界与说明

- 演示包按真实使用场景呈现界面，包括存储占用、功能支持和操作体验。演示包只提供界面演示，联网功能保持停用，不发起网络请求。
- 演示数据为合成数据，不代表任何真实账号。登录、表情、碰一碰和创建群聊按真实使用场景呈现界面和操作体验。依赖联网的功能保持停用。
- **多选 / 账号 / 收藏**（本次新增）：「多选」与批量动作只作用于演示数据；「账号管理」只有 3 个示例账号，切换 / 删除只更新 `me`（共用同一示例会话数据），添加账号仅吐司；「我的收藏」为本地示例数据（图片来自 `assets/photos/`），无网络加载 / 分页 / 失败重试。
- **语音 / 发消息页**：录音与播放是真实的（`MediaRecorder` / `MediaPlayer`，AAC 16 kHz 单声道），**转文字是演示文本**（1.6s 后返回固定示例「明天上午十点开会，记得带上项目资料。」，不联网、不接 ASR）；聊天内语音消息气泡只显示波形与时长，点击不播放；「插入语音文件」和「图片」选择器使用内置的 3 段示例音频（`assets/audio/`）与 4 张示例图片（`assets/photos/`），不读取系统相册 / 音频库、不申请存储权限（原版有相册权限授权流程）；「@全体成员」在群聊且输入未含该 token 时即可用（原版限群主 / 管理员）。
- **发消息与语音输入页的简化**：未接入原版 `useSingleSendButton`（聊天底栏单发送键变体）；发送语音 / 发送文字时回复引用不随语音消息携带（原版两页的发送回调也不带 reply）；后端实现（`WqBackend`）的 `sendChatContent` / `sendChatVoice` 默认空实现，接入真实数据源时需实现。
- **登录前流程**：二维码是 ZXing 本地生成的演示码（固定载荷 `WearQQ-UI-DEMO-QR`），不可扫码登录；登录功能停用。登录前 7 页与发消息 / 语音输入页的底部主按钮使用官方 `EdgeButton`，列表脚手架使用官方 `ScreenScaffold`（对齐原版 `mm3` / `r7a`）；长文页的确认按钮位于 `ScreenScaffold.edgeButton` 槽（原版 `zu7`/`r7a.c`），随列表滚到末尾由官方揭示并贴合圆屏底边。为后续功能预拉取了 `compose-navigation`、`horologist-compose-layout`、`media3-exoplayer`（当前代码未引用）；`media3-exoplayer` 的清单会给 APK 合并 `ACCESS_NETWORK_STATE` 与 `WAKE_LOCK` 权限，不含 `INTERNET`。`:demo` 使用 `wear-remote-interactions` 实现关于页的远程链接发送。
- `demo/src/main/assets/wq/*.txt` 为界面中「非商业化声明 / 免责声明 / CN Wear Overlay 许可」的展示文本（沿用自上游界面文案，版权归原作者）；字体 `RobotoFlex.ttf` 来自 Google Fonts（OFL-1.1，随附 `OFL.txt`）；`demo/src/main/assets/stickers/*.gif` 为本项目自绘的原创动态表情 GIF；`demo/src/main/assets/avatars/*.png` 与 `photos/*.jpg` 为本项目自绘的演示头像与示例图片（`scripts/gen-demo-assets.py` 生成）；`demo/src/main/assets/audio/*.wav` 为本项目用纯音合成脚本生成的演示语音（`scripts/gen-voice-assets.py`）。`avatars/original/` 下为原版 1.8.7 的原开发者头像（版权归原作者，仅用于关于页署名展示，不适用本项目 MIT 许可）。详见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
- 本项目为个人学习/自用目的的 UI 复刻与重制，与腾讯 QQ 及原 WearQQ 作者无关；不提供 QQ 协议或账号能力，请勿用于商业用途或违反任何服务条款。
- 本仓库**不包含**：QQ 内核/协议、原版 APK 代码、任何真实用户数据。包含的少量原版视觉资源：与原版一致的应用 Launcher 图标（`ui/src/main/res/mipmap-*`）、关于页原开发者头像（`demo/src/main/assets/avatars/original/`）与上游界面/声明文案；权利归属见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。

## 许可

[MIT](LICENSE)。第三方组件/素材许可见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
