package rebuild.shell.ui.login

/**
 * 原版 LoginPage 的「登录前」7 个状态，ordinal 顺序与原版枚举一致（用于 AnimatedContent 过渡方向）。
 * 原版 LoginPage：Welcome, StutterNotice, ScreenFit, Privacy, NonCommercial, Disclaimer, Qr,
 *                Status, Confirm, Error, ErrorDetail, AccountSwitch
 * （后 5 个属于登录后的状态，本轮不做。）
 */
enum class PreLoginPage {
    Welcome,
    StutterNotice,
    ScreenFit,
    Privacy,
    NonCommercial,
    Disclaimer,
    Qr,
}

/** 原版 o6a ScreenShape { Auto("自动检测"), Round("圆形屏幕"), Square("方形屏幕") }。 */
enum class ScreenShape(val label: String) {
    Auto("自动检测"),
    Round("圆形屏幕"),
    Square("方形屏幕"),
}

/** 原版 onBackPressed 的返回链（v.java 的 b 回调 switch）：Welcome 无操作。 */
fun PreLoginPage.backTarget(): PreLoginPage? = when (this) {
    PreLoginPage.Welcome -> null
    PreLoginPage.StutterNotice -> PreLoginPage.Welcome
    PreLoginPage.ScreenFit -> PreLoginPage.StutterNotice
    PreLoginPage.Privacy -> PreLoginPage.ScreenFit
    PreLoginPage.NonCommercial -> PreLoginPage.Privacy
    PreLoginPage.Disclaimer -> PreLoginPage.NonCommercial
    PreLoginPage.Qr -> PreLoginPage.Disclaimer
}
