package rebuild.shell.ui.main.components

import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.basicMarquee
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.LocalContentColor
import androidx.wear.compose.material3.LocalTextStyle
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.main.settings.LocalWqSettings
import kotlin.math.roundToInt

/** 行副标题显示方式（全局开关「显示与缩放 → 副标题滚动」）：开启=单行横向滚动，关闭=换行。 */
enum class WqSubtitleMode { Scroll, Wrap }

/** 全局「副标题滚动」开关 → 副标题显示方式；默认（开启）走原版单行滚动。 */
fun wqSubtitleMode(scrollEnabled: Boolean): WqSubtitleMode =
    if (scrollEnabled) WqSubtitleMode.Scroll else WqSubtitleMode.Wrap

/** 副标题滚动 marquee 的 spacing：内容宽度 × 0.33333334（原版 `tr0.a(63)` / `zq6`）。 */
private val WqMarqueeSpacing: MarqueeSpacing = object : MarqueeSpacing {
    override fun Density.calculateSpacing(contentWidth: Int, containerWidth: Int): Int =
        (contentWidth * 0.33333334f).roundToInt()
}

/**
 * 应用内所有行副标题的统一渲染：
 * - 默认（全局「副标题滚动」开启）：单行横向滚动，参数对齐原版信息页副标题 `tr0.a(63)` → `rq6`/`zq6`
 *   （`iterations = 3`、`animationMode = Immediately`、初始/重复延时 1200ms、间距 = 内容宽度 1/3、速度 30dp）；
 * - 全局「副标题滚动」关闭：按组件原有的换行样式显示（最多 [wrapMaxLines] 行 + 省略号）。
 */
@Composable
fun WqSubtitleText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current,
    style: TextStyle = LocalTextStyle.current,
    wrapMaxLines: Int = 3,
) {
    if (wqSubtitleMode(LocalWqSettings.current.settings.subtitleScroll) == WqSubtitleMode.Scroll) {
        Text(
            text,
            modifier = modifier.basicMarquee(
                iterations = 3,
                animationMode = MarqueeAnimationMode.Immediately,
                repeatDelayMillis = 1200,
                initialDelayMillis = 1200,
                spacing = WqMarqueeSpacing,
                velocity = 30.dp,
            ),
            color = color,
            style = style,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
        )
    } else {
        Text(
            text,
            modifier = modifier,
            color = color,
            style = style,
            maxLines = wrapMaxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
