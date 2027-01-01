package rebuild.shell.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import rebuild.shell.ui.WearQQApp
import rebuild.shell.ui.main.demo.DemoBackend
import rebuild.shell.ui.theme.WearQQTheme

/**
 * 演示入口：WearQQTheme + WearQQApp，使用纯本地合成数据（DemoBackend），直接进主界面。
 * 真实接入时把 DemoBackend 换成自己的 WqBackend 实现即可（见 README 的「接入自己的后端」）。
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WearQQTheme {
                WearQQApp(
                    backend = DemoBackend,
                    startInMain = true,
                    linkOpener = WearRemoteLinkOpener(applicationContext),
                )
            }
        }
    }
}
