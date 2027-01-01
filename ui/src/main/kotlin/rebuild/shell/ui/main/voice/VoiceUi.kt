package rebuild.shell.ui.main.voice

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme

/**
 * 语音波形（原版 pf1.j / h7d.m）：竖条宽 3dp、圆角；每根高度 = baseHeight + level × heightRange。
 * 不足 barCount 根时由调用方先经 [voiceWaveBars] 补齐（前置 0.08）。
 * level ≤ 0.1 的「弱」竖条用 [weakAlpha] 透明度（原版 0.24）。
 */
@Composable
fun WqVoiceWave(
    levels: List<Float>,
    color: Color,
    modifier: Modifier = Modifier,
    barCount: Int = WQ_VOICE_BARS,
    barWidth: Dp = 3.dp,
    spacing: Dp = 3.dp,
    baseHeight: Dp = 6.dp,
    heightRange: Dp = 30.dp,
    rowHeight: Dp? = 42.dp,
    weakAlpha: Float = 0.24f,
) {
    val bars = voiceWaveBars(levels, barCount)
    val row = if (rowHeight != null) modifier.height(rowHeight) else modifier
    Row(
        modifier = row,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
        bars.forEach { lv ->
            val v = lv.coerceIn(0f, 1f)
            val h = baseHeight + heightRange * v
            val c = if (v <= 0.1f) color.copy(alpha = weakAlpha) else color
            Box(
                Modifier.width(barWidth).height(h).clip(RoundedCornerShape(50)).background(c),
            )
        }
    }
}

/**
 * 语音页操作行按钮（原版 h7d.a / h7d.i）：高 52dp、全圆；左键高亮 primaryContainer + onPrimaryContainer，
 * 右键中性 surfaceContainerHigh + onSurface。图标 24dp，label 作无障碍描述。
 */
@Composable
fun WqVoiceActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    val cs = MaterialTheme.colorScheme
    val bg = if (highlighted) cs.primaryContainer else cs.surfaceContainerHigh
    val fg = if (highlighted) cs.onPrimaryContainer else cs.onSurface
    Box(
        modifier = modifier.height(52.dp).clip(RoundedCornerShape(50)).background(bg)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = label
                role = Role.Button
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(24.dp))
    }
}
