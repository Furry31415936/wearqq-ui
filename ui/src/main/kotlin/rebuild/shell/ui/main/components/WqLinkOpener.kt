package rebuild.shell.ui.main.components

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * 把链接发到已配对手机并打开的手机侧能力。由宿主（:demo / :shell）注入；
 * :ui 不直接依赖 Wear Remote Interactions / GMS。
 *
 * 回调必须切回主线程；true = 发送到手机成功，false = 没有可用设备/发送失败。
 */
fun interface WqLinkOpener {
    fun openOnPhone(url: String, onResult: (Boolean) -> Unit)
}

object NoopLinkOpener : WqLinkOpener {
    override fun openOnPhone(url: String, onResult: (Boolean) -> Unit) {
        onResult(false)
    }
}

val LocalWqLinkOpener = staticCompositionLocalOf<WqLinkOpener> { NoopLinkOpener }
