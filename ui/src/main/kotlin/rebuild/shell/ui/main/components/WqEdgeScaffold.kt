package rebuild.shell.ui.main.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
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
import androidx.compose.ui.graphics.Color

/** EdgeButton 70dp 形状 + EdgeButton 自带 3dp×2 的上下内边距 = 组件总高 76dp。 */
val WqEdgeButtonTotalHeight: Dp = 76.dp

/** EdgeButton 的语义色调（对应原版 b5d：Primary / Secondary / Error）。 */
enum class WqEdgeTone { Primary, Secondary, Error }

/**
 * Wear Material3 官方 [EdgeButton]（原版 `mm3.a(..., 70.0f, ...)` = EdgeButtonSize.Medium，图标 32dp）。
 *
 * - 视觉由官方组件绘制（贴底的弧形大按钮、随高度变化的淡出/形变）。
 * - 出现/消失动画用 `Modifier.height` 驱动（官方文档推荐方式）：父容器高度从 0 动画到 76dp。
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
        disabledContentColor = cs.onSurfaceVariant,
    )
    val curStart by rememberUpdatedState(onHoldStart)
    val curEnd by rememberUpdatedState(onHoldEnd)

    val buttonContent: @Composable (Modifier, Boolean) -> Unit = { m, withLabel ->
        EdgeButton(
            onClick = onClick,
            modifier = m,
            buttonSize = EdgeButtonSize.Medium,
            enabled = enabled,
            colors = colors,
        ) {
            Icon(
                icon,
                contentDescription = if (withLabel) contentDescription else null,
                modifier = Modifier.size(EdgeButtonDefaults.MediumIconSize),
            )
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
 * 原版 r7a 的「贴底 EdgeButton + ScalingLazyColumn」脚手架：
 * 内容滚动到末尾（或不足一屏）时底部弧形大按钮展开出现；未到末尾时收起（高度动画 0↔76dp）。
 * 内容底部随按钮高度让位；保留右下装饰滚动条。
 *
 * 默认内容边距 = 屏宽 5.2% / 屏高 10%（约 12dp / 23dp）与底部 16dp（原版 r7a 默认）。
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
    content: ScalingLazyListScope.() -> Unit,
) {
    val cfg = LocalConfiguration.current
    val hPad = horizontalPadding ?: (cfg.screenWidthDp * 0.052f).dp
    val tPad = topPadding ?: (cfg.screenHeightDp * 0.10f).dp
    val bPad = bottomPadding ?: 16.dp

    val hasEdge = edge != null
    // 原版 r7a 行为：内容底部始终预留按钮高度；最后一项进入视口（滚到末尾/内容不足一屏）时按钮展开，
    // 离末尾后收起。用「最后一项是否可见」判定（不依赖 ScalingLazyColumn 缩放后的 offset 坐标系）。
    val showEdge by remember(listState, hasEdge) {
        derivedStateOf {
            if (!hasEdge) return@derivedStateOf false
            val li = listState.layoutInfo
            li.totalItemsCount > 0 && li.visibleItemsInfo.lastOrNull()?.index == li.totalItemsCount - 1
        }
    }
    val edgeHeight by animateDpAsState(
        targetValue = if (showEdge) WqEdgeButtonTotalHeight else 0.dp,
        animationSpec = tween(durationMillis = 250),
        label = "wq_edge_button_height",
    )

    Box(modifier.fillMaxSize()) {
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = hPad,
                end = hPad,
                top = tPad,
                // 有 Edge 按钮时始终预留按钮高度 + 8dp 间隙（原版把按钮固有高度加进内容底部让位）。
                bottom = bPad + if (hasEdge) WqEdgeButtonTotalHeight + 8.dp else 0.dp,
            ),
            verticalArrangement = verticalArrangement,
            autoCentering = null,
        ) {
            content()
        }
        if (scrollThumb) {
            WqScrollThumb(listState, Modifier.align(Alignment.CenterEnd).padding(end = 3.dp))
        }
        if (edge != null) {
            Box(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .height(edgeHeight).clipToBounds(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                edge()
            }
        }
    }
}
