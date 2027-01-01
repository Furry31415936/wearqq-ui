package rebuild.shell.ui.login

/**
 * 原版 LoginPage 登录前流程的文案（复制自 1.8.7 jadx，不新增 string 资源；例外：隐私声明按本项目实际
 * 改为「不读取 ANDROID_ID / 不上传」（见 PRIVACY_BODY 上方说明））。
 *   - 欢迎使用/卡顿声明/屏幕尺寸/隐私声明：v.java 内硬编码字符串（行号见各常量）
 *   - 非商业化声明/免责声明：ix8 枚举的标题 + 原包 raw（non_commercial_statement / disclaimer）
 */
object LoginFlowTexts {
    /** v.v → hc2.java:15 */
    const val WELCOME_TITLE = "欢迎使用"

    /** v.v line 4436（软件更名为 WearQQ Nova） */
    const val WELCOME_NEXT = "WearQQ\nNova"

    /** v.u line 4235 */
    const val STUTTER_TITLE = "卡顿声明"
    const val STUTTER_BODY = "刚安装或更新后，OPPO Watch 需要充电或重启等操作，系统才会在后台完成应用编译。\n\n" +
        "编译完成后应用才会恢复流畅，因此安装后的一段时间内，应用出现卡顿、加载慢、发热或耗电加快均属正常现象。\n\n" +
        "建议保持手表充电或重启一次，并让应用运行一段时间。"
    const val STUTTER_SECONDS = 5

    /** jc2.java:15 / o6a.java:21-25 */
    const val SCREEN_FIT_TITLE = "请选择屏幕尺寸"

    /** v.p line 3558 */
    const val PRIVACY_TITLE = "隐私声明"
    // 与原版文案的差异：原版称「仅收集 ANDROID_ID 用于后台统计」。本项目不读取 ANDROID_ID、
    // 也不发起任何网络请求，因此把该条改写为「原版说明 + 本项目不读取/不上传」。
    const val PRIVACY_BODY = "与原版手表 QQ 相比，本应用的隐私处理更加克制。\n\n" +
        "1. 收集的信息\n本应用是纯界面演示，不收集任何设备信息；原版隐私声明中提到的 ANDROID_ID 统计在本项目中不适用（本应用不读取 ANDROID_ID，也不发起任何网络请求）。\n\n" +
        "2. ANDROID_ID 的用途（原版说明）\nANDROID_ID 只是设备标识符，不包含姓名、手机号、聊天内容等个人信息，仅用于统计，不用于广告或其他商业用途。本项目不读取 ANDROID_ID。\n\n" +
        "3. 不收集敏感信息\n本应用不会收集账号密码、聊天记录、联系人、位置信息、相册、剪贴板等任何敏感信息。\n\n" +
        "4. 本地数据\n聊天记录与登录状态只保存在你的设备本地，卸载应用后即可清除；本应用不会将任何数据上传到开发者服务器。\n\n" +
        "5. 声明更新\n如隐私声明发生变更，我们会在应用内以适当方式提示。"

    /** ix8.NonCommercial / ix8.Disclaimer 的标题 + raw 名 */
    const val NON_COMMERCIAL_TITLE = "非商业化声明"
    const val NON_COMMERCIAL_RAW = "non_commercial_statement"
    const val DISCLAIMER_TITLE = "免责声明"
    const val DISCLAIMER_RAW = "disclaimer"
    const val DISCLAIMER_SECONDS = 10

    /** v.i line 2340 / QR 页 */
    const val QR_TITLE = "登录您的 QQ 账号"
    const val QR_HINT = "请使用最新版手机 QQ\n扫描二维码登录"

    /** 底部按钮文案（zu7.a：z4 ? str7 : "请等待 N 秒"；str7 = extraLabel ?: "下一步"） */
    const val ACTION_NEXT = "下一步"
    const val ACTION_ACK = "已了解"
    fun waitButton(n: Int) = "请等待 $n 秒"
    fun waitSub(n: Int) = "等待 $n 秒"
}

/**
 * 把声明正文拆成段落列表（空行分隔；\r\n 归一化）。登录前声明页的每个段落是列表里的独立 item，
 * 与原版 zu7 的正文行列表一致；最后一个段落成为「最后一项」，滚动到它可见时底部边缘按钮展开。
 */
fun statementParagraphs(body: String): List<String> =
    body.replace("\r\n", "\n").replace('\r', '\n')
        .split("\n\n")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
