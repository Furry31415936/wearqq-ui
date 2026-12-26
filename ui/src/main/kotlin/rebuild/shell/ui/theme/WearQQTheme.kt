package rebuild.shell.ui.theme

import android.util.Log
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.wear.compose.material3.MaterialTheme as WearMaterialTheme
import androidx.wear.compose.material3.MotionScheme as WearMotionScheme
import androidx.wear.compose.material3.dynamicColorScheme

/**
 * Material You 主题 —— 只用 **Wear MaterialTheme 单一体系**（不再混用手机端 androidx.compose.material3）。
 *
 * 颜色优先级：
 *  1) Wear 官方动态取色 dynamicColorScheme(context)：仅 Android 15+ (API 35) 且系统
 *     `dynamic_color_theme_enabled=1` 时返回（颜色来自表盘 system_* 深色色板）；否则 null。
 *  2) null → 跟随系统深浅：isSystemInDarkTheme() → WqWearDarkColors / WqWearLightColors（MCU seed #4285F4）。
 * 字体 Roboto Flex + Wear typography（默认字号槽位，组件内不再写死 sp）；动效 Wear MotionScheme.expressive()。
 */
@Composable
fun WearQQTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    // API35- / 未开启表盘动态色 → null（内部已判 SDK 与 Settings.Global）。
    val dynamic = dynamicColorScheme(context)
    val dark = isSystemInDarkTheme()
    val scheme = dynamic ?: if (dark) WqWearDarkColors else WqWearLightColors
    Log.i("WearShell", "THEME dynamic=${dynamic != null} dark=$dark")
    val typography = rememberWqTypography()
    WearMaterialTheme(
        colorScheme = scheme,
        typography = typography,
        motionScheme = WearMotionScheme.expressive(),
        content = content,
    )
}

/**
 * 登录前引导流程（原版 LoginPage 深色界面）的 Material You 主题：
 * 同一套 seed 生成的 dark ColorScheme（M3 新版的 dark 配色）。
 */
@Composable
fun WearQQLoginTheme(content: @Composable () -> Unit) {
    val typography = rememberWqTypography()
    WearMaterialTheme(
        colorScheme = WqWearDarkColors,
        typography = typography,
        motionScheme = WearMotionScheme.expressive(),
        content = content,
    )
}
