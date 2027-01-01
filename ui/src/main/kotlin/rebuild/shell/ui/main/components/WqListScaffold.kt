package rebuild.shell.ui.main.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.material3.ScreenScaffold

/**
 * 列表页通用官方脚手架（Wear M3 [ScreenScaffold]）：
 * - 不传 `scrollIndicator` → 使用官方默认 `{ ScrollIndicator(scrollState) }` 侧边滚动指示：
 *   滚动时在屏幕右侧（圆屏为贴合圆边的弧形轨道 + 滑块）显示当前列表位置与可见比例，
 *   停止滚动后由官方 `AnimatedIndicator` 自动淡出；列表不可滚动时不显示；不可触摸。
 *   颜色走 `ScrollIndicatorDefaults.colors()`（随浅色 / 深色 / 动态色主题），圆屏画弧、方屏画线。
 * - `contentPadding` 默认 0：列表页沿用各自 `ScalingLazyColumn(contentPadding = …)` 的既有边距，
 *   回调里的 `PaddingValues` 可忽略（不引入 ScreenScaffold 默认边距，保持既有页面坐标）。
 * - 带底部 `EdgeButton` 的页面用 [WqEdgeScaffold]（同样使用官方 `ScreenScaffold` 默认指示器）。
 */
@Composable
fun WqListScaffold(
    listState: ScalingLazyListState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.(PaddingValues) -> Unit,
) {
    ScreenScaffold(
        scrollState = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        content = content,
    )
}

/**
 * `verticalScroll` 文本页的官方脚手架（Wear M3 [ScreenScaffold] + 官方 `ScrollIndicator(ScrollState)`）：
 * 用于动态详情 / 发动态 / 声明正文等非 `ScalingLazyColumn` 的可滚动页面；
 * 同样由官方按滚动状态显示/淡出侧边指示器，页面沿用各自的 `verticalScroll(scrollState)` 与边距。
 */
@Composable
fun WqScrollScaffold(
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.(PaddingValues) -> Unit,
) {
    ScreenScaffold(
        scrollState = scrollState,
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        content = content,
    )
}
