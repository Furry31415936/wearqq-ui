package rebuild.shell.ui.main.about

import androidx.compose.ui.graphics.vector.ImageVector
import rebuild.shell.ui.StatementKind
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.model.WqAvatar

/**
 * 关于页（原版 `j1`）的全部文案与数据。原版「关于软件 / 软件简介 / 停更说明 / 声明 /
 * 开发人员名单 / 特别鸣谢 / 版本记录」结构保持一致；按本项目要求：
 * - 软件更名为 WearQQ Nova（仓库名仍为 wearqq-ui）；「WearQQ Next」仅保留在停更说明（指原版项目）。
 * - 开发者 = 本项目；原版开发者 = 「原开发者」；原版「特别鸣谢」保持原名。
 * - 更新历史为 WearQQ Nova 自己的版本记录；新增 MIT 协议与开源组件/开发库清单。
 */

data class AboutPerson(
    val name: String,
    val role: String,
    val avatar: WqAvatar,
)

data class AboutStatement(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val kind: StatementKind,
)

data class AboutChangelog(
    val version: String,
    val items: List<String>,
)

data class AboutLicense(
    val name: String,
    val detail: String,
)

const val ABOUT_PRODUCT_NAME: String = "WearQQ Nova"

const val ABOUT_REPO_URL: String = "https://github.com/Furry31415936/wearqq-ui"
const val ABOUT_REPO_SUBTITLE: String = "Furry31415936/wearqq-ui"
const val ABOUT_REPO_TITLE: String = "本项目仓库"

/** 原版 R.string.about_description；软件名替换为 WearQQ Nova。 */
const val ABOUT_DESCRIPTION: String =
    "WearQQ Nova 是一款专为安卓手表打造的第三方非官方 QQ 手表客户端，致力于提供简洁、流畅且适合腕上操作的聊天体验。\n\n" +
        "项目使用 Kotlin、Jetpack Compose 与 Wear Material 3 构建，目前仍在积极开发中，部分功能可能尚不稳定。\n\n" +
        "WearQQ Nova 与腾讯公司无任何关联，QQ 是腾讯公司的商标。"

const val ABOUT_STOP_NOTICE_TITLE: String = "WearQQ Next 停更说明"

/** 原版 w62 停更说明 + 本项目修订：改「WearQQ Next 项目」、末尾换行追加 Nova 说明。 */
const val ABOUT_STOP_NOTICE: String =
    "鉴于项目可能涉及法律及合规风险，为避免对相关权利方造成影响，WearQQ Next 已中断维护。\n" +
        "如您自行获取、修改或以其他方式改动 WearQQ Next 项目，请自行承担由此产生的一切法律责任与风险。\n" +
        "但这里是 WearQQ Nova，Nova 项目没有停更哦~ 您可以自行获取、修改或以其他方式改动 Nova 项目。"

/** 声明行（原版 ix8 + g1）：仓库行下方依次三条；标题 primary（莫奈取色）。 */
val ABOUT_STATEMENTS: List<AboutStatement> = listOf(
    AboutStatement(
        title = "非商业化声明",
        subtitle = "永久免费与非商业化原则",
        icon = WqIcons.VolunteerActivism,
        kind = StatementKind.NonCommercial,
    ),
    AboutStatement(
        title = "免责声明",
        subtitle = "使用风险与第三方权利",
        icon = WqIcons.Policy,
        kind = StatementKind.Disclaimer,
    ),
    AboutStatement(
        title = "CN Wear Overlay 1.3.0 · Star_ZER0",
        subtitle = "Apache-2.0 WITH LLVM-exception",
        icon = WqIcons.Policy,
        kind = StatementKind.CnWearOverlay,
    ),
)

/** 开发者（本项目）。 */
val ABOUT_DEV_SELF: List<AboutPerson> = listOf(
    AboutPerson("Furry31415936", "WearQQ UI 项目维护 / 界面重建", WqAvatar("F", 3)),
)

/**
 * 原开发者（原版 j1.f6314a 的名单与职责）。
 * 头像路径来自原版 1.8.7 的 `res/drawable/moye.jpg` / `qinxian.webp`；公开 demo 已随包提供
 * `assets/avatars/original/`（版权归原作者，见 THIRD_PARTY_NOTICES）；宿主缺省时 WqAvatar 回退文字。
 */
val ABOUT_DEV_ORIGINAL: List<AboutPerson> = listOf(
    AboutPerson("爅峫", "项目发起者/内核通信实现/大部分核心功能", WqAvatar("爅", 2, image = "avatars/original/moye.jpg")),
    AboutPerson("琴弦上的小医生", "联合开发者/前端开发/部分功能实现", WqAvatar("琴", 1, image = "avatars/original/qinxian.webp")),
)

/** 特别鸣谢（原版 zrb Supporter）：原版为文字头像（取前 2 字符 "Ry"，primaryContainer/onPrimaryContainer）。 */
val ABOUT_SPONSORS: List<AboutPerson> = listOf(
    AboutPerson("Ryokuryuneko", "QQ 2411273874", WqAvatar("Ryokuryuneko", 0)),
)

/** 我们自己的更新历史（第一个为当前版本，其余通过「查看历史更新」展开）。 */
val ABOUT_CHANGELOG: List<AboutChangelog> = listOf(
    AboutChangelog(
        version = "当前版本（开发中）",
        items = listOf(
            "聊天页上方不再出现白色渐隐遮挡：顶部圆屏安全区改为列表的初始顶部留白，消息回看时可滚动到屏幕上缘并按原版自然渐隐（此前列表在 56dp 处被截断并渐白）",
            "聊天气泡在开启「合并连续消息头」时对齐原版连续气泡圆角（18/6dp 衔接）、内边距与原版底色，单条消息保持现有样式；主界面二级页过渡对齐 Wear OS 导航（滑动 + 缩放 + 淡入淡出）；外观「深色模式」拆为跟随系统（M3 开关）+ 深色/浅色模式（圆圈单选，跟随系统开启时灰显禁用）",
            "空间动态三选项、我的页与设置等选项行恢复原版 52dp 行高与内容垂直居中（外层卡片与内部行同时设最小高，避开官方 Card 默认 64dp 最小高）；账号管理滑动行卡片在 84dp 槽内居中",
            "聊天信息页行高对齐原版：跑马灯单行 52dp、换行 64dp；图标到文字间距 16dp，文字与图标圆心对齐",
            "空间动态 / 我的 / 设置 / 聊天信息页的页头按原版改为居中主色小节头，恢复列表时强制回到顶部",
            "欢迎、长文页与所有点击型边缘按钮默认显示 Wear OS 7 单手捏合提示；欢迎/引导页同步表盘动态取色",
            "聊天页顶部增加不滚动的圆屏安全内边距，发送者名称不再被裁；聊天页支持单指捏合滚动",
            "好友群聊与我的页恢复底部回顶按钮，空间动态/聊天信息页按原版无边缘按钮，设置页改为返回",
            "所有行副标题默认改为单行横向滚动；「显示与缩放」新增全局「副标题滚动」开关（关闭可换行显示）",
            "聊天页支持左滑进入聊天信息页（好友 8 行 / 群聊 7 行，按原版无回顶 EdgeButton，含 Wear OS 7 单手手势）",
            "聊天页去掉顶部标题栏，左右 5.2% 屏宽 + 顶部圆屏安全内边距",
            "软件更名为 WearQQ Nova（仓库名仍为 wearqq-ui）",
            "新增「关于」页面，补充 MIT 协议与开源组件 / 开发库清单",
            "新增「账号管理」：账号切换与滑动删除",
            "新增「我的收藏」：列表、详情与图片查看",
            "好友群聊支持多选：批量静音、退出群聊、删除好友",
            "发消息页与聊天底栏按键对齐原版（含「按住录音」按钮）",
            "所有列表页改用官方 Wear M3 滚动指示器",
            "聊天与好友群聊、存储空间保留回顶 EdgeButton；设置子页为返回 EdgeButton",
            "适配 Wear OS 7 单手手势：所有列表滚动与点击型 EdgeButton 点击 / 捏合提示",
            "通用组件改用官方 Wear M3 组件，图标改用官方 Compose Material Icons",
            "关于页原开发者头像支持原版图片（宿主提供）与鸣谢文字头像「Ry」",
        ),
    ),
    AboutChangelog(
        version = "v0.3.0",
        items = listOf(
            "设置全页按原版复刻（17 个页面，开关改用官方 SwitchButton）",
            "登录前 7 页改用官方 ScreenScaffold / EdgeButton，新增本地演示二维码",
            "QQ空间：发布动态、我的动态与动态消息",
            "表情面板、按住录音与语音输入七态（真实录音 / 播放）",
            "动态表情与图片消息（Coil 3）",
            "草稿持久化、系统返回栈与存储空间清理",
        ),
    ),
    AboutChangelog(
        version = "v0.2.0",
        items = listOf(
            "主界面四页：聊天 / 好友群聊 / QQ空间 / 我的",
            "聊天详情、发送消息、表情与「声明与许可」",
            "通知中心、添加好友、长按会话动作页",
        ),
    ),
    AboutChangelog(
        version = "v0.1.0",
        items = listOf(
            "首个 UI 演示版：深色 / 浅色与动态色主题",
            "基础组件库 WqUi 与 DemoBackend 示例数据",
        ),
    ),
)

/** 本项目（WearQQ UI 仓库）MIT 许可全文（与仓库 LICENSE 一致）。 */
const val MIT_LICENSE_TEXT: String =
    "MIT License\n\nCopyright (c) 2026 Furry31415936\n\n" +
        "Permission is hereby granted, free of charge, to any person obtaining a copy\n" +
        "of this software and associated documentation files (the \"Software\"), to deal\n" +
        "in the Software without restriction, including without limitation the rights\n" +
        "to use, copy, modify, merge, publish, distribute, sublicense, and/or sell\n" +
        "copies of the Software, and to permit persons to whom the Software is\n" +
        "furnished to do so, subject to the following conditions:\n\n" +
        "The above copyright notice and this permission notice shall be included in all\n" +
        "copies or substantial portions of the Software.\n\n" +
        "THE SOFTWARE IS PROVIDED \"AS IS\", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR\n" +
        "IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,\n" +
        "FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE\n" +
        "AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER\n" +
        "LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,\n" +
        "OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE\n" +
        "SOFTWARE."

/** 用到的开源组件与开发库（覆盖 ui/build.gradle.kts 全部直接依赖 + 构建/测试工具 + 资源）。 */
val ABOUT_LICENSES: List<AboutLicense> = listOf(
    AboutLicense("WearQQ Nova（本项目）", "MIT · 应用界面源码（仓库 wearqq-ui）"),
    AboutLicense("Kotlin 标准库 / kotlinx.coroutines", "Apache-2.0 · 语言运行时与协程"),
    AboutLicense("Jetpack Compose", "1.14.0-alpha03 · Apache-2.0 · runtime / ui / foundation / animation"),
    AboutLicense("Compose Material3", "1.6.0-alpha03 · Apache-2.0 · androidx.compose.material3"),
    AboutLicense("Wear Compose", "1.8.0-beta01 · Apache-2.0 · compose-material3 / compose-foundation"),
    AboutLicense("Wear Compose Navigation", "1.8.0-beta01 · Apache-2.0"),
    AboutLicense("Wear Remote Interactions", "1.2.0 · Apache-2.0 · 关于页仓库栏发送到已配对手机（:demo / :shell 宿主）"),
    AboutLicense("Horologist Compose Layout", "0.7.15 · Apache-2.0"),
    AboutLicense("AndroidX Activity", "1.14.0-alpha03 · Apache-2.0 · activity-compose"),
    AboutLicense("AndroidX Core", "1.20.0 · Apache-2.0 · core"),
    AboutLicense("AndroidX Lifecycle", "2.12.0-rc01 · Apache-2.0 · lifecycle-runtime"),
    AboutLicense("Coil 3", "3.7.0 · Apache-2.0 · coil-compose / coil-gif（含 Okio）"),
    AboutLicense("Media3 ExoPlayer", "1.11.2 · Apache-2.0"),
    AboutLicense("ZXing Core", "3.6.0 · Apache-2.0"),
    AboutLicense("AndroidX 基础传递库", "Apache-2.0 · annotation / collection / tracing / savedstate 等"),
    AboutLicense("Roboto Flex", "SIL OFL 1.1 · 界面字体（RobotoFlex.ttf）"),
    AboutLicense("Material Icons (Compose)", "1.7.8 · Apache-2.0 · material-icons-core / material-icons-extended（官方图标）"),
    AboutLicense("GitHub 图标", "Simple Icons（CC0-1.0）· GitHub 标志为 GitHub, Inc. 商标"),
    AboutLicense("Android Gradle Plugin", "9.5.3 · Apache-2.0 · 构建工具"),
    AboutLicense("Gradle", "9.9.4 · Apache-2.0 · 构建工具"),
    AboutLicense("Kotlin / Compose 编译器插件", "2.5.0 · Apache-2.0 · 构建工具"),
    AboutLicense("JUnit 4", "4.13.2 · EPL-1.0 · 仅单元测试"),
)

/** ui/build.gradle.kts 直接依赖（group:artifact）→ ABOUT_LICENSES 条目名（供单测校验「全部写上」）。 */
val ABOUT_DEPENDENCY_COVERAGE: Map<String, String> = mapOf(
    "androidx.compose.runtime:runtime" to "Jetpack Compose",
    "androidx.compose.ui:ui" to "Jetpack Compose",
    "androidx.compose.foundation:foundation" to "Jetpack Compose",
    "androidx.compose.animation:animation" to "Jetpack Compose",
    "androidx.compose.material3:material3" to "Compose Material3",
    "androidx.compose.material:material-icons-core" to "Material Icons (Compose)",
    "androidx.compose.material:material-icons-extended" to "Material Icons (Compose)",
    "androidx.wear.compose:compose-material3" to "Wear Compose",
    "androidx.wear.compose:compose-foundation" to "Wear Compose",
    "androidx.wear.compose:compose-navigation" to "Wear Compose Navigation",
    "androidx.wear:wear-remote-interactions" to "Wear Remote Interactions",
    "androidx.activity:activity-compose" to "AndroidX Activity",
    "androidx.core:core" to "AndroidX Core",
    "androidx.lifecycle:lifecycle-runtime" to "AndroidX Lifecycle",
    "io.coil-kt.coil3:coil-compose" to "Coil 3",
    "io.coil-kt.coil3:coil-gif" to "Coil 3",
    "com.google.android.horologist:horologist-compose-layout" to "Horologist Compose Layout",
    "androidx.media3:media3-exoplayer" to "Media3 ExoPlayer",
    "com.google.zxing:core" to "ZXing Core",
    "junit:junit" to "JUnit 4",
)
