package rebuild.shell.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Density
import androidx.wear.compose.material3.MaterialTheme
import rebuild.shell.ui.backend.NoopBackend
import rebuild.shell.ui.backend.WqBackend
import rebuild.shell.ui.login.LoginFlowScreen
import rebuild.shell.ui.main.MainScreen
import rebuild.shell.ui.main.components.LocalWqToast
import rebuild.shell.ui.main.components.WqRoundToastHost
import rebuild.shell.ui.main.components.rememberWqToastState
import rebuild.shell.ui.main.settings.LocalWqSettings
import rebuild.shell.ui.main.settings.parseWqHexColor
import rebuild.shell.ui.main.settings.rememberWqSettingsState
import rebuild.shell.ui.theme.setWqThemeColorOverride
import rebuild.shell.ui.theme.setWqDarkModeOverride

/**
 * 声明类型枚举（标题 + 原包 raw 名）：
 * 登录前的「非商业化声明 / 免责声明」与旧 M1-A 声明阅读器共用；CnWearOverlay 留给以后设置页。
 * （正文现在从 APK assets/wq/<rawName>.txt 读 —— 独立 UI 包/整合包通用）
 */
enum class StatementKind(val title: String, val rawName: String) {
    NonCommercial("非商业化声明", "non_commercial_statement"),
    Disclaimer("免责声明", "disclaimer"),
    CnWearOverlay("CN Wear Overlay 许可", "cnwearoverlay_license"),
}

/** UI 树里可取的 WqBackend（独立 UI 包 = DemoBackend；整合包 = EngineBackend）。 */
val LocalWqBackend = staticCompositionLocalOf<WqBackend> { NoopBackend }

private enum class AppStage { Login, Main }

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * 应用根：
 * - Login：M1-B-1 的登录前引导流程（QR 占位页的「进入主界面（演示）」→ Main）。
 * - Main：M2-1 的主界面四页（聊天 / 好友群聊 / QQ空间 / 我的）+ 一层详情；「我的 → 退出登录」回 Login。
 * startInMain：独立 UI dev 包启动直接进主界面（无内核登录）；整合包从 Login 开始。
 */
@Composable
fun WearQQApp(backend: WqBackend = NoopBackend, startInMain: Boolean = false) {
    val toast = rememberWqToastState()
    val settingsState = rememberWqSettingsState()
    val settings = settingsState.settings
    val context = LocalContext.current
    val baseDensity = LocalDensity.current
    val baseHaptics = LocalHapticFeedback.current

    // 「外观主题 → 应用自定义颜色」：把持久化的 hex 同步给 WearQQTheme（全局覆盖 primary/secondary 族）。
    SideEffect {
        setWqThemeColorOverride(settings.themeColorHex?.let { parseWqHexColor(it) })
        // 「外观主题 → 深色模式」：把持久化的显式深浅同步给 WearQQTheme（null=跟随系统）。
        setWqDarkModeOverride(settings.darkModeOverride)
    }

    // 「通用设置 → 保持屏幕常亮」：给 Activity 窗口加/清 FLAG_KEEP_SCREEN_ON。
    DisposableEffect(settings.keepScreenAwake) {
        val activity = context.findActivity()
        if (activity != null) {
            if (settings.keepScreenAwake) {
                activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
        onDispose {
            if (settings.keepScreenAwake) {
                activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    // 「通用设置 → 长按触感反馈」：关闭时让整棵树的 LocalHapticFeedback 变成 no-op。
    val gatedHaptics = remember(baseHaptics) {
        object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                if (settingsState.settings.hapticFeedback) {
                    baseHaptics.performHapticFeedback(hapticFeedbackType)
                }
            }
        }
    }

    // 「显示与缩放 → UI 大小缩放」：整棵树按 uiScale 覆盖 Density。
    val scale = settings.uiScale.coerceIn(0.5f, 2.0f)
    val scaledDensity = remember(baseDensity, scale) {
        Density(baseDensity.density * scale, baseDensity.fontScale)
    }

    CompositionLocalProvider(
        LocalWqBackend provides backend,
        LocalWqToast provides toast,
        LocalWqSettings provides settingsState,
        LocalHapticFeedback provides gatedHaptics,
        LocalDensity provides scaledDensity,
    ) {
        var stage by remember { mutableStateOf(if (startInMain) AppStage.Main else AppStage.Login) }
        // 根容器铺主题 background（深色主题下不能露系统白窗口底）。
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            when (stage) {
                AppStage.Login -> LoginFlowScreen(onEnterMain = { stage = AppStage.Main })
                AppStage.Main -> MainScreen(backend = backend, onLogout = { stage = AppStage.Login })
            }
            // 全局 RoundToast（原版 kx9.a）：任何页面 show() 都从根 Box 最上层绘制，不拦截触摸。
            WqRoundToastHost(toast)
            // 「通用设置 → 屏蔽返回键」：压过所有内层 BackHandler（组合顺序在内容之后 = 优先级最高）。
            BackHandler(enabled = settings.blockBackButton) { }
        }
    }
}
