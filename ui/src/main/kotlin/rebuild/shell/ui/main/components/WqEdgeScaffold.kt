package rebuild.shell.ui.main.components

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

/** EdgeButton 的语义色调（对应原版 b5d：Primary / Secondary / Error）。 */
enum class WqEdgeTone { Primary, Secondary, Error }

/**
 * Wear Material3 官方 [EdgeButton]（原版 `mm3.a` 即官方 EdgeButton）。
 *
 * - 视觉与尺寸由官方组件绘制（`EdgeButtonSize` 决定形状/高度；默认 Medium=70dp）。
 * - [label] 为空 = 原版 `v.e` 的 icon-only 形态（图标按尺寸 24/32/32/36dp）；
 *   [label] 非空 = 原版带文案的形态（24dp 图标 + 文案，Medium=70dp；如「下一步 / 等待 N 秒 / 已了解」）。
 * - [holdGesture] = 原版「按住录音 / 松开完成 / 按住重录」：按下立即回调 [onHoldStart]，
 *   抬手（或被取消）回调 [onHoldEnd]；此时 [onClick] 用作无障碍读屏的「点击」切换入口。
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
    label: String? = null,
    holdGesture: Boolean = false,
    onHoldStart: () -> Unit = {},
    onHoldEnd: () -> Unit = {},
) {
    val cs = MaterialTheme.colorScheme
    val container = when (tone) {
        WqEdgeTone.Primary -> cs.primary
        WqEdgeTone.Secondary -> cs.secondaryContainer
        WqEdgeTone.Error -> cs.errorContainer
    }
    val contentColor = when (tone) {
        WqEdgeTone.Primary -> cs.onPrimary
        WqEdgeTone.Secondary -> cs.onSecondaryContainer
        WqEdgeTone.Error -> cs.onErrorContainer
    }
    val colors = ButtonDefaults.buttonColors(
        containerColor = container,
        contentColor = contentColor,
        disabledContainerColor = cs.surfaceContainerHigh,
        // 原版 v.e 禁用态前景色 = x12.u = outline。
        disabledContentColor = cs.outline,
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

    val buttonContent: @Composable (Modifier, Boolean) -> Unit = { m, withContent ->
        EdgeButton(
            onClick = onClick,
            modifier = m,
            buttonSize = size,
            enabled = enabled,
            colors = colors,
        ) {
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
        buttonContent(modifier.fillMaxWidth(), true)
    }
}

/**
 * 官方 Wear M3 [ScreenScaffold] + [ScalingLazyColumn] 的列表脚手架（原版 `r7a` = 官方 ScreenScaffold）：
 * [edge] 放进 `ScreenScaffold.edgeButton` 槽，由官方按「列表下方剩余空间」缩放/淡入/展开，
 * 内容通过 scaffold 给出的 `PaddingValues` 给按钮让位（不再手写高度显隐与固定预留）。
 * 保留右下装饰滚动条 [WqScrollThumb]。
 *
 * 默认内容边距 = 屏宽 5.2% / 屏高 10% / 底 16dp（原版 r7a 默认）。
 */
@Composable
fun WqEdgeScaffold(
    listState: ScalingLazyListState,
    modifier: Modifier = Modifier,
    edge: (@Composable () -> Unit)? = null,
    horizontalPadding: Dp? = null,
    topPadding: Dp? = null,
    bottomPadding: Dp? = null,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(8.dp),
    scrollThumb: Boolean = true,
    edgeButtonSpacing: Dp = 8.dp,
    content: ScalingLazyListScope.() -> Unit,
) {
    val cfg = LocalConfiguration.current
    val hPad = horizontalPadding ?: (cfg.screenWidthDp * 0.052f).dp
    val tPad = topPadding ?: (cfg.screenHeightDp * 0.10f).dp
    val bPad = bottomPadding ?: 16.dp
    val padding = PaddingValues(start = hPad, end = hPad, top = tPad, bottom = bPad)
    val overscroll = rememberOverscrollEffect()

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
            scrollIndicator = null,
            edgeButtonSpacing = edgeButtonSpacing,
            overscrollEffect = overscroll,
        ) { innerPadding ->
            WqEdgeScaffoldBody(listState, innerPadding, verticalArrangement, scrollThumb, content)
        }
    } else {
        ScreenScaffold(
            scrollState = listState,
            modifier = modifier,
            contentPadding = padding,
            scrollIndicator = null,
            overscrollEffect = overscroll,
        ) { innerPadding ->
            WqEdgeScaffoldBody(listState, innerPadding, verticalArrangement, scrollThumb, content)
        }
    }
}

@Composable
private fun WqEdgeScaffoldBody(
    listState: ScalingLazyListState,
    contentPadding: PaddingValues,
    verticalArrangement: Arrangement.Vertical,
    scrollThumb: Boolean,
    content: ScalingLazyListScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            verticalArrangement = verticalArrangement,
            autoCentering = null,
        ) {
            content()
        }
        if (scrollThumb) {
            WqScrollThumb(listState, Modifier.align(Alignment.CenterEnd).padding(end = 3.dp))
        }
    }
}
