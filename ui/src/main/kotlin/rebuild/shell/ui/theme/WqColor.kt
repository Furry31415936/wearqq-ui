package rebuild.shell.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material3.ColorScheme as WearColorScheme

/**
 * Material You 配色（**Wear** M3 ColorScheme —— 只用 Wear MaterialTheme 单一体系，不再有手机端 m3 的
 * lightColorScheme/darkColorScheme 双套）。
 *
 * 来源：Google material-color-utilities（Apache-2.0）SchemeTonalSpot，
 * seed = #4285F4（Google Blue 500），contrast = 0.0 → light / dark 静态兜底。
 * 运行时：API35+ 且系统开启表盘动态色 → Wear dynamicColorScheme(context) 覆盖（见 WearQQTheme）。
 */

internal val WqWearLightColors = WearColorScheme(
    primary = Color(0xFF445E91),
    primaryDim = Color(0xFF4E679B),
    primaryContainer = Color(0xFFD8E2FF),
    onPrimary = Color(0xFFFFFFFF),
    onPrimaryContainer = Color(0xFF2B4678),
    secondary = Color(0xFF575E71),
    secondaryDim = Color(0xFF60687B),
    secondaryContainer = Color(0xFFDBE2F9),
    onSecondary = Color(0xFFFFFFFF),
    onSecondaryContainer = Color(0xFF3F4759),
    tertiary = Color(0xFF715573),
    tertiaryDim = Color(0xFF7B5E7D),
    tertiaryContainer = Color(0xFFFBD7FC),
    onTertiary = Color(0xFFFFFFFF),
    onTertiaryContainer = Color(0xFF583E5B),
    surfaceContainerLow = Color(0xFFF3F3FA),
    surfaceContainer = Color(0xFFEDEDF4),
    surfaceContainerHigh = Color(0xFFE8E7EE),
    onSurface = Color(0xFF1A1B20),
    onSurfaceVariant = Color(0xFF44474F),
    outline = Color(0xFF74777F),
    outlineVariant = Color(0xFFC4C6D0),
    background = Color(0xFFF9F9FF),
    onBackground = Color(0xFF1A1B20),
    error = Color(0xFFBA1A1A),
    errorDim = Color(0xFFAC0C12),
    errorContainer = Color(0xFFFFDAD6),
    onError = Color(0xFFFFFFFF),
    onErrorContainer = Color(0xFF93000A),
)
internal val WqWearDarkColors = WearColorScheme(
    primary = Color(0xFFADC6FF),
    primaryDim = Color(0xFFC3D4FF),
    primaryContainer = Color(0xFF2B4678),
    onPrimary = Color(0xFF102F60),
    onPrimaryContainer = Color(0xFFD8E2FF),
    secondary = Color(0xFFBFC6DC),
    secondaryDim = Color(0xFFDBE2F9),
    secondaryContainer = Color(0xFF3F4759),
    onSecondary = Color(0xFF293041),
    onSecondaryContainer = Color(0xFFDBE2F9),
    tertiary = Color(0xFFDEBCDF),
    tertiaryDim = Color(0xFFFBD7FC),
    tertiaryContainer = Color(0xFF583E5B),
    onTertiary = Color(0xFF402843),
    onTertiaryContainer = Color(0xFFFBD7FC),
    surfaceContainerLow = Color(0xFF1A1B20),
    surfaceContainer = Color(0xFF1E1F25),
    surfaceContainerHigh = Color(0xFF282A2F),
    onSurface = Color(0xFFE2E2E9),
    onSurfaceVariant = Color(0xFFC4C6D0),
    outline = Color(0xFF8E9099),
    outlineVariant = Color(0xFF44474F),
    background = Color(0xFF111318),
    onBackground = Color(0xFFE2E2E9),
    error = Color(0xFFFFB4AB),
    errorDim = Color(0xFFFFC7C0),
    errorContainer = Color(0xFF93000A),
    onError = Color(0xFF690005),
    onErrorContainer = Color(0xFFFFDAD6),
)

