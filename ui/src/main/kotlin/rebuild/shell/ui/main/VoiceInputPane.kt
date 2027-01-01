package rebuild.shell.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import kotlinx.coroutines.delay
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.LocalWqToast
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.components.WqScrollThumb
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sin

/** 一次「录音」（演示）：按住时长 + 合成音量采样（0..1），不做真实录音/权限。 */
data class WqVoiceCapture(val durationMs: Long, val levels: List<Float>)

/** 语音时长显示（原版「0:01」）：m:ss；负数按 0 处理。 */
internal fun formatVoiceDuration(ms: Long): String {
    val totalSec = ms.coerceAtLeast(0L) / 1000L
    return String.format(Locale.ROOT, "%d:%02d", totalSec / 60, totalSec % 60)
}

/** 把录音采样线性插值到固定根数（语音卡大波形）；空采样时用固定默认轮廓。 */
internal fun resampleVoiceLevels(levels: List<Float>, count: Int = 32): List<Float> {
    if (count <= 0) return emptyList()
    if (levels.isEmpty()) {
        return List(count) { i ->
            val x = i.toFloat() / (count - 1).coerceAtLeast(1)
            (0.35f + 0.45f * abs(sin(x * 9.4f))).coerceIn(0.1f, 1f)
        }
    }
    if (levels.size == 1) return List(count) { levels[0].coerceIn(0.1f, 1f) }
    return List(count) { i ->
        val pos = i.toFloat() * (levels.size - 1) / (count - 1).coerceAtLeast(1)
        val lo = pos.toInt().coerceIn(0, levels.size - 1)
        val hi = (lo + 1).coerceAtMost(levels.size - 1)
        val t = pos - lo
        (levels[lo] + (levels[hi] - levels[lo]) * t).coerceIn(0.1f, 1f)
    }
}

/**
 * 语音输入页（原版 voiceInput/{chatId} → h7d）：
 * 居中标题「语音输入」；亮色语音卡（▶ 录音完成/正在播放 + 波形 + 时长）；文A 转文字 / 重录两图标键；浅色图标发送键。
 * 演示：不播真实音频、不转写；发送回聊天页发「[语音消息]（演示）」。
 */
@Composable
fun VoiceInputPane(
    capture: WqVoiceCapture,
    onSend: () -> Unit,
    onRerecord: () -> Unit,
    onBack: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val toast = LocalWqToast.current
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    var playing by remember { mutableStateOf(false) }
    val duration = capture.durationMs.coerceAtLeast(0L)

    // 播放为状态演示：到时自动回到「录音完成」。
    LaunchedEffect(playing, duration) {
        if (playing) {
            delay(duration.coerceAtLeast(800L))
            playing = false
        }
    }

    Box(Modifier.fillMaxSize()) {
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 30.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            autoCentering = null,
        ) {
            item {
                Box(Modifier.fillMaxWidth()) {
                    WqBackEscapeChip(onBack, Modifier.align(Alignment.CenterStart))
                    Text(
                        "语音输入",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }
            item {
                VoiceCard(
                    capture = capture,
                    playing = playing,
                    onTogglePlay = { playing = !playing },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VoiceIconPill(
                        icon = WqIcons.Translate,
                        desc = "转文字",
                        container = cs.secondaryContainer,
                        content = cs.onSecondaryContainer,
                        onClick = { toast.show("语音转文字为演示") },
                        modifier = Modifier.weight(1f),
                    )
                    VoiceIconPill(
                        icon = WqIcons.Autorenew,
                        desc = "重录",
                        container = cs.surfaceContainerHigh,
                        content = cs.onSurface,
                        onClick = onRerecord,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(50))
                        .background(cs.primary)
                        .clickable(role = Role.Button, onClick = onSend)
                        .semantics { contentDescription = "发送语音" },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        WqIcons.Send,
                        contentDescription = null,
                        tint = cs.onPrimary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
        WqScrollThumb(listState, Modifier.align(Alignment.CenterEnd).padding(end = 3.dp))
    }
}

@Composable
private fun VoiceCard(
    capture: WqVoiceCapture,
    playing: Boolean,
    onTogglePlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier.clip(RoundedCornerShape(28.dp)).background(cs.primary)
            .clickable(role = Role.Button, onClick = onTogglePlay)
            .semantics { contentDescription = if (playing) "暂停播放" else "播放语音" }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (playing) WqIcons.Pause else WqIcons.PlayArrow,
                contentDescription = null,
                tint = cs.onPrimary,
                modifier = Modifier.size(26.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                if (playing) "正在播放" else "录音完成",
                color = cs.onPrimary,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
        }
        Spacer(Modifier.height(10.dp))
        VoiceCardWaveform(levels = resampleVoiceLevels(capture.levels), color = cs.onPrimary)
        Spacer(Modifier.height(10.dp))
        Text(
            formatVoiceDuration(capture.durationMs),
            color = cs.onPrimary,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        )
    }
}

/** 语音卡大波形：固定 32 根竖条，两端各 4 根逐渐淡出（仿参考图）。 */
@Composable
private fun VoiceCardWaveform(levels: List<Float>, color: Color) {
    val n = levels.size
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        levels.forEachIndexed { index, lv ->
            val h = (5f + lv.coerceIn(0f, 1f) * 24f).dp
            val edge = minOf(index, n - 1 - index)
            val alpha = if (edge >= 4) 1f else 0.35f + (edge / 4f) * 0.65f
            Box(
                Modifier.width(3.dp).height(h).clip(RoundedCornerShape(50))
                    .background(color.copy(alpha = alpha)),
            )
        }
    }
}

@Composable
private fun VoiceIconPill(
    icon: ImageVector,
    desc: String,
    container: Color,
    content: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.height(56.dp).clip(RoundedCornerShape(20.dp)).background(container)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = desc
                role = Role.Button
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(24.dp))
    }
}
