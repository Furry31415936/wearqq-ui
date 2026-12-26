package rebuild.shell.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.wear.compose.material3.Typography as WearTypography

/**
 * Roboto Flex（Google Fonts，OFL）—— Wear M3 Expressive 的字体。
 * 文件在 APK assets/fonts/RobotoFlex.ttf（来自 google/fonts ofl/robotoflex，1,787,292 B）。
 * 变量字体：同文件按 weight 注册多档（wght 轴）。
 */
@Composable
fun rememberWqTypography(): WearTypography {
    val ctx = LocalContext.current
    return remember(ctx) {
        val am = ctx.assets
        val flex = FontFamily(
            Font("fonts/RobotoFlex.ttf", am, weight = FontWeight.Normal),
            Font("fonts/RobotoFlex.ttf", am, weight = FontWeight.Medium),
            Font("fonts/RobotoFlex.ttf", am, weight = FontWeight.SemiBold),
            Font("fonts/RobotoFlex.ttf", am, weight = FontWeight.Bold),
        )
        WearTypography(defaultFontFamily = flex)
    }
}
