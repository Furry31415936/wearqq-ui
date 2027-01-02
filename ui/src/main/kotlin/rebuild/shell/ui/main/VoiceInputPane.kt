package rebuild.shell.ui.main

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.LocalWqToast
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.components.WqBasicTextField
import rebuild.shell.ui.main.components.WqEdgeButton
import rebuild.shell.ui.main.components.WqEdgeScaffold
import rebuild.shell.ui.main.components.WqEdgeTone
import rebuild.shell.ui.main.components.WqControlledTextField
import rebuild.shell.ui.main.model.WqVoiceMessage
import rebuild.shell.ui.main.voice.WQ_VOICE_HOLD_BUFFER
import rebuild.shell.ui.main.voice.WqVoiceActionButton
import rebuild.shell.ui.main.voice.WqVoicePhase
import rebuild.shell.ui.main.voice.WqVoiceRecorderController
import rebuild.shell.ui.main.voice.WqVoiceWave
import rebuild.shell.ui.main.voice.formatVoiceDuration
import rebuild.shell.ui.main.voice.voiceTooShort

/** EdgeButton 在某状态下的图标 / 无障碍文案 / 可用性 / 色调 / 是否按住手势（原版 a5d VoiceEdgeAction）。 */
private data class VoiceEdgeSpec(
    val icon: ImageVector,
    val label: String,
    val enabled: Boolean,
    val tone: WqEdgeTone,
    val hold: Boolean,
)

private fun voiceEdgeSpec(
    phase: WqVoicePhase,
    sendTextLabel: String,
    transcript: String,
    hasCapture: Boolean,
): VoiceEdgeSpec = when (phase) {
    WqVoicePhase.Idle -> VoiceEdgeSpec(WqIcons.Mic, "按住录音", true, WqEdgeTone.Primary, true)
    WqVoicePhase.Recording -> VoiceEdgeSpec(WqIcons.Stop, "松开完成", true, WqEdgeTone.Error, true)
    WqVoicePhase.Stopping -> VoiceEdgeSpec(WqIcons.GraphicEq, "处理中", false, WqEdgeTone.Primary, false)
    WqVoicePhase.Ready -> VoiceEdgeSpec(WqIcons.Send, "发送语音", hasCapture, WqEdgeTone.Primary, false)
    WqVoicePhase.Transcribing -> VoiceEdgeSpec(WqIcons.Close, "取消转换", true, WqEdgeTone.Secondary, false)
    WqVoicePhase.TranscriptReady ->
        VoiceEdgeSpec(WqIcons.Send, sendTextLabel, transcript.isNotBlank(), WqEdgeTone.Primary, false)
    WqVoicePhase.Error -> VoiceEdgeSpec(WqIcons.Refresh, "按住重录", true, WqEdgeTone.Primary, true)
}

/**
 * 语音输入页（原版 voiceInput/{chatId} → h7d + 录音引擎 q8d）：
 * 标题「语音输入」；7 个状态的内容与底部官方 EdgeButton：
 *  Idle（麦克风 / 说点什么 / 提示）· Recording（主色卡：m:ss + 17 根实时波形 + 最长 2 分钟）·
 *  Stopping（54dp 占位）· Ready（副色卡：录音完成/正在播放 + 波形 + 时长；操作行「转文字」「重录」）·
 *  Transcribing（正在转成文字 / 正在识别语音内容…）· TranscriptReady（识别结果可编辑 + 操作行）·
 *  Error（麦克风 + 没有录好 + 错误信息）。
 * 按住 EdgeButton = 真实录音（≥800ms 有效，2 分钟自动停）；Ready 播放真实录音；
 * 「转文字」= 演示转写（可取消）；默认 autoInsert=true 时识别完成自动把文本追加进发消息页草稿并返回。
 */
@Composable
fun VoiceInputPane(
    controller: WqVoiceRecorderController,
    onBack: () -> Unit,
    onSendVoice: (WqVoiceMessage) -> Unit,
    onSendText: (String) -> Unit,
    onInsertTranscript: (String) -> Unit = {},
    isTroop: Boolean = false,
    sendTextLabel: String = "发送文字",
    autoTranscribe: Boolean = false,
    autoInsert: Boolean = true,
    autoSendText: Boolean = false,
) {
    val cs = MaterialTheme.colorScheme
    val toast = LocalWqToast.current
    val context = LocalContext.current
    val state = controller.state
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    var holding by remember { mutableStateOf(false) }
    var idleHint by remember { mutableStateOf<String?>(null) }
    var insertedTranscript by remember { mutableStateOf<String?>(null) }
    var sentTranscript by remember { mutableStateOf<String?>(null) }
    var autoTranscribeStarted by remember { mutableStateOf(false) }

    // 权限回调（原版 a6d）：仍按住 → 开始录音；已松手 → 提示再次按住；拒绝 → 提示需要权限。
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted && holding) {
            idleHint = null
            controller.startRecording()
        } else if (granted) {
            idleHint = "录音权限已开启，请再次按住按钮"
        } else {
            idleHint = "需要录音权限才能发送语音"
        }
    }

    fun beginHold() {
        holding = true
        val phase = controller.state.phase
        if (phase == WqVoicePhase.Recording || phase == WqVoicePhase.Stopping) return
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            idleHint = null
            controller.startRecording()
        } else {
            launcher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun endHold() {
        holding = false
        if (controller.state.phase != WqVoicePhase.Recording) return
        val elapsed = controller.state.elapsedMillis
        if (voiceTooShort(elapsed)) {
            controller.cancelRecording()
            toast.show("录音时间太短")
        } else {
            controller.stopRecording()
        }
    }

    fun toggleHold() {
        if (controller.state.phase == WqVoicePhase.Recording) endHold() else beginHold()
    }

    // 内容大幅变短时（重录 / 重新转写失败等回 Idle、Error）把列表滚回顶部，避免沿用旧偏移把标题裁掉。
    LaunchedEffect(state.phase) {
        if (state.phase == WqVoicePhase.Idle || state.phase == WqVoicePhase.Error) {
            runCatching { listState.scrollToItem(0) }
        }
    }

    // autoTranscribe：录完自动开始转写（默认聊天路由为 false：用户点「转文字」）。
    LaunchedEffect(state.phase, state.capture) {
        if (state.phase == WqVoicePhase.Idle) autoTranscribeStarted = false
        if (autoTranscribe && !autoTranscribeStarted && state.phase == WqVoicePhase.Ready && state.capture != null) {
            autoTranscribeStarted = true
            controller.startTranscription()
        }
    }

    // 原版 u6d：TranscriptReady 且文本非空 → autoInsert 调 function3（回填发消息页）/ autoSendText 调 function2（发送文字）。
    LaunchedEffect(state.phase, state.transcript) {
        if (state.phase == WqVoicePhase.TranscriptReady) {
            val t = state.transcript.trim()
            if (t.isNotEmpty()) {
                if (autoInsert) {
                    if (t != insertedTranscript) {
                        insertedTranscript = t
                        onInsertTranscript(t)
                    }
                } else if (autoSendText) {
                    if (t != sentTranscript) {
                        sentTranscript = t
                        onSendText(t)
                    }
                }
            }
        }
    }

    // 非 Error 态的 errorMessage（转写/播放失败等）用原版 RoundToast 提示。
    LaunchedEffect(state.errorMessage) {
        val msg = state.errorMessage
        if (msg != null && state.phase != WqVoicePhase.Error) {
            toast.show(msg)
            controller.clearMessage()
        }
    }

    val edgeSpec = voiceEdgeSpec(state.phase, sendTextLabel, state.transcript, state.capture != null)
    val cap = state.capture

    WqEdgeScaffold(
        listState = listState,
        edge = {
            WqEdgeButton(
                icon = edgeSpec.icon,
                contentDescription = edgeSpec.label,
                enabled = edgeSpec.enabled,
                tone = edgeSpec.tone,
                holdGesture = edgeSpec.hold,
                oneHandedPrimary = !edgeSpec.hold,
                oneHandedGestureId = if (edgeSpec.hold) null else "wq_voice_action",
                onHoldStart = { beginHold() },
                onHoldEnd = { endHold() },
                onClick = {
                    when (state.phase) {
                        WqVoicePhase.Idle, WqVoicePhase.Error -> toggleHold()
                        WqVoicePhase.Recording -> endHold()
                        WqVoicePhase.Ready -> cap?.let { onSendVoice(it.toVoiceMessage()) }
                        WqVoicePhase.Transcribing -> controller.cancelTranscription()
                        WqVoicePhase.TranscriptReady -> {
                            val t = state.transcript.trim()
                            if (t.isNotEmpty()) onSendText(t)
                        }
                        WqVoicePhase.Stopping -> Unit
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        },
    ) {
        item(key = "title") {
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
        item(key = "content") {
            when (state.phase) {
                WqVoicePhase.Idle -> VoiceIdleContent(hint = idleHint)
                WqVoicePhase.Recording -> VoiceRecordingContent(
                    elapsedMillis = state.elapsedMillis,
                    levels = state.levels,
                )
                WqVoicePhase.Stopping -> Box(Modifier.fillMaxWidth().height(54.dp))
                WqVoicePhase.Ready -> VoiceReadyCard(
                    durationMs = cap?.durationMs ?: 0L,
                    levels = cap?.levels.orEmpty(),
                    playing = state.isPlaying,
                    onTogglePlay = { controller.togglePlayback() },
                )
                WqVoicePhase.Transcribing -> VoiceTranscribingContent()
                WqVoicePhase.TranscriptReady -> VoiceTranscriptContent(
                    transcript = state.transcript,
                    onTranscriptChange = { controller.setTranscript(it) },
                )
                WqVoicePhase.Error -> VoiceErrorContent(message = state.errorMessage ?: "录音失败，请重试")
            }
        }
        // 操作行（原版 h7d.i）：Ready = 转文字 + 重录；TranscriptReady =（原语音 / 重新转写）+ 重录。
        if (state.phase == WqVoicePhase.Ready || state.phase == WqVoicePhase.TranscriptReady) {
            item(key = "actions") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.phase == WqVoicePhase.Ready) {
                        WqVoiceActionButton(
                            icon = WqIcons.Translate,
                            label = "转文字",
                            highlighted = true,
                            onClick = { controller.startTranscription() },
                            modifier = Modifier.weight(1f),
                        )
                    } else if (autoInsert) {
                        WqVoiceActionButton(
                            icon = WqIcons.GraphicEq,
                            label = "原语音",
                            highlighted = true,
                            onClick = { cap?.let { onSendVoice(it.toVoiceMessage()) } },
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        WqVoiceActionButton(
                            icon = WqIcons.Translate,
                            label = "重新转写",
                            highlighted = true,
                            onClick = { controller.startTranscription() },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    WqVoiceActionButton(
                        icon = WqIcons.Refresh,
                        label = "重录",
                        onClick = { controller.reset() },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceIdleContent(hint: String?) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            WqIcons.Mic,
            contentDescription = null,
            tint = cs.onPrimaryContainer,
            modifier = Modifier.size(38.dp),
        )
        Spacer(Modifier.height(10.dp))
        Text("说点什么", color = cs.onSurface, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            hint ?: "完成后可直接发送，也可以转成文字",
            color = cs.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun VoiceRecordingContent(elapsedMillis: Long, levels: List<Float>) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(cs.primaryContainer)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            formatVoiceDuration(elapsedMillis),
            color = cs.onPrimaryContainer,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        )
        Spacer(Modifier.height(8.dp))
        WqVoiceWave(
            levels = levels.takeLast(WQ_VOICE_HOLD_BUFFER),
            color = cs.onPrimaryContainer,
            weakAlpha = 0.24f,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "最长 2 分钟",
            color = cs.onPrimaryContainer.copy(alpha = 0.76f),
            style = MaterialTheme.typography.bodyExtraSmall,
        )
    }
}

@Composable
private fun VoiceReadyCard(
    durationMs: Long,
    levels: List<Float>,
    playing: Boolean,
    onTogglePlay: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(cs.tertiaryContainer)
            .clickable(role = Role.Button, onClick = onTogglePlay)
            .semantics { contentDescription = if (playing) "暂停播放" else "播放语音" }
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (playing) WqIcons.Pause else WqIcons.PlayArrow,
                contentDescription = null,
                tint = cs.onTertiaryContainer,
                modifier = Modifier.size(26.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                if (playing) "正在播放" else "录音完成",
                color = cs.onTertiaryContainer,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
        }
        Spacer(Modifier.height(8.dp))
        WqVoiceWave(levels = levels, color = cs.onTertiaryContainer, weakAlpha = 0.24f)
        Spacer(Modifier.height(6.dp))
        Text(
            formatVoiceDuration(durationMs),
            color = cs.onTertiaryContainer,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        )
    }
}

@Composable
private fun VoiceTranscribingContent() {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("正在转成文字", color = cs.onSurface, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text("正在识别语音内容…", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun VoiceTranscriptContent(transcript: String, onTranscriptChange: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth()) {
        Text("识别结果", color = cs.onSurface, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        WqControlledTextField(
            value = transcript,
            onValueChange = onTranscriptChange,
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).clip(RoundedCornerShape(16.dp))
                .background(cs.surfaceContainerHigh).padding(10.dp),
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurface),
            maxLines = 5,
            placeholder = {
                Text("未识别到文字", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            },
        )
        Spacer(Modifier.height(6.dp))
        Text("将作为普通文字消息发送", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun VoiceErrorContent(message: String) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            WqIcons.Mic,
            contentDescription = null,
            tint = cs.error,
            modifier = Modifier.size(28.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text("没有录好", color = cs.onSurface, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            message,
            color = cs.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
    }
}
