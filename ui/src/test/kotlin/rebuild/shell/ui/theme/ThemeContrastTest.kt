package rebuild.shell.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import rebuild.shell.ui.main.settings.AccentPresetColors
import rebuild.shell.ui.main.settings.parseWqHexColor

/**
 * 主题对比度：浅色模式下自定义/预设强调色作为前景（primary 文字/图标）时，
 * 必须与浅色表面（背景、各级 surfaceContainer）保持 ≥4.5:1；onPrimary 与 primary 也需 ≥4.5:1。
 * 深色模式保持 seed 本身不变（原有行为）。
 */
class ThemeContrastTest {

    private fun colorOf(hex: String): Color = Color(parseWqHexColor(hex)!!)

    @Test
    fun presetAccentsMeetContrastInLightTheme() {
        val base = WqWearLightColors
        val surfaces = listOf(
            base.background,
            base.surfaceContainerLow,
            base.surfaceContainer,
            base.surfaceContainerHigh,
        )
        for (hex in AccentPresetColors) {
            val scheme = deriveWqScheme(base, colorOf(hex))
            for (s in surfaces) {
                val c = wqContrastRatio(scheme.primary, s)
                assertTrue("$hex primary contrast vs surface = $c", c >= 4.5f)
            }
            assertTrue("$hex onPrimary contrast", wqContrastRatio(scheme.onPrimary, scheme.primary) >= 4.5f)
        }
    }

    @Test
    fun veryLightCustomAccentIsDarkenedInLightTheme() {
        val scheme = deriveWqScheme(WqWearLightColors, Color(0xFFFFFF00.toInt()))
        assertTrue(wqContrastRatio(scheme.primary, scheme.background) >= 4.5f)
        assertTrue(wqContrastRatio(scheme.primary, scheme.surfaceContainerLow) >= 4.5f)
        assertTrue(wqContrastRatio(scheme.onPrimary, scheme.primary) >= 4.5f)
    }

    @Test
    fun darkThemeKeepsAccentSeedUnchanged() {
        for (hex in AccentPresetColors) {
            val seed = colorOf(hex)
            val scheme = deriveWqScheme(WqWearDarkColors, seed)
            assertEquals(seed, scheme.primary)
        }
    }
}
