package rebuild.shell.ui.main.components

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.ScalingLazyListScope
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonDefaults
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.onehandedgesture.LocalOneHandedGestureEnabled
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureAction
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureClickIndicator
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureClickIndicatorState
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureDefaults
import androidx.wear.compose.material3.onehandedgesture.OneHandedGesturePriority
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureScrollIndicator
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureScrollIndicatorState
import androidx.wear.compose.material3.onehandedgesture.oneHandedGesture
import androidx.wear.compose.material3.onehandedgesture.rememberOneHandedGestureConfiguration
import kotlinx.coroutines.launch
import rebuild.shell.ui.icons.WqIcons

/** EdgeButton 的语义色调（对应原版 b5d：Primary / Secondary / Error）。 */
enum class WqEdgeTone { Primary, PrimaryContainer, Secondary, Error }

/**
 * Wear OS 7 单手手势的整屏开关（官方 `LocalOneHandedGestureEnabled` 的薄封装）。
 * Pager 邻页、AnimatedContent 的退出页、被全屏 overlay 盖住的背景页传 false，
 * 保证同一时刻只有当前可见屏幕注册 Primary 手势；不支持的设备由官方库自动 no-op。
 */
@Composable
fun WqOneHandedEnabled(enabled: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalOneHandedGestureEnabled provides enabled) { content() }
}

/**
 * 列表底部“回到顶部”边缘按钮（官方 [EdgeButton]）：向上箭头，点击滚回列表第一项。
 * 由 [WqEdgeScaffold] 作为默认 `edge` 放入官方 `ScreenScaffold.edgeButton` 槽，
 * 官方在列表滚到末尾时展开、离开末尾时收起；按钮上拖动仍可滚动列表。
 */
@Composable
fun WqScrollToTopEdgeButton(listState: ScalingLazyListState) {
    val scope = rememberCoroutineScope()
    WqEdgeButton(
        icon = WqIcons.KeyboardArrowUp,
        contentDescription = "回到顶部",
        onClick = { scope.launch { listState.scrollToItem(0, 0) } },
        size = EdgeButtonSize.Small,
    )
}

/**
 * Wear Material3 官方 [EdgeButton]（原版 `mm3.a` 即官方 EdgeButton）。
 *
 * - 视觉与尺寸由官方组件绘制（`EdgeButtonSize` 决定形状/高度；默认 Medium=70dp）。
 * - [label] 为空 = 原版 `v.e` 的 icon-only 形态（图标按尺寸 24/32/32/36dp）；
 *   [label] 非空 = 原版带文案的形态（24dp 图标 + 文案，Medium=70dp；如「下一步 / 等待 N 秒 / 已了解」）。
 * - [holdGesture] = 原版「按住录音 / 松开完成 / 按住重录」：按下立即回调 [onHoldStart]，
 *   抬手（或被取消）回调 [onHoldEnd]；此时 [onClick] 用作无障碍读屏的「点击」切换入口。
 * - [oneHandedPrimary] = 把 Wear OS 7 的单手“主要操作”绑定到该按钮的点击（Primary + Clickable）。
 *   外层列表用 Primary + Scrollable 时，系统会先滚动到按钮可见再触发点击（官方优先级机制）。
 *   按住型按钮不注册（长按语义不等同于点击）。
 */
@Composable
fun WqEdgeButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tone: WqEdgeTone = WqEdgeTone.Primary,
    size: EdgeButtonSize = EdgeButtonSize.Medium,
    /** 覆盖禁用态容器/前景色（默认沿用 v.e 的 surfaceContainerHigh / outline）。 */
    disabledContainerColor: Color? = null,
    disabledContentColor: Color? = null,
    label: String? = null,
    holdGesture: Boolean = false,
    onHoldStart: () -> Unit = {},
    onHoldEnd: () -> Unit = {},
    oneHandedPrimary: Boolean = false,
    oneHandedGestureId: String? = null,
) {
    val cs = MaterialTheme.colorScheme
    val container = when (tone) {
        WqEdgeTone.Primary -> cs.primary
        WqEdgeTone.PrimaryContainer -> cs.primaryContainer
        WqEdgeTone.Secondary -> cs.secondaryContainer
        WqEdgeTone.Error -> cs.errorContainer
    }
    val contentColor = when (tone) {
        WqEdgeTone.Primary -> cs.onPrimary
        WqEdgeTone.PrimaryContainer -> cs.onPrimaryContainer
        WqEdgeTone.Secondary -> cs.onSecondaryContainer
        WqEdgeTone.Error -> cs.onErrorContainer
    }
    val colors = ButtonDefaults.buttonColors(
        containerColor = container,
        contentColor = contentColor,
        disabledContainerColor = disabledContainerColor ?: cs.surfaceContainerHigh,
        // 原版 v.e 禁用态前景色 = x12.u = outline。
        disabledContentColor = disabledContentColor ?: cs.outline,
    )
    // 原版 v.e 的图标尺寸：icon-only 时 46→24dp、56/70→32dp、96→36dp；带文案时 24dp。
    val iconSize: Dp = when {
        label != null -> 24.dp
        size == EdgeButtonSize.ExtraSmall -> 24.dp
        size == EdgeButtonSize.Small -> 32.dp
        size == EdgeButtonSize.Large -> 36.dp
        else -> EdgeButtonDefaults.MediumIconSize
    }
    val curStart by rememberUpdatedState(onHoldStart)
    val curEnd by rememberUpdatedState(onHoldEnd)
    val useOneHanded = oneHandedPrimary && enabled && !holdGesture
    val interactionSource = remember { MutableInteractionSource() }
    val clickIndicatorState = remember { OneHandedGestureClickIndicatorState() }
    val scope = rememberCoroutineScope()
    val gestureConfig = rememberOneHandedGestureConfiguration(
        action = OneHandedGestureAction.Primary,
        gestureId = oneHandedGestureId ?: "wq_primary_click",
        priority = OneHandedGesturePriority.Clickable,
    )
    val gestureModifier = if (useOneHanded) {
        Modifier.oneHandedGesture(
            gestureConfiguration = gestureConfig,
            onGestureLabel = label ?: contentDescription,
            interactionSource = interactionSource,
            onGestureAvailable = {
                scope.launch { clickIndicatorState.showIndicator() }
            },
            onGesture = { if (enabled) onClick() },
        )
    } else {
        Modifier
    }

    val buttonContent: @Composable (Modifier, Boolean) -> Unit = { m, withContent ->
        EdgeButton(
            onClick = onClick,
            modifier = m,
            buttonSize = size,
            enabled = enabled,
            colors = colors,
            interactionSource = interactionSource,
        ) {
            if (useOneHanded) {
                // 官方点击指示器包裹按钮内容；内部用 Row 保持「图标 + 文案」排版。
                OneHandedGestureClickIndicator(
                    gestureConfiguration = gestureConfig,
                    state = clickIndicatorState,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            icon,
                            contentDescription = if (withContent) contentDescription else null,
                            modifier = Modifier.size(iconSize),
                        )
                        if (withContent && label != null) {
                            Spacer(Modifier.width(8.dp))
                            Text(label, maxLines = 1)
                        }
                    }
                }
            } else {
                Icon(
                    icon,
                    contentDescription = if (withContent) contentDescription else null,
                    modifier = Modifier.size(iconSize),
                )
                if (withContent && label != null) {
                    Spacer(Modifier.width(8.dp))
                    Text(label, maxLines = 1)
                }
            }
        }
    }

    if (holdGesture) {
        // 父层在 Initial 阶段消费按下/移动/抬起，避免内层 EdgeButton 的 clickable 抢走手势；
        // 读屏的点击动作仍由 EdgeButton 的 onClick 承载（由调用方实现为开始/结束切换）。
        Box(
            modifier = modifier.fillMaxWidth().pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    down.consume()
                    curStart()
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) {
                            change?.consume()
                            break
                        }
                        change.consume()
                    }
                    curEnd()
                }
            },
        ) {
            buttonContent(
                Modifier.fillMaxWidth().semantics { this.contentDescription = contentDescription },
                false,
            )
        }
    } else {
        buttonContent(modifier.fillMaxWidth().then(gestureModifier), true)
    }
}

/**
 * 官方 Wear M3 [ScreenScaffold] + [ScalingLazyColumn] 的列表脚手架（原版 `r7a` = 官方 ScreenScaffold）：
 * [edge] 放进 `ScreenScaffold.edgeButton` 槽，由官方按「列表下方剩余空间」缩放/淡入/展开，
 * 内容通过 scaffold 给出的 `PaddingValues` 给按钮让位（不再手写高度显隐与固定预留）。
 * 默认 [edge] = [WqScrollToTopEdgeButton]（向上箭头回到顶部）；传 `edge = null` 可明确关闭。
 *
 * Wear OS 7 单手手势：列表注册官方 `Primary + Scrollable`（`OneHandedGestureDefaults.scrollDown`），
 * 滚动指示器换成官方 `OneHandedGestureScrollIndicator`（同时也是普通滚动指示器）。
 *
 * 默认内容边距 = 屏宽 5.2% / 屏高 10% / 底 16dp（原版 r7a 默认）。
 */
@Composable
fun WqEdgeScaffold(
    listState: ScalingLazyListState,
    modifier: Modifier = Modifier,
    edge: (@Composable () -> Unit)? = { WqScrollToTopEdgeButton(listState) },
    horizontalPadding: Dp? = null,
    topPadding: Dp? = null,
    bottomPadding: Dp? = null,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(8.dp),
    edgeButtonSpacing: Dp = 8.dp,
    /** 边缘按钮是否处于“列表末尾可见”状态（主界面 Pager 据此隐藏底部页点，避免与 EdgeButton 重叠）。 */
    onEdgeVisibilityChanged: ((Boolean) -> Unit)? = null,
    content: ScalingLazyListScope.() -> Unit,
) {
    val cfg = LocalConfiguration.current
    val hPad = horizontalPadding ?: (cfg.screenWidthDp * 0.052f).dp
    val tPad = topPadding ?: (cfg.screenHeightDp * 0.10f).dp
    val bPad = bottomPadding ?: 16.dp
    val padding = PaddingValues(start = hPad, end = hPad, top = tPad, bottom = bPad)
    val overscroll = rememberOverscrollEffect()
    val scope = rememberCoroutineScope()
    val gestureConfig = rememberOneHandedGestureConfiguration(
        action = OneHandedGestureAction.Primary,
        gestureId = "wq_list_scroll",
        priority = OneHandedGesturePriority.Scrollable,
    )
    val indicatorState = remember { OneHandedGestureScrollIndicatorState() }
    val edgeVisible by remember(listState) {
        derivedStateOf { edge != null && !listState.canScrollForward }
    }
    LaunchedEffect(edgeVisible, onEdgeVisibilityChanged) {
        onEdgeVisibilityChanged?.invoke(edgeVisible)
    }
    val listModifier = Modifier.fillMaxSize().oneHandedGesture(
        gestureConfiguration = gestureConfig,
        onGestureLabel = "向下滚动列表",
        onGestureAvailable = { scope.launch { indicatorState.showIndicator() } },
        onGesture = { OneHandedGestureDefaults.scrollDown(listState) },
    )
    val indicator: @Composable BoxScope.() -> Unit = {
        OneHandedGestureScrollIndicator(
            gestureConfiguration = gestureConfig,
            indicatorState = indicatorState,
            scrollState = listState,
        )
    }

    if (edge != null) {
        ScreenScaffold(
            scrollState = listState,
            edgeButton = {
                // 官方 sample 做法：在 EdgeButton 上挂 scrollable，从按钮上拖动也能滚动列表。
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scrollable(
                            state = listState,
                            orientation = Orientation.Vertical,
                            reverseDirection = true,
                            overscrollEffect = overscroll,
                        ),
                ) {
                    edge()
                }
            },
            modifier = modifier,
            contentPadding = padding,
            scrollIndicator = indicator,
            edgeButtonSpacing = edgeButtonSpacing,
            overscrollEffect = overscroll,
        ) { innerPadding ->
            WqEdgeScaffoldBody(listState, innerPadding, verticalArrangement, listModifier, content)
        }
    } else {
        ScreenScaffold(
            scrollState = listState,
            modifier = modifier,
            contentPadding = padding,
            scrollIndicator = indicator,
            overscrollEffect = overscroll,
        ) { innerPadding ->
            WqEdgeScaffoldBody(listState, innerPadding, verticalArrangement, listModifier, content)
        }
    }
}

@Composable
private fun WqEdgeScaffoldBody(
    listState: ScalingLazyListState,
    contentPadding: PaddingValues,
    verticalArrangement: Arrangement.Vertical,
    listModifier: Modifier,
    content: ScalingLazyListScope.() -> Unit,
) {
    ScalingLazyColumn(
        state = listState,
        modifier = listModifier,
        contentPadding = contentPadding,
        verticalArrangement = verticalArrangement,
        autoCentering = null,
    ) {
        content()
    }
}
