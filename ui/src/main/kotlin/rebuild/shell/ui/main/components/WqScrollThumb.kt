package rebuild.shell.ui.main.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.material3.MaterialTheme

/**
 * 细竖向滚动条（装饰，不可拖动）：仿参考图右侧的窄轨道 + 滑块。
 * 用 ScalingLazyListState.layoutInfo 的可见项/总项数近似滑块长度与位置；
 * 列表不可滚动（全部可见）时不显示。纯装饰，不参与触摸/无障碍。
 */
@Composable
fun WqScrollThumb(
    listState: ScalingLazyListState,
    modifier: Modifier = Modifier,
    trackHeight: Dp = 108.dp,
) {
    val cs = MaterialTheme.colorScheme
    val metrics by remember(listState) {
        derivedStateOf {
            val info = listState.layoutInfo
            val total = info.totalItemsCount
            val visible = info.visibleItemsInfo
            val first = visible.firstOrNull()?.index ?: 0
            val last = visible.lastOrNull()?.index ?: 0
            val visibleCount = (last - first + 1).coerceAtLeast(1)
            val show = total > visibleCount
            val frac = if (total > 0) (visibleCount.toFloat() / total).coerceIn(0.18f, 1f) else 1f
            val progress = if (total > visibleCount) first.toFloat() / (total - visibleCount) else 0f
            Triple(show, frac, progress)
        }
    }
    val (show, frac, progress) = metrics
    if (!show) return
    val thumbHeight = (trackHeight * frac).coerceAtLeast(18.dp)
    val maxOffset = trackHeight - thumbHeight
    Box(
        modifier.width(2.dp).height(trackHeight).clip(RoundedCornerShape(50))
            .background(cs.onSurfaceVariant.copy(alpha = 0.16f)),
    ) {
        Box(
            Modifier.offset(y = maxOffset * progress.coerceIn(0f, 1f))
                .width(2.dp).height(thumbHeight)
                .clip(RoundedCornerShape(50))
                .background(cs.onSurfaceVariant.copy(alpha = 0.6f)),
        )
    }
}
