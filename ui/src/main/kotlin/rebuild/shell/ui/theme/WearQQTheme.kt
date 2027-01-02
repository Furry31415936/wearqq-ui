package rebuild.shell.ui.theme

import android.util.Log
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.wear.compose.material3.ColorScheme as WearColorScheme
import androidx.wear.compose.material3.MaterialTheme as WearMaterialTheme
import androidx.wear.compose.material3.MotionScheme as WearMotionScheme
import androidx.wear.compose.material3.dynamicColorScheme

/**
 * 「外观主题 → 应用自定义颜色」全局覆盖（ARGB，null=跟随系统动态取色/默认 seed）。
 * 由设置状态在启动/变更时调用 [setWqThemeColorOverride]；旧调用方无需改签名即可生效。
 */
private var wqThemeColorOverrideState by mutableStateOf<Int?>(null)

fun setWqThemeColorOverride(argb: Int?) {
    wqThemeColorOverrideState = argb
}

/**
 * 「外观主题 → 深色模式」全局覆盖（原版没有的新增开关）：
 * null=跟随系统深浅（默认），true=强制深色，false=强制浅色。
 * 由设置状态在启动/变更时调用 [setWqDarkModeOverride]。
 */
private var wqDarkModeOverrideState by mutableStateOf<Boolean?>(null)

fun setWqDarkModeOverride(value: Boolean?) {
    wqDarkModeOverrideState = value
}

/** 在基础色板上叠加「应用自定义颜色」（ARGB）；未设置时原样返回。 */
internal fun applyWqAccentOverride(base: WearColorScheme): WearColorScheme {
    val override = wqThemeColorOverrideState
    return override?.let { deriveWqScheme(base, Color(it)) } ?: base
}

/**
 * 从自定义 seed 推导近似 Material You 色板：只重着色 primary/secondary 族，
 * surface/tertiary/error 等沿用当前基础色板（不走 material-color-utilities）。
 */
internal fun wqContrastRatio(a: Color, b: Color): Float {
    val la = a.luminance()
    val lb = b.luminance()
    val l1 = maxOf(la, lb)
    val l2 = minOf(la, lb)
    return (l1 + 0.05f) / (l2 + 0.05f)
}

/**
 * 浅色模式下把强调色压暗到与浅色表面至少 4.5:1（WCAG AA 正文对比度）：
 * 用于前景（文字/图标）的 primary 不能直接用浅色强调色；在 seed→黑 之间二分找最小压暗量。
 * 深色模式不变（浅色强调色在深色表面上本来就有足够对比）。
 */
internal fun wqEnsureReadableAccent(seed: Color, base: WearColorScheme): Color {
    val dark = base.background.luminance() < 0.5f
    if (dark) return seed
    val surfaces = listOf(
        base.background,
        base.surfaceContainerLow,
        base.surfaceContainer,
        base.surfaceContainerHigh,
    )
    var lo = 0f
    var hi = 1f
    repeat(24) {
        val mid = (lo + hi) / 2f
        val c = lerp(seed, Color.Black, mid)
        if (surfaces.all { wqContrastRatio(c, it) >= 4.5f }) hi = mid else lo = mid
    }
    return lerp(seed, Color.Black, hi)
}

/**
 * 从自定义 seed 推导近似 Material You 色板：只重着色 primary/secondary 族，
 * surface/tertiary/error 等沿用当前基础色板（不走 material-color-utilities）。
 * 浅色模式下 primary 会压暗到对浅色表面 ≥4.5:1（见 [wqEnsureReadableAccent]）；深色模式保持原色。
 */
internal fun deriveWqScheme(base: WearColorScheme, seed: Color): WearColorScheme {
    val dark = base.background.luminance() < 0.5f
    val white = Color.White
    val black = Color.Black
    val primary = if (dark) seed else wqEnsureReadableAccent(seed, base)
    val onPrimary = if (wqContrastRatio(white, primary) >= wqContrastRatio(black, primary)) white else black
    val primaryDim = if (dark) lerp(seed, white, 0.16f) else lerp(primary, white, 0.10f)
    val primaryContainer = if (dark) lerp(seed, base.surfaceContainerHigh, 0.70f) else lerp(seed, white, 0.80f)
    val onPrimaryContainer = if (dark) lerp(seed, white, 0.85f) else lerp(seed, black, 0.62f)
    val secondary = lerp(seed, Color(0xFF808080), 0.70f)
    val onSecondary = if (secondary.luminance() > 0.55f) black else white
    val secondaryDim = if (dark) lerp(secondary, white, 0.16f) else lerp(secondary, white, 0.10f)
    val secondaryContainer = if (dark) lerp(secondary, base.surfaceContainerHigh, 0.55f) else lerp(secondary, white, 0.84f)
    val onSecondaryContainer = if (dark) lerp(secondary, white, 0.85f) else lerp(secondary, black, 0.62f)
    return base.copy(
        primary = primary,
        primaryDim = primaryDim,
        primaryContainer = primaryContainer,
        onPrimary = onPrimary,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        secondaryDim = secondaryDim,
        secondaryContainer = secondaryContainer,
        onSecondary = onSecondary,
        onSecondaryContainer = onSecondaryContainer,
    )
}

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
    val systemDark = isSystemInDarkTheme()
    val darkOverride = wqDarkModeOverrideState
    val dark = darkOverride ?: systemDark
    val dynamicDark = dynamic?.background?.luminance()?.let { it < 0.5f }
    // 默认（override=null）保持原路径：动态取色优先，否则跟随系统。
    // 显式覆盖时仅在动态方案明暗与目标一致时采用动态方案，否则退回静态深/浅色板，
    // 确保「深色模式」开关强制深/浅可靠（自定义强调色仍在其后覆盖）。
    val baseScheme = when {
        darkOverride == null -> dynamic ?: if (systemDark) WqWearDarkColors else WqWearLightColors
        dynamic != null && dynamicDark == darkOverride -> dynamic
        darkOverride -> WqWearDarkColors
        else -> WqWearLightColors
    }
    val override = wqThemeColorOverrideState
    val scheme = applyWqAccentOverride(baseScheme)
    Log.i(
        "WearShell",
        "THEME dynamic=${dynamic != null} dark=$dark systemDark=$systemDark darkOverride=$darkOverride custom=${override != null}",
    )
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
 * 与主界面同一优先级——系统表盘动态取色（Monet）优先；不可用时回退深色静态色板，
 * 并同样叠加「应用自定义颜色」，让欢迎/引导页跟随莫奈取色与自定义主题。
 */
@Composable
fun WearQQLoginTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val dynamic = dynamicColorScheme(context)
    val baseScheme = dynamic ?: WqWearDarkColors
    val scheme = applyWqAccentOverride(baseScheme)
    Log.i(
        "WearShell",
        "THEME login dynamic=${dynamic != null} custom=${wqThemeColorOverrideState != null}",
    )
    val typography = rememberWqTypography()
    WearMaterialTheme(
        colorScheme = scheme,
        typography = typography,
        motionScheme = WearMotionScheme.expressive(),
        content = content,
    )
}
