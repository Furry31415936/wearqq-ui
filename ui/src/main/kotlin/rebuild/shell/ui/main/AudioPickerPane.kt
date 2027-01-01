package rebuild.shell.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import kotlinx.coroutines.delay
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.components.WqEdgeScaffold
import rebuild.shell.ui.main.model.WqAudioSample
import rebuild.shell.ui.main.voice.WqVoiceCapture
import rebuild.shell.ui.main.voice.formatAudioSampleSubtitle

/**
 * 插入语音文件页（原版 audioPicker/{chatId} → io0/x92）：
 * 标题「插入语音文件」；示例音频列表（标题 + 「m:ss · KB/MB」）；
 * 空态「没有找到音频 / 请先将音频文件传入手表」；点选后「正在转换 / 正在生成可发送的 QQ 语音」约 1.2s，
 * 然后作为语音 capture（asset 音源）进入语音输入页 Ready。
 * 演示边界：音频来自内置 assets/audio（不读取系统音频库，因此无需存储/音频权限）。
 */
@Composable
fun AudioPickerPane(
    samples: List<WqAudioSample>,
    onPicked: (WqVoiceCapture) -> Unit,
    onBack: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    var converting by remember { mutableStateOf<WqAudioSample?>(null) }

    LaunchedEffect(converting) {
        val s = converting ?: return@LaunchedEffect
        delay(1200)
        onPicked(
            WqVoiceCapture(
                durationMs = s.durationMs.toLong(),
                levels = s.amplitudes,
                assetPath = s.asset,
            ),
        )
    }

    WqEdgeScaffold(listState = listState) {
        item(key = "title") {
            Box(Modifier.fillMaxWidth()) {
                WqBackEscapeChip(onBack, Modifier.align(Alignment.CenterStart))
                Text(
                    "插入语音文件",
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
        val cur = converting
        if (cur != null) {
            item(key = "converting") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("正在转换", color = cs.onSurface, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "正在生成可发送的 QQ 语音",
                        color = cs.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else if (samples.isEmpty()) {
            item(key = "empty") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("没有找到音频", color = cs.onSurface, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "请先将音频文件传入手表",
                        color = cs.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            items(samples) { s ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                        .background(cs.surfaceContainerHigh)
                        .clickable(role = Role.Button) { converting = s }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.size(36.dp).clip(CircleShape).background(cs.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            WqIcons.MusicNote,
                            contentDescription = null,
                            tint = cs.onPrimaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            s.title,
                            color = cs.onSurface,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            formatAudioSampleSubtitle(s.durationMs, s.sizeBytes),
                            color = cs.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyExtraSmall,
                            maxLines = 1,
                        )
                    }
                    Icon(
                        WqIcons.ChevronRight,
                        contentDescription = null,
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
