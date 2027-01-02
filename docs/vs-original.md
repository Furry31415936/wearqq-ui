**简体中文** | [English](vs-original.en.md)

# 与原应用 UI 的不同之处与改进

> 对照对象：WearQQ Next 1.8.7（Wear OS 第三方 QQ 客户端）的界面。本仓库是其**独立的 UI 部分**的重构（不含内核、协议与账号）。  
> 原则：参考原版的能力面、尺寸与动效参数；**界面布局与示例数据为自研原创**，视觉组件与图标在存在官方等价物时改用 Wear Material 3 / Compose Material Icons 官方实现；不复制原版代码；少量原版视觉素材（Launcher 图标、关于页原开发者头像、上游声明文案）按署名使用，权利归属见 THIRD_PARTY_NOTICES。

## 一、总体定位

| | 原版 WearQQ Next | 本项目（WearQQ Nova） |
|---|---|---|
| 形态 | 完整客户端：72 条路由 + QQ 内核 / 登录 / 收发消息 / 保活 / 通知 | 纯 UI 库（`:ui`）+ 离线演示 App（`:demo`） |
| 数据 | 真实 QQ 账号与业务数据 | `WqBackend` 唯一接口；演示用 `DemoBackend` 合成数据 |
| 工程 | Compose 代码与业务强耦合、随 APK 分发、混淆 | 独立、无混淆的 Kotlin/Compose 源码；MIT 开源 |

## 二、改进与新设计（与原版不同之处）

1. **设计系统迁移到 Wear Material 3 / Material You（Expressive）**
   - 原版：自有颜色常量与字阶/圆角（`li8/j12`、`ntc/ltc/mtc`、`v9b`），大量手写尺寸与颜色。
   - 现在：单一 Wear `MaterialTheme` + 官方 ColorScheme 全套 token；**动态取色**（API 35+ 且表盘动态色开启时走 `dynamicColorScheme()`，否则使用 seed `#4285F4` 的浅/深静态色板）；`MotionScheme.expressive()` 弹簧动效；颜色全部走 `MaterialTheme.colorScheme.*`；字号以 typography 槽位为主，但聊天文字大小可由用户调节，少量按原版实测的数值（如 13sp 吐司文字、外观主题行 15sp/12sp）直接写死。
   - 结果：浅色/深色/表盘动态色统一，观感更贴近现代 Wear OS 与 Material You（原版使用固定配色）。

2. **图标与字体换成 Google 公开资源**
   - 图标：原版为 Material Icons（Filled 风格，如 `EmojiEmotions` / `Mic` / `KeyboardTab`）；本应用改用**官方 Compose Material Icons**（`material-icons-core` + `material-icons-extended` 1.7.8，Apache-2.0）：`WqIcons.X` 保留原名称并映射到 `Icons.Outlined` / `Icons.AutoMirrored.Outlined`，外观主题页按原版使用 `Icons.Filled`（Palette / Image / Delete），奖杯使用 `Icons.Outlined.EmojiEvents`；仅 QQ logo（自绘近似矢量）与 GitHub（Simple Icons CC0）保留品牌矢量。**应用 Launcher 图标改为原版同款**（从原版 APK 复制的 QQ 企鹅自适应图标，见第三节）。
   - 字体：原版自带字阶；本应用 **Roboto Flex**（OFL-1.1）+ Wear typography 字号槽位；中文回退系统 Noto。

3. **外观主题新增「深色模式」三态选择**（原创，原版没有）
   - 放在「设置 → 外观主题」首项（`SettingActionRow` + 选项面板：跟随系统 / 始终使用深色 / 始终使用浅色）；默认 `null` 跟随系统深浅（升级/首次安装行为不变）；副标题显示当前实际明暗，选择后持久化（`wq_dark_mode_override`）。
   - 主题：`WearQQTheme` 支持显式深浅覆盖；动态取色方案（`dynamicColorScheme()`）明暗与目标一致时采用，否则退回应用静态深/浅色板（自定义强调色仍生效），确保强制模式可靠；登录前 `WearQQLoginTheme` 同步优先 `dynamicColorScheme()`，无动态色时回退原版深色板，并叠加自定义强调色。

4. **聊天空态新增「小奖杯」**（原创，原版没有）
   - 原版空态只有「暂无消息」+「发条消息，和大家打个招呼吧」。
   - 本应用在副标题下增加官方 Material Icons `EmojiEvents`（28dp，primary 着色）——致敬 Pixel Watch 清空通知 *You're all caught up!* 的小奖杯。

5. **官方组件与交互（自研封装仅保留 API 兼容）**
   - 通用视觉组件改用官方 Wear M3 / Material 3 组件，`Wq*` 仅作薄封装保留调用点：`WqPillButton` → 官方 `Button`；`WqMiniButton` / `WqTopCapsule` / `WqLabelCapsule` / `WqBackEscapeChip` → 官方 `CompactButton`；`WqPillTabs` → 官方 `TextToggleButton` 单选组；`WqOptionRow` → 官方 `Card`（仍由调用方传 `Modifier.clickable/toggleable`；52dp 行最小高同时加在 Card 外层与内部 Row 上，先于官方 `CardTokens.ContainerMinHeight` 的 64dp 默认最小高，并让内容垂直居中，复刻原版 `p11.b`）；`WqActionRow` 使用自绘 `Box` 行容器（原版 52/64dp 最小高与 8dp 内边距，避开官方 `Card` 的 64dp 最小高）；登录页与外观页自绘单选圈 → 官方 Material 3 `RadioButton`；`WqAvatar`、`WqUnreadBadge`、外观色块使用官方 `Surface` 作底；外观页直接使用原版 Filled 图标。无官方等价物或此前明确要求保留的组件：`WqRoundToast`（原版底边弧形吐司；Wear M3 无 Snackbar/Toast，此前明确否决官方 ConfirmationDialog 方案）、语音波形、登录页二维码矩阵（ZXing 数据渲染）、`WqTextField`（官方 Compose Foundation `BasicTextField`，Wear M3 1.8 无 TextField）、`WqAnimatedSticker`（Coil）、`WqPageHeader` / `WqEmptyState`（仅布局，内部官方 Text/Icon）。
   - **边缘按钮策略（按原版）**：聊天与好友群聊的底部 `EdgeButton` 为回顶（`EdgeButtonSize.Small`，上箭头 `KeyboardArrowUp`，列表滚到末尾展开，点击 `scrollToItem(0, 0)`）；空间动态、聊天信息页按原版 `r7a.b` 无 EdgeButton，我的页保留回顶 EdgeButton；设置子页按原版 `s5b.s` 为「返回」EdgeButton（存储空间按原版 `enb.c` 保留回顶）；设置选项弹层按原版 `tpa.a` 无 EdgeButton；登录前 7 页、账号管理、联系人多选、发消息 / 语音 / 选图发送等保留主操作。所有点击型 `EdgeButton` 默认注册 Wear OS 7 单手点击并显示官方捏合提示（`holdGesture` 与禁用态自动不注册）。主界面页点按原版淡出：`HorizontalPagerScaffold` 的 `pageIndicatorAnimationSpec = spring(1f, 400f)`（原版 `bf8.a` 传 `x4a.b` = `spring(1f, 400f)`，官方 `AnimatedIndicator` 在屏幕空闲约 2 秒后淡出、翻页滚动时淡入；默认 null 时不启用淡入淡出）。展开的 EdgeButton 可能遮住底部页点，与原版一致不做隐藏。
   - **Wear OS 7 单手手势**：`WqEdgeScaffold` 与 `WqListScaffold` 的 `ScalingLazyColumn` 列表都注册官方 `Primary + Scrollable`（`OneHandedGestureDefaults.scrollDown`，50% 视口 / 到头回卷；聊天页无 EdgeButton 也有），滚动指示器改用官方 `OneHandedGestureScrollIndicator`；所有点击型 `EdgeButton` 默认注册 `Primary + Clickable` 并包 `OneHandedGestureClickIndicator` 捏合提示（`holdGesture`/禁用态除外），与父列表 Scrollable 按官方优先级组合（先滚到可见再点击）。`Dismiss` 不接管，交给系统返回 / 现有 BackHandler。通过 `LocalOneHandedGestureEnabled` 只让当前可见页注册（Pager 邻页、AnimatedContent 退出页、overlay 背景页、聊天录音中禁用）；不支持的手势设备由官方库 no-op。README 记录了模拟器 `IWearGestureService` 的 ADB 测试方法。
   - 主界面四页：Wear `HorizontalPager` + `HorizontalPagerScaffold`（自带页点）；QQ空间、我的使用原版 `j66` 风格的居中主色页头（`WqSectionHeader`，14/16/14/12 内边距、最小高 48dp），聊天 / 好友群聊保留顶部胶囊 + 左对齐页头；`autoCentering = null` 顶部锚定；列表水平内容边距统一采用原版 `r7a` 默认：屏宽 5.2%，顶部/底部按原版 10% 屏高（聊天页顶部另加圆屏安全内边距，作为列表的初始顶部留白）；切页/从详情返回保留当前页与筛选。
   - 会话列表：长按动作页（全屏列表，置顶 / 免打扰 / 标为已读 / 取消；对齐原版 `jn6.a`）、全部已读、进入会话自动已读、未读角标与静音/置顶标记。
   - 其它页面：通知中心（好友/群通知、已读、全部已读、同意/拒绝）、添加好友（碰一碰演示 / 搜索加好友 / 创建群聊演示）、联系人/群列表与详情、QQ 空间（「空间动态」页头 + 发布动态 / 我的动态 / 动态消息三选项、动态 feed、点赞、详情、用户空间、动态消息）、我的（资料卡、我的收藏、账号管理、设置、关于、退出登录）、登录前引导流程。以上均为本地状态演示。

6. **聊天页细节：对齐原版参数 + 少量补强**
   - 三胶囊底栏照原版 `pf1.f` 尺寸：键宽 `(W−8)/3`、间距 4dp、水平 36dp、距底 16dp、图标 24dp（实测 456px 屏下键底 416px ≈ 原版 415px）。
   - 按住录音照原版 `pf1.h / pf1.i / pf1.j` 动效：行高 48↔72dp、键高 40↔64dp、麦克风变宽整行、两侧 160ms 淡出并禁用、`spring(0.5, 400)`、26 根 3dp 波形条（高 `6 + level×26`dp、不足前置 0.08f）。
   - 滚动收起照原版 `ka1 / ia1`：向下回看（≥16dp）收起——下移自身高度 + 缩到 0.8 + 淡出到 0；向最新方向滚动（≥16dp）或回到最新可见处恢复；短会话恒展开。
   - 补强：按住不足 **800ms** → Toast「录音时间太短」且不发送（对齐原版 `o8d / c8d` 的时长规则）；4×4 表情面板（点选发送）；发消息页与语音输入页按原版复刻（见第三节）；`doSend` 读取最新文本，避免输入法组合态旧闭包；新消息到达时仅在自己发送或停在最新消息处才自动滚到底部（回看历史不跳转）。

7. **工程与开源改进**
   - `:ui` 纯 UI 库 + `WqBackend` 单一缝（`StateFlow<WqMainData>` + 动作方法）：零内核依赖，可嵌入任意后端；`NoopBackend` / `DemoBackend` 可切换。
   - `:demo` 独立演示 App（`rebuild.shell.demo`），携带字体、声明文本与自绘素材（头像示例图片 / 动态表情 GIF）；应用 Launcher 图标（原版同款）放在 `:ui` 模块的 `src/main/res/mipmap-*`，由 `:demo` manifest 引用；仓库**不含原版 APK 代码/内核**；关于页原开发者头像（`avatars/original/moye.jpg` / `qinxian.webp`）来自原版 1.8.7 并已随 demo 提供（版权归原作者），缺省回退文字头像（与原版一致取前 2 字符，空白为 `Q`；特别鸣谢 Ryokuryuneko 为 "Ry" 文字头像）。
   - 干净可读的 Kotlin / Compose 源码（无混淆）；MIT 许可；中英双语 README、截图与第三方声明。
   - 纯 UI 运行开销小：开发包进程 PSS ≈ 34MB。
   - 圆屏回归：基于 uiautomator dump 文本四角 vs R=228 的检查 + 真机手势走查（Pixel Watch 3 45mm / Wear OS 7.1 / 456×456）。

8. **新增动态表情（GIF 贴纸，原创素材）**
   - 聊天表情面板在 4×4 静态 emoji 下方新增「动态表情」分区：3 个原创循环 GIF（心跳 / 弹跳球 / 旋转星，96×96 透明、90ms/帧；`demo/src/main/assets/stickers/`）。
- 点选即发送为聊天消息（`WqChatMessage.sticker`，96dp，直接画在聊天页背景上、无气泡，透明区域透出页面背景；对齐原版「大表情/收藏表情」不含气泡的样式）；`WearQQ Nova 开发者群` 演示会话预置一条收到的贴纸消息；会话列表预览显示「[动态表情]」。
   - 渲染使用 **Coil 3**（`coil-compose` + `coil-gif` 3.7.0）：`AsyncImage` / `AsyncImagePainter` + `AnimatedImageDecoder`（API 28+ → `ImageDecoder` / `AnimatedImageDrawable`；API 26–27 回退 `GifDecoder`）。该路径与 1.8.2 正常播放动图时的 `AsyncImage` 生命周期挂接一致（`onRemembered` → `DrawablePainter` 设置 callback / visible / start）；1.8.5 起聊天图片改为手搓 painter + `Modifier.painter`，跳过了该挂接。

9. **交互、可读性与状态保持的修正（改进阶段 2–4）**
   - **导航**：系统返回逐级回退（详情路由改为可保存 token，含嵌套返回链；设置页栈、好友筛选、聊天草稿均可保存，界面重建后保持）；默认删除所有常显返回按钮，仅当「屏蔽返回键」开启时显示小胶囊「返回」作为退路。
   - **内容一致性**：单聊不显示对方昵称与头像（群聊头像 / 合并连续消息头只对群聊生效）；「我的」页「动态」只统计本人动态；AI 服务关闭时隐藏 Astra 入口；存储清理确认框与操作一一对应；聊天设置「左滑回复」副标题补全。
   - **草稿**：输入页草稿按会话保存（`chatDrafts`，`rememberSaveable`），发动态草稿单独保存；离开重进仍在，发送/发表成功后清空。
   - **对比度**：浅色模式下自定义/预设强调色自动压暗到对浅色表面（background 与三级 surfaceContainer）≥4.5:1（WCAG AA），`onPrimary` 自动取黑/白；深色模式保持原色。新增 `ThemeContrastTest`（12 预设 + 极浅自定义色 + 深色不变）。
   - **圆屏与输入**：聊天列表左右内边距 10→16dp（下缘时间/头像不被圆屏切）；输入页、发动态页、添加好友搜索列表加 `imePadding()`（Wear OS 7.1 上 Gboard 为全屏组合界面，属平台限制）；聊天底栏上移量同时加到列表底部留白。
   - **输入法兼容**：修复 TextFieldState 双向同步的回声竞态（快速输入时旧值写回导致丢字）；`WqControlledTextField` 用最近回写值环形缓冲区分回声与外部改写。

10. **真实存储 / 设置生效标注 / 本地图片素材（改进阶段 5）**
    - **存储空间不再只是外壳**：顶部「WearQQ Nova 当前占用」= 应用 `cacheDir` + `filesDir` 的真实字节数（附缓存 / 本地文件拆分）；四个分类行（图片 / 视频 / 语音 / 文件及其他）使用标准 Material 3 `Checkbox`（行尾、系统样式），默认四类全选；下方两行动作对齐原版 1.8.7 `enb.c`：四类全选时「清理所选内容」副标题为「全部清除，包含聊天文字」，需先选会话，确认后经 `WqBackend.clearChatLocalData` 清空所选会话的示例聊天记录并删除该会话 `cacheDir/chat_media/<chatId>/` 媒体缓存（不影响其他会话），RoundToast 报告释放大小；未全选类型时同一行显示「仅清理全部会话中所选类型的缓存，保留聊天文字」，只删所选类型缓存文件（保留聊天文字），会话行与「选择全部会话 / N/M 个会话」行禁用；缓存文件按扩展名分类，无扩展名的缓存文件（如 Coil 磁盘缓存）用文件头嗅探；会话行显示该会话本地示例数据的近似大小（标题下方副标题）；列表滚到底部出现上箭头 EdgeButton，点按滚回顶部。分类行不再显示每类大小。
    - **设置生效标注**：每个设置页顶部新增说明条，明确本页哪些项真实生效、哪些仅为演示（仅保存设置值）。真实生效项：长按触感反馈、保持屏幕常亮、屏蔽返回键、返回时先回消息、深色模式三态、强调色（预设/自定义）、调换输入和语音按钮、隐藏聊天页语音按钮、UI 大小缩放、聊天底栏上移、聊天文字大小、群聊显示头像、合并连续消息头；其余（AI 全部、猫娘、保活、通知、群聊昵称双行、聊天设置其余项、显示与缩放其余项、开发者）明确标为演示。
    - **本地图片素材**：新增本项目自绘的原创素材（`scripts/gen-demo-assets.py` 生成）：10 个 128×128 几何抽象头像（`assets/avatars/*.png`）与 4 张 480×360 示例图片（`assets/photos/*.jpg`）。`WqAvatar` 增加可选 `image` 字段（有图用 Coil 3 `AsyncImage` 从 asset 加载，无图回退首字占位）；`WqChatMessage.image` 支持静态图片消息气泡（示例会话「陈屿」的封面图）；`WqQzonePost.images` 让 QQ 空间动态显示真实缩略图（原为色块占位）；部分联系人/通知仍保留首字头像以展示回退。

11. **交互、无障碍与数据安全细节（改进阶段 6）**
    - **录音滑走取消**：按住录音时把手指移出按钮范围再松开 = 取消（`tryAwaitRelease()` 返回 false），不发送、也不提示「录音时间太短」，弹「已取消发送」吐司；读屏用户可通过语义点击切换开始/结束录音。
    - **会话最近活动排序**：发送消息或贴纸后，会话移到其所在分组（置顶组 / 非置顶组）最前，其余相对顺序不变。
    - **聊天页内已读**：停留在聊天页时消息数变化（新消息到达）也会调用 `markChatRead`。
    - **退出登录二次确认**：我的页点「退出登录」先弹确认框（退出后回到登录前引导流程，本地设置与聊天记录保留）。
    - **设置写盘节流**：`WqSettingsState.update` 把 SharedPreferences 的整表重写合并为 300ms 内最多一次（文本域逐字符输入不再逐次重写全部设置）；`flush()` 可立即落盘。
    - **API Key 安全**：AI 服务配置里的 API Key 用 `OutputTransformation` 等长替换为「•」遮罩显示（真实值仍只在 TextFieldState 中）；已有 Key 时输入框清空不会抹掉已保存的 Key（留空不覆盖）；保存过的自定义服务会出现在「服务商与模型」并可「点击设为当前服务」（`aiServiceProvider = "custom"`），AI 菜单副标题同步显示当前服务名。
    - **无障碍**：筛选胶囊 `selectable(role = RadioButton)`（读屏可播报选中态）；录音按钮提供语义 click（开始/结束录音）；RoundToast 放进 polite live region 并带 `contentDescription`，触发时读屏会播报文案。
    - **可点区域**：添加好友搜索按钮 34→44dp（图标 18→22dp）；QQ 空间点赞行最小 48dp。
    - **清理与文档**：删除未用的 Home/Welcome/DevCheck/StatementList 屏幕、7 个未用图标（Refresh/BrightnessMedium/Checklist/Colorize/Delete/Movie/Wallpaper）与未用 `VoicePhase` 枚举；隐私声明的 ANDROID_ID 段落改为「原版说明 + 本项目不读取 ANDROID_ID、不发起网络请求」；修正若干文档表述（字号、Launcher 图标归属等），README 后端清单补 `publishQzonePost` / `markQzoneNoticesRead` / `clearChatMessages` 并说明字体/声明文本/自绘素材由宿主 App 打包提供。

12. **页头按原版对齐（不再统一左对齐）**
    - 空间动态、我的、设置页/子页/选项弹层、长文页的页头改用原版 `j66.a` 风格 `WqSectionHeader`：`TitleMedium`、居中、主色 `primary`（长文页为 `onSurface`）、内边距 14/16/14/12、最小高 48dp；空间动态 / 我的 / 设置页顶部使用原版 10% 屏高留白。聊天 / 好友群聊保留顶部胶囊 + 左对齐页头（原版这两页不使用 `j66`）。

13. **设置开关改用系统 Wear M3 `SwitchButton`（M3 Expressive）**
    - 全部设置开关行改用官方 `androidx.wear.compose.material3.SwitchButton`（Wear Compose Material3 1.8.0-beta01 自带；整行可切换，语义 `Role.Switch`）：选中时整行 `primaryContainer` 高亮 + `onPrimaryContainer` 文字，轨道 `primary`、拇指（`primaryContainer`）内画 `primary` 对勾；未选中时行 `surfaceContainer`、轨道 `outline` 描边、拇指 `outline`；图标 `primary`，标签/副标题用 `LabelMedium`/`LabelSmall`；最小高 52dp、内容内边距 14/8dp、26dp 全胶囊（`CornerLarge`）。取代此前复刻原版 `s5b.r / ywb.b` 的紧凑自绘开关（36×20dp、无对勾、行底色不变）。仅开关行变化，其余设置行仍按原版度量。

14. **两页底部主按钮改用官方 Wear M3 `EdgeButton`，发消息 / 语音输入功能补全**
    - 「发消息」与「语音输入」的底部主按钮改用官方 `androidx.wear.compose.material3.EdgeButton`（`EdgeButtonSize.Medium`，70dp 形状 + 组件固有上下 padding = 76dp；图标 `EdgeButtonDefaults.MediumIconSize` = 32dp）；配色按原版 `a5d` 的 Primary / Secondary / Error 映射为 `primary/onPrimary`、`secondaryContainer/onSecondaryContainer`、`errorContainer/onErrorContainer`，禁用态 `surfaceContainerHigh/onSurfaceVariant`。
    - 新增 `WqEdgeScaffold`：`ScalingLazyColumn` + 贴底 `EdgeButton`（父容器高度在 0 ↔ 76dp 间动画 250ms，内容始终预留按钮高度 + 8dp 间隙；仅当最后一项可见时按「最后一项底边与屏幕底边间距 − 1dp」展开），默认边距沿用原版 `r7a`（屏宽 5.2% / 屏高 10% 顶与底）。
    - 发消息页：`N 字` 计数（不含 token 字符）、回复卡（长按消息 →「回复消息」）、群聊「@全体成员」、token 化输入（`[图片]` / `[动态表情]` / `@全体成员 `）、含 token 与回复的持久化草稿、快速发送小按钮、隐藏输入语音入口、内置图片多选与内置音频三段转换。
    - 语音输入页：七态状态机、真实 `MediaRecorder` 录音（AAC 16 kHz 单声道、最长 120s 自动停止、最短 800ms、滑出取消）、真实 `MediaPlayer` 播放（m4a 临时文件或 assets 未压缩 WAV）、演示转写（1.6s）、重录、取消转换；聊天入口转写完成后自动回填输入页（`autoInsert=true`）；发送语音把时长 + 真实振幅波形作为 `WqVoiceMessage` 发到聊天页。

15. **登录前 7 页与列表脚手架改用官方 `ScreenScaffold` / `EdgeButton`，表冠可直接滚动列表**
    - 原版登录前 7 页与发消息 / 语音输入两页的脚手架 `r7a` 就是官方 Wear M3 `ScreenScaffold`，底部按钮 `mm3` 就是官方 `EdgeButton`；`WqEdgeScaffold` 由手写「高度显隐 + 固定预留」改为直接使用官方 `ScreenScaffold(scrollState, edgeButton = { EdgeButton(...) })`（滚动指示使用默认 `ScrollIndicator`，见第 16 条；原版参数：`ky1` edgeButtonSpacing 4dp，其余 0 / 8dp；`WqEdgeButton` 支持 `EdgeButtonSize`、图标键 / 带文案、Primary / Secondary / Error 与禁用态），`WqEdgeButton` 仍保留按住录音手势模式。
    - 登录前页由 `Column + verticalScroll` 改为 `ScalingLazyColumn`（`WqEdgeScaffold`），修复此前旋转表冠无法滚动登录前页的问题；滚动列表时底部按钮由官方按剩余空间展开。
    - 登录前 7 页底部按钮：欢迎 / 选屏 / 二维码 = 图标键 `EdgeButton(Small)`（下一步 / 刷新二维码）；卡顿声明（5s）、隐私声明、非商业化声明、免责声明（10s） = 带文案 `EdgeButton(Medium)`（「下一步」/「已了解」），倒计时期间显示「等待 N 秒」、语义「请等待 N 秒」并禁用。
    - 二维码页新增紧凑「进入主界面（演示）」胶囊（仅离线演示入口，原版无此按钮）；二维码由 ZXing core 3.6.0 在本地生成固定载荷 `WearQQ-UI-DEMO-QR` 的演示码（150dp 白底圆角卡）。
    - 依赖预拉取：`androidx.wear.compose:compose-navigation:1.8.0-beta01`、`com.google.android.horologist:horologist-compose-layout:0.7.15`、`androidx.media3:media3-exoplayer:1.11.2`（当前未接入；media3 清单合并带入 `ACCESS_NETWORK_STATE` / `WAKE_LOCK`，无 `INTERNET`）；`com.google.zxing:core:3.6.0` 已用于本地演示码。

16. **所有列表页统一接入官方 Wear M3 侧边滚动指示（`ScrollIndicator`）**
    - 依据 Google 官方 Wear Material 3 API：`ScreenScaffold` 的默认 `scrollIndicator` 参数为 `{ ScrollIndicator(scrollState) }`（传 `null` 才隐藏），由官方 `AnimatedIndicator` 在 `Alignment.CenterEnd` 托管；`ScrollIndicator` 按官方设计在滚动时显示当前列表位置与可见比例、停止滚动进入 `Idle` 后淡出，圆屏画贴合边缘的弧线、方屏画直线，颜色走 `ScrollIndicatorDefaults.colors()`（随浅色 / 深色 / 动态色主题），不可触摸；列表不可滚动时不显示。
    - `WqEdgeScaffold` 删除 `scrollIndicator = null`（登录前 7 页、发消息页、语音输入页、图片选择页、插入语音文件页自动获得官方指示器）；删除自绘 `WqScrollThumb`（原「按可见项比例绘制的装饰滚动条」）及其 `scrollThumb` 开关与调用。
    - 新增 `WqListScaffold`（`ScreenScaffold` 无 `edgeButton` 重载，`contentPadding = PaddingValues(0.dp)`，列表沿用各自既有 `contentPadding`，不引入 `ScreenScaffoldDefaults` 边距）并包裹：会话长按动作页、聊天详情（主界面四页早期也在此列，后改为 `WqEdgeScaffold` 并带回顶 `EdgeButton`；本节仅描述当时状态）（仅 `pane == null` 的聊天列表分支；进入输入 / 表情 / 语音 / 媒体 / 音频子面板时由子面板自己的脚手架提供指示器）、通知中心、动态消息、用户空间、添加好友 4 个子页（菜单 / 搜索 / 碰一碰 / 创建群聊）、设置各页（`SettingsScaffold` 全部页面）与选项页（`SettingChoiceSheet`）、表情 / 动态表情页。
    - 新增 `WqScrollScaffold`（`ScreenScaffold` 的 `ScrollState` 重载，默认 `ScrollIndicator(ScrollState)`）并包裹 `verticalScroll` 文本页：动态详情、发动态、声明正文（`StatementScreen`，供「我的 → 关于」的三条声明正文复用）。
    - 无其它布局改动：各列表 `contentPadding` / 滚动逻辑 / 底部按钮保持不变；未新增依赖。

17. **发消息页 / 聊天底栏按键配色与发消息页布局对齐原版（本次更新）**

    - 依据原版 `ky1`（发消息页）/`pf1.h`（聊天底栏）：聊天底栏三键改为 表情 `secondaryContainer`/`onSecondaryContainer`、按住录音 `primary`/`onPrimary`（录音中 `errorContainer`/`onErrorContainer`）、打开输入页 `primaryContainer`/`onPrimaryContainer`。

    - 发消息页：标题 `primary`、列表项间距 4dp、输入卡 20dp 圆角 `surfaceContainerHigh` + 顶部 10dp + 内部水平 12dp + 28dp 快速发送圆钮（右下 8dp、文本尾部 30dp 让位）、三键行图标在上文案在下（两侧键 `surfaceContainer` 高 58dp、圆角 18dp；「按住录音」键 `primaryContainer` 高 58dp，按住时 58↔84dp 展开且只显示 26 根 `onErrorContainer` 波形、两侧键 weight/alpha 收起；「处理中」为 `surfaceContainerHigh`/`onSurfaceVariant` + GraphicEq）、回复卡 18dp 圆角 `secondaryContainer` + 摘要 0.78 alpha、粘贴/换行各半宽 6dp 间距、发送 EdgeButton 禁用态 `surfaceContainerHigh` + `onSurfaceVariant`。spring 过冲按原版夹紧（weight ≥ 0.001、spacing ≥ 0、alpha 0..1），避免欠阻尼弹簧产生 `invalid weight`。

18. **好友群聊「多选」与批量操作（新增，原版没有）**

    - 页头右侧「多选」胶囊进入选择模式（「全选 / 取消全选」+ 圆形「退出多选」键；主界面是横向翻页 Pager，左缘返回手势会被翻页消费，因此提供显式退出键）；行内 22dp 选择圆、选中行 `primaryContainer`；底部 `EdgeButton`「操作 (N)」→ 全屏动作页（静音 / 取消静音（按所选状态出现）/ 退出群聊 (N) / 删除好友 (N) / 取消）；退出群聊 / 删除好友二次确认 + RoundToast；静音与关联会话免打扰双向同步；退出群聊 / 删除好友同时移除关联会话与本地消息。

19. **我的页底部复刻 + 关于 / 账号管理 / 我的收藏（本次更新）**

    - 「我的」底部改为 5 行纯图标胶囊行（我的收藏 / 账号管理 / 设置 / 关于 / 退出登录 `errorContainer` 红色），删除旧页脚；「声明与许可」升级为「关于」（原版 `j1` 结构 + 修订停更说明 + 本项目仓库行 + 开发者 / 原开发者 / 特别鸣谢 + 自有更新历史 + MIT 全文 + 开源组件与开发库清单 21 条）；新增「账号管理」（原版 `o6`：切换 / 右滑删除 / 仅剩 1 个禁滑 / 添加账号按钮）与「我的收藏」（原版 `fm7`：列表 / 详情 / 全屏查看器）。

20. **软件更名 WearQQ Nova（仓库名仍为 `wearqq-ui`）**

    - 应用内品牌文案（欢迎页、关于页、存储页、AI 默认提示词、通知标题等）中的「WearQQ Next」统一替换为「WearQQ Nova」（「WearQQ Next」仅保留在停更说明与描述原版项目的注释 / 文档中）；manifest label 改为 WearQQ Nova；包名、`WearQQApp` / `WearQQTheme` 等内部符号与仓库名不动。

21. **GitHub 图标（Simple Icons，CC0）**

    - 关于页「本项目仓库」行使用 GitHub 图标（来自 Simple Icons，CC0-1.0），仅作指向仓库的标识使用，与 GitHub 无关联；详见 `THIRD_PARTY_NOTICES.md`。

22. **聊天页左滑进入聊天信息页（复刻原版 `chat/{chatId}` 两页 Pager）**

    - 聊天页去掉顶部标题栏（会话名 / 群聊·好友），`contentPadding` 左右 5.2% 屏宽；顶部圆屏安全内边距（按圆弧与消息起始 x 计算，228dp 圆屏约 56dp；方屏回退 10% 屏高）作为列表的初始顶部留白（消息可滚动到屏幕上缘并像原版一样自然渐隐，不再在固定位置被截断渐白），底部保留固定底栏避让（`bottomBarLiftDp + 56dp`）；首次进入仅在最新消息不在视口内时滚到末尾，短会话保持在顶部完整显示；仅「屏蔽返回键」开启时保留顶部小胶囊「返回」。
    - 聊天详情改为 Wear `HorizontalPager` 两页：第 0 页聊天页、第 1 页聊天信息页（`ChatInfoPage`）；手指向左滑进信息页、向右滑回聊天页；录音中禁用 Pager 滑动；表情 / 输入 / 语音 / 媒体 / 音频 / 插入表情仍为整屏二级页。信息页页码以可保存的 `chatInfoOpen` 记录：从信息页进入个人资料 / 对方空间再返回仍停在信息页（`initialPage`）；从会话列表或联系人「发消息」重进聊天回到第 0 页。
    - 信息页按原版 `us1.d`：无标题栏、无底部 EdgeButton（原版 `r7a.b`）；头部 60dp 头像 + 名称（`TitleMedium`、居中、最多 2 行）+ 「QQ号/群号 uin」（`LabelSmall`、单行；空白显示「暂未获取」，原版 `us1.b`）；行沿用 `us1.c → yf5.a` 的圆角卡片（36dp 圆底图标 + 24dp 图标 + 16dp 间距 + 标题 `LabelSmall` + 副标题 `BodySmall` + chevron，跑马灯单行最小行高 52dp、换行（最多 2 行）最小行高 64dp；`WqActionRow` 保留可选参数）。**副标题默认按原版单行横向滚动**（Compose `basicMarquee`：`iterations = 3`、`animationMode = Immediately`、初始/重复延时 1200ms、间距 = 内容宽度 1/3、速度 30dp，对应原版 `mr2 → b9c.b(str, tr0.a(63)) → rq6/zq6`；标题不滚动）。好友 8 行、群聊 7 行的顺序、文案与图标（官方 Material Icons Outlined）对齐原版 `us1.d`；行模型与固定文案在纯 Kotlin `ChatInfoModels.kt` 中并有单测。
    - 所有行副标题统一由 `WqSubtitleText`（`WqSubtitleMode.Scroll / Wrap`、`wqSubtitleMode()`）渲染，默认（全局开关开启）**单行横向滚动**，marquee 参数同原版信息页副标题（`tr0.a(63)` → `rq6`/`zq6`）；覆盖 `WqOptionRow` 副标题（设置动作行 / 关于页 / 存储等，原 3 行换行）、`SettingSwitchRow` 的 `SwitchButton.secondaryLabel`（开关行副标题，原 3 行换行）与 `WqActionRow` 副标题（信息页行，原单行裁剪）——即应用内所有原本会换行的行副标题默认都改为滚动。
    - 「设置 → 显示与缩放」新增**「副标题滚动」**全局开关（原版无此项，默认开启 = 所有行副标题单行滚动；关闭后恢复换行显示：`WqOptionRow` / `SettingSwitchRow` 副标题最多 3 行、信息页 `WqActionRow` 副标题最多 2 行，超出省略号；持久化键 `wq_subtitle_scroll`，旧 `wq_info_subtitle_wrap` 自动迁移）。
    - 行行为：个人资料 → 联系人详情（`MainDetail.Contact` 增加 `returnTo`，token 支持嵌套返回链并兼容旧 `contact|id` token）；TA 的空间 → 对方 `QzoneUserSpace`；删除好友 → 弹窗「删除好友 / 确定删除该好友？」→ `removeContacts` 并返回上一级；清空聊天记录 → 弹窗「清空聊天记录？ / 清空后聊天记录将无法恢复，确定继续吗？」→ `clearChatLocalData`；语音 / 视频通话弹确认后吐司（演示）；查找聊天记录 / 总结历史（群聊「AI总结」）/ 群成员列表 / 群公告 / 精华消息 / 群设置吐司占位。
    - 信息页作为 Pager 第 1 页按原版 `r7a.b` 无 EdgeButton（原版信息页无回顶按钮），只保留 Wear OS 7 单手滚动手势（`Primary + Scrollable` + `OneHandedGestureScrollIndicator`），由外层 `WqOneHandedEnabled(currentPage == 1 && !isScrollInProgress && !recordingNow)` 门控。

23. **圆屏排版、边缘按钮与聊天信息页（本次修正）**
    - 所有列表使用统一 `rememberWqRoundScalingListState`（首次组合强制回顶），避免进程/配置恢复后页头停在半滚动位置；空间动态、我的、设置/子页/选项弹层使用居中主色 `WqSectionHeader` 与原版默认上下留白。
    - 边缘按钮按原版页面策略：聊天/好友群聊、我的页与存储空间为回顶，设置子页为返回，空间动态/聊天信息页与设置选项弹层无按钮；所有点击型 `EdgeButton` 默认启用 Wear OS 7 单手点击并显示官方捏合提示。
    - 聊天页顶部增加圆屏安全内边距（作为列表的初始顶部留白，滚动时消息进入上缘并自然渐隐），发送者名称不再进入上弧；`WqListScaffold` 增补单手滚动手势，聊天页在 Pager 当前页且未录音时启用；初始仅在最新消息不在视口内时滚动。
    - 聊天信息页头部名称最多 2 行、号码与行标题改用原版 `LabelSmall`、行间距 8dp、图标到文字 16dp、跑马灯行 52dp / 换行行 64dp，移除原版没有的底部 EdgeButton；长文页确认按钮回到官方 `edgeButton` 槽并贴合圆屏底边；登录前欢迎/引导页同步动态取色并叠加自定义强调色。

## 三、与原版保持一致的部分（有意复刻）

- 登录前流程的结构与文案：欢迎 → 卡顿声明（5s）→ 选屏 → 隐私声明 → 非商业化声明 → 免责声明（10s）→ 二维码；全部使用官方 `ScreenScaffold` 列表 + `EdgeButton` 底部按钮（原版 `r7a` / `mm3`），表冠可滚动；三份声明页按钮带文案「下一步 / 已了解」与「等待 N 秒」倒计时禁用态，欢迎 / 选屏 / 二维码为图标键「下一步 / 刷新二维码」；二维码用 ZXing 本地生成演示码（UI 演示，不可登录）。
- 聊天空态文案「暂无消息」「发条消息，和大家打个招呼吧」。
- 聊天底栏三键的含义与布局（表情 / 按住录音 / 打开输入页）、录音展开与滚动收起动效参数、波形参数。
- **发消息页**（原版 `chatActions/{chatId}` → `ky1`、`ib2` 标题「发消息」）：居中标题「发消息」；回复卡（「回复 名字」+ 摘要 + 关闭；无摘要回退「[消息]」）；输入卡（「消息」+「N 字」+ 多行输入 / 占位「输入消息」）；表情 / 按住录音 / 图片三键（图标在上、文案在下）；宽胶囊「插入语音文件」；并排「粘贴」/「换行」；「@全体成员」（群聊且尚未插入时显示）；内容 token 化显示为 `[图片]` / `[动态表情]` / `@全体成员 `；底部官方 `EdgeButton` 发送键（空内容禁用，滚到列表末尾展开）；快速发送 / 隐藏输入语音入口按设置生效。
- **语音输入页**（原版 `voiceInput/{chatId}` → `h7d`、`qj2` 标题「语音输入」）：七态（对齐原版 `r8d`），底部 `EdgeButton` 的图标 / 文案 / 色调按原版（按住录音 / 松开完成 / 处理中 / 发送语音 / 取消转换 / 发送文字 / 按住重录）；录音中卡（`m:ss` + 17 根实时波形 + 「最长 2 分钟」）、录音完成卡（播放 / 暂停 + 「录音完成 / 正在播放」 + 17 根波形 + `m:ss`）、转写中、识别结果（可编辑）、出错；操作行「转文字 / 重录」（识别结果且 `autoInsert=false` 时为「重新转写 / 重录」）；真实录音与播放，转写为演示文本；入口对齐原版（聊天底栏 / 发消息页按住 ≥800ms 松手）；`autoTranscribe` / `autoInsert` / `autoSendText` 参数沿用原版默认值；发送语音 / 发送文字后回聊天页。时长 `(ms+500)/1000` → `m:ss`、波形不足 17 前置 0.08 / 超出取末 17 均按原版 `h7d.n/o`。
- **回复与语音气泡**：长按聊天消息 → 原版样式 `AlertDialog`「回复消息」（「回复 青柠：摘要」，空回退「[消息]」），确认后进入发消息页并带回复卡；发送后引用行显示在气泡顶部（「回复 青柠：…」）；语音消息气泡显示波形与 `m:ss` 时长，会话预览为「[语音消息]」。
- **连续消息气泡**：群聊开启「合并连续消息头」后，连续同一发送者的气泡按原版 `k67.i` 形状衔接——四角默认 18dp，发送者侧为 6dp 小角；与上一条同发送者时发送者侧上角收为 6dp，处于连续组中间时不再保留小角；对方气泡底色用 `surfaceContainer`，内边距 10/8dp；孤立消息（好友只发一条、合并关闭）保持现有 14dp 全圆角样式。
- 四页信息架构：聊天 / 好友群聊 / QQ空间 / 我的；以及通知、联系人、动态、设置、关于等入口。
- QQ空间页头三选项（原版 1.8.7 `zb5.r` / `ue2` / `fa9` / `h49` / `ag9`）：居中主色页头「空间动态」（`WqSectionHeader`，`TitleMedium`/`primary`，14/16/14/12 内边距、最小高 48dp，对齐原版 `j66`）+ 整行胶囊「发布动态」（`primary`/`onPrimary` 高亮、铅笔图标）、「我的动态」（`surfaceContainer`/`onSurface`、人像）、「动态消息」（同底色、铃铛；未读 >0 时尾部 `error`/`onError` 胶囊角标、上限 99+）；发布页「发动态」「说点什么」「发表动态」与字数「N 字」、成功吐司「发表成功」、用户空间标题=昵称（空则「QQ空间」）与空态「该用户还没有发布动态」、动态消息空态「暂无动态消息 / 空间互动会显示在这里」及「该消息暂不支持回复」吐司均取自原版字符串。
- 456px 圆屏的尺寸与安全区体系、底栏 16dp 底距、图标 24dp 等。
- 列表滚动指示：所有列表页与 `verticalScroll` 文本页使用官方 Wear M3 `ScrollIndicator`（`ScreenScaffold` 默认 / `ScrollIndicator(ScrollState)`），与原版官方行为一致（滚动时显示、停滚淡出、圆屏弧形、随主题取色）。
- **应用 Launcher 图标**与原版一致：从原版 APK 逐字节复制的 QQ 企鹅自适应图标（`mipmap-anydpi/ic_launcher.xml` + `mipmap-{xhdpi,xxhdpi,xxxhdpi}` 的 `ic_launcher` / background / foreground / monochrome PNG），开源 demo 包 `rebuild.shell.demo` 已生效。
- **聊天页与聊天信息页**（原版 `chat/{chatId}` → `us1.f` / `us1.d`）：聊天页无标题栏，列表左右 5.2% 屏宽，顶部以圆屏安全内边距（约 56dp，按圆弧计算；方屏回退 10% 屏高）作为列表的初始顶部留白；两页水平 Pager 左滑进信息页；信息页头部（60dp 头像、名称、QQ号/群号）与好友 8 行 / 群聊 7 行的顺序、标题、副标题文案与图标对齐原版；**副标题默认横向滚动与参数同原版**（`tr0.a(63)` → `rq6`：`iterations = 3`、`animationMode = Immediately`、初始/重复延时 1200ms、间距 = 内容宽度 × 0.33333334、速度 30dp，`zq6` 计算间距；标题不滚动；同一滚动样式由 `WqSubtitleText` 全局应用于所有行副标题）；删除好友 / 清空聊天记录 / 语音通话 / 视频通话确认弹窗文案取自原版（`rkd.a` / `wa2` / `xa2`）。

- 选项行度量对齐原版 1.8.7 `p11.b`：设置动作/选择行（开关行例外：改用系统 `SwitchButton`，见第二节第 13 条）、QQ空间三选项、存储分类/会话选择、AI 生效范围统一为最小高 52dp、26dp 全胶囊、水平 14dp / 垂直 6dp 内边距、24dp 图标 + 6dp 间距、16sp 标题（`titleMedium`）；会话长按动作页按原版 `jn6.a` 为全屏列表。
- 外观主题页按原版 1.8.7 `o50.a` 复刻：「强调色」「聊天背景」分组标题（`j66.b`：TitleSmall、OnSurface、最小高 48dp、内边距 14/16/14/8）；「跟随系统强调色」单选行（最小高 52dp、14/8dp 内边距、24dp Filled Palette 图标、15sp/500 标题 + 12sp/500 副标题、右侧官方 Material 3 `RadioButton`（选中 `primaryContainer/onPrimaryContainer`，未选中 `surfaceContainer/onSurface`，点击清空自定义色））；12 色预设色块（`qbc.f8237a`：3 列 × 4 行、52dp 高、4dp 间距；未选中 50% 胶囊；选中 18dp 圆角 + 2dp OnSurface 描边 + 24dp 黑白对比对勾；语义 `contentDescription = 主题色 #RRGGBB`；使用官方 `Surface` 承载底色/描边）；「输入自定义颜色」常显（无图标/占位、最多 7 字符、不实时生效）；「应用自定义颜色」行（Filled Palette 图标、输入合法时选中高亮、副标题在「例如 #4FC3F7」/「请输入 6 位十六进制颜色」间切换、点击才应用并规范化为 `#RRGGBB`）；聊天背景区（选择背景 Filled Image、清除背景 Filled Delete **仅已设置背景时显示**、背景变暗滑块 Filled Image 22dp / 18dp 圆角卡片 / 12dp 内边距 / TitleSmall 标题 / LabelSmall primary 数值）；页面尾部 20dp 留白；`SettingsSectionHeader` 与 `SettingSliderRow` 共享组件同步对齐原版。外观主题页使用官方 `Icons.Filled`（Palette / Image / Delete）以对齐原版 Filled 风格；单选/色块/行组件已改用官方组件，度量随官方默认值有轻微变化。

## 四、尚未实现 / 演示边界（与原版的差距）

演示包按真实使用场景呈现界面，包括存储占用、功能支持和操作体验。演示包只提供界面演示，联网功能保持停用，不发起网络请求。以下条目记录当前实现与原版的差距。

- **多选 / 账号管理 / 我的收藏**：「多选」与批量动作只在演示数据上生效；账号管理为 3 个示例账号（切换 / 删除只更新 `me`，共用同一示例会话数据；添加账号仅吐司）；我的收藏为本地 5 条示例数据（图片来自 `assets/photos/`），无网络加载 / 分页 / 失败重试；未实现原版应用图标 7 连点解锁开发者模式。演示不登录、不收发真实消息、不接 QQ 协议；全部数据为 `DemoBackend` 合成示例（青柠、林可、陈屿、周小满、苏木……）。
- **语音**：录音与播放是真实的（`MediaRecorder` AAC 16 kHz 单声道 / `MediaPlayer`），**转文字是演示文本**（1.6s 后返回固定示例「明天上午十点开会，记得带上项目资料。」，不联网、不接 ASR）；「插入语音文件」使用内置 3 段 WAV 示例（`assets/audio/`），不读取系统音频库、不申请存储 / 相册权限（原版有授权流程）；聊天内语音气泡仅显示波形与时长，点击不播放（原版聊天内嵌播放 / 长按菜单未复刻）；语音页发送语音 / 发送文字不带回复引用（与原版一致）。
- **发消息页的简化**：图片选择器使用内置 4 张示例图片（`assets/photos/`），不读取系统相册、不申请存储权限（原版 `pe1` 有相册授权流程）；「@全体成员」在群聊且未含 token 时即可用（原版限群主/管理员）；未接入原版 `useSingleSendButton`（聊天底栏单发送键变体）；滚动指示已统一为官方 `ScrollIndicator`（原版同款官方行为；自绘装饰滚动条已移除）；`WqEdgeScaffold` 已改用官方 `ScreenScaffold` 托管 `EdgeButton`（原版 `r7a` 同款），不再手写高度显隐。
- **登录为演示**：当前二维码由 ZXing 在本地生成固定演示载荷（`WearQQ-UI-DEMO-QR`），不是可登录的真实二维码，也不联网；无 wlogin / 多态登录。登录界面按真实使用场景呈现。联网登录保持停用。登录前 7 页的「进入主界面（演示）」胶囊仅为离线演示入口。
- **页面覆盖**：原版 72 条路由中的大部分子页面尚未实现——收藏表情管理、群管理、视频消息与播放器、文件/语音收藏、红包、评论编辑等。QQ空间的**动态发布为纯文本简化版**（原版图片/视频/表情/@好友/位置/拍照/录像/语音输入未实现），**动态消息回复为外壳**（仅弹「该消息暂不支持回复」），**我的动态/对方空间**为精简用户空间（标题=昵称，资料卡只含头像/昵称/QQ/签名）。
- **设置**：已按原版 1.8.7 的 18 条设置路由重建 17 个页面（首页 10 行顺序/文案对齐；通用、外观主题、保活、通知、聊天、显示与缩放、AI 功能设置（菜单 + Astra / AI 服务 / 服务编辑 / AI 总结 / AI 回复）、群聊、存储空间、开发者、猫娘助手及生效范围）。当前 UI 能承载的设置真实生效：长按触感反馈、保持屏幕常亮、屏蔽返回键（含确认框）、返回时先回消息、深色模式三态、应用自定义主题色、调换输入和语音按钮、隐藏聊天页语音按钮、隐藏输入工具语音入口、启用快速发送按钮、UI 大小缩放、聊天底栏上移、聊天文字大小、副标题滚动（全局，默认开启；关闭后所有行副标题换行显示）、群聊显示头像、合并连续消息头；其余为可操作并持久化的外壳（`wq_ui_settings`），AI 功能设置仅框架、不联网；各设置页顶部已标注本页哪些项真实生效、哪些仅为演示（仅保存）。存储空间已按真实使用实现：扫描应用 cacheDir / filesDir 显示真实占用与分类，支持真实清理所选类型的缓存文件与所选会话的示例聊天记录。聊天背景三项仅保存选择。
- **真实体验**：头像、聊天静态图片与 QQ 空间图片现在是本项目自绘的本地示例素材（Coil 从 assets 加载），不是原版/真实 QQ 图片；少量头像仍用文字占位展示回退（取前 2 字符，空白为 `Q`）。**关于页原开发者头像**使用原版 `moye.jpg` / `qinxian.webp`（已随 demo 提供，版权归原作者）；特别鸣谢按原版为文字头像「Ry」。**动态表情（GIF 贴纸）已作为新增功能演示**（见上）；收藏表情管理、消息撤回、重发、已读回执等未复刻。这些界面按真实使用场景呈现。需要联网取得的内容保持停用。
- **有意的视觉差异**：图标使用官方 Compose Material Icons，除外观主题页用 Filled（Palette/Image/Delete）外大多为 Outlined（原版也以 Filled 为主）、Roboto Flex（原版自带字族）、颜色跟随 Material You 动态色（可能随表盘变化）；通用组件改用官方 Wear M3 组件后，触摸目标/高度略大于原版自绘小胶囊（如 `CompactButton` 的 48dp 触摸区、`TextToggleButton` 的 52dp 高度），部分页面可见条目数略少。
- **聊天信息页**：查找聊天记录、总结历史（群聊「AI总结」）、群成员列表、群公告、精华消息、群设置只有吐司占位（原版跳转到对应路由）；语音通话 / 视频通话仅确认 + 吐司，不接 QQ 音视频；「删除好友」未复刻原版「删除中」过渡；演示数据下 `clearChatLocalData` 清空该会话示例消息、`removeContacts` 删除示例联系人与关联会话；原版信息页无回顶 EdgeButton，本项目同样不显示，保留单手手势；原版只有信息页副标题滚动，「显示与缩放 → 副标题滚动」全局开关为本项目新增（默认开启即所有行副标题单行滚动；关闭后换行显示：设置/开关行最多 3 行、信息页行最多 2 行，超出省略号）。
- **素材说明**：声明/许可文本沿用原版界面文案（版权归原作者）；QQ logo 为自绘近似矢量；关于页原开发者头像已随 demo 提供、版权归原作者；详见 `THIRD_PARTY_NOTICES.md`。
