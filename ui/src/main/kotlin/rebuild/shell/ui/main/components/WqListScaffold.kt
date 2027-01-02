package rebuild.shell.ui.main.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureAction
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureDefaults
import androidx.wear.compose.material3.onehandedgesture.OneHandedGesturePriority
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureScrollIndicator
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureScrollIndicatorState
import androidx.wear.compose.material3.onehandedgesture.oneHandedGesture
import androidx.wear.compose.material3.onehandedgesture.rememberOneHandedGestureConfiguration
import kotlinx.coroutines.launch
import kotlin.math.sqrt

/**
 * 列表页通用官方脚手架（Wear M3 [ScreenScaffold]）：
 * - 不传 `scrollIndicator` → 使用官方默认 `{ ScrollIndicator(scrollState) }` 侧边滚动指示：
 *   滚动时在屏幕右侧（圆屏为贴合圆边的弧形轨道 + 滑块）显示当前列表位置与可见比例，
 *   停止滚动后由官方 `AnimatedIndicator` 自动淡出；列表不可滚动时不显示；不可触摸。
 *   颜色走 `ScrollIndicatorDefaults.colors()`（随浅色 / 深色 / 动态色主题），圆屏画弧、方屏画线。
 * - `contentPadding` 默认 0：列表页沿用各自 `ScalingLazyColumn(contentPadding = …)` 的既有边距，
 *   回调里的 `PaddingValues` 可忽略（不引入 ScreenScaffold 默认边距，保持既有页面坐标）。
 * - 带底部 `EdgeButton` 的页面用 [WqEdgeScaffold]（同样使用官方 `ScreenScaffold` 默认指示器）。
 * - 与 [WqEdgeScaffold] 相同，列表注册 Wear OS 7 单手手势（Primary + Scrollable →
 *   `scrollDown`），滚动指示器换成官方 `OneHandedGestureScrollIndicator`；是否生效由外层
 *   `WqOneHandedEnabled` 门控，因此聊天页（无 EdgeButton）也有单手捏合滚动。
 */
@Composable
fun WqListScaffold(
    listState: ScalingLazyListState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.(PaddingValues) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val gestureConfig = rememberOneHandedGestureConfiguration(
        action = OneHandedGestureAction.Primary,
        gestureId = "wq_list_scroll",
        priority = OneHandedGesturePriority.Scrollable,
    )
    val indicatorState = remember { OneHandedGestureScrollIndicatorState() }
    val gestureModifier = Modifier.oneHandedGesture(
        gestureConfiguration = gestureConfig,
        onGestureLabel = "向下滚动列表",
        onGestureAvailable = { scope.launch { indicatorState.showIndicator() } },
        onGesture = { OneHandedGestureDefaults.scrollDown(listState) },
    )
    ScreenScaffold(
        scrollState = listState,
        modifier = modifier.fillMaxSize().then(gestureModifier),
        contentPadding = contentPadding,
        scrollIndicator = {
            OneHandedGestureScrollIndicator(
                gestureConfiguration = gestureConfig,
                indicatorState = indicatorState,
                scrollState = listState,
            )
        },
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

/**
 * 原版 `r7a`（`ScreenScaffold` 封装）默认水平内容边距：屏宽 5.2%。
 * 原版主界面四页、聊天页、设置/存储页等全部使用该值（没有 20dp/10dp 的自定义水平边距）。
 */
fun wqScreenHorizontalPaddingDp(screenWidthDp: Int): Float = screenWidthDp * 5.2f / 100f

/** 原版 5.2% 屏宽水平内容边距（本机 228dp 屏 ≈ 11.86dp/侧）。 */
@Composable
fun wqScreenHorizontalPadding(): Dp =
    wqScreenHorizontalPaddingDp(LocalConfiguration.current.screenWidthDp).dp

/**
 * 内容起始 x = [contentStartDp] 时，圆屏上弧在该 x 处对应的最小顶部安全距离（dp）。
 * 以圆半径 R：dy = R - sqrt(R² - (R - x)²)；再取原版 10% 屏高基线，方屏直接回退基线。
 * 例：228dp 圆屏、x≈15.86dp → ≈56dp（避免左对齐的聊天发送者名进入圆屏上弧）。
 */
fun wqRoundTopSafeInsetDp(
    screenWidthDp: Float,
    screenHeightDp: Float,
    contentStartDp: Float,
    round: Boolean,
): Float {
    val baseline = screenHeightDp * 0.10f
    if (!round || screenWidthDp <= 0f) return baseline
    val r = screenWidthDp / 2f
    val x = contentStartDp.coerceIn(0f, r)
    val dx = r - x
    val inside = (r * r - dx * dx).coerceAtLeast(0f)
    val dy = r - sqrt(inside)
    return maxOf(baseline, dy)
}

/** 聊天页列表顶部的圆屏安全内边距（消息起始位置 + 4dp 发送者名内边距），作为列表 contentPadding 的初始顶部留白。 */
@Composable
fun wqChatTopSafeInset(): Dp {
    val cfg = LocalConfiguration.current
    val contentStart = wqScreenHorizontalPaddingDp(cfg.screenWidthDp) + 4f
    return wqRoundTopSafeInsetDp(
        screenWidthDp = cfg.screenWidthDp.toFloat(),
        screenHeightDp = cfg.screenHeightDp.toFloat(),
        contentStartDp = contentStart,
        round = cfg.isScreenRound,
    ).dp
}

/** 456 圆屏顶部对齐列表的垂直安全边距。 */
val WqRoundBottomPadding = 24.dp

/** 首项是顶部小胶囊、标题在第二项时使用的顶部留白。 */
// 官方 CompactButton 的触摸目标比原自绘胶囊高（32dp 可见 + 8dp tap padding），
// 这里相应减小顶部留白，避免把标题/首行挤出屏幕。
val WqRoundTopWithCapsule = 24.dp

/** 标题是第一项（左对齐页头）时使用的顶部留白。 */
val WqRoundTopHeaderFirst = 70.dp

/**
 * 主列表/聊天页使用的可保存状态，但在首次组合时强制回到顶部。
 *
 * Wear 的 ScalingLazyColumn 只保存 `centerItemIndex/centerItemScrollOffset`；进程重建或
 * 页面切换后若恢复一个非零 offset，顶部页头会被压进圆屏左上弧并被裁掉（此前约 39px 的
 * 一次性偏移即由此产生）。旧实现只在 `centerItemIndex != 0` 时重置，`autoCentering=null`
 * 时会漏掉恢复出的偏移；这里对每个新状态无条件归零一次（运行中正常滚动不受影响）。
 */
@Composable
fun rememberWqRoundScalingListState(): ScalingLazyListState {
    val state = rememberScalingLazyListState(initialCenterItemIndex = 0)
    LaunchedEffect(state) {
        state.scrollToItem(0, 0)
    }
    return state
}
