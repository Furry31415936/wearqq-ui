package rebuild.shell.ui.main.voice

import androidx.compose.runtime.Immutable
import rebuild.shell.ui.main.model.WqVoiceMessage
import java.util.Locale

/** 语音输入页 / 录音引擎状态（原版 r8d：0..6）。 */
enum class WqVoicePhase { Idle, Recording, Stopping, Ready, Transcribing, TranscriptReady, Error }

/** 一次录音的结果：时长（毫秒）+ 全程音量采样（0..1，100ms 一点）。 */
@Immutable
data class WqVoiceCapture(
    val durationMs: Long,
    val levels: List<Float> = emptyList(),
    /** MediaRecorder 写出的本地 m4a（临时文件；重置/释放时删除）。 */
    val filePath: String? = null,
    /** 「插入语音文件」内置示例音频的 assets 路径（audio/memo_3s.wav）；与 filePath 二选一。 */
    val assetPath: String? = null,
) {
    fun toVoiceMessage(transcript: String? = null): WqVoiceMessage = WqVoiceMessage(
        durationMs = durationMs.coerceAtLeast(0L).toInt(),
        amplitudes = levels,
        transcript = transcript,
    )
}

/** 语音输入页状态（原版 s8d）。 */
@Immutable
data class WqVoiceState(
    val phase: WqVoicePhase = WqVoicePhase.Idle,
    val elapsedMillis: Long = 0L,
    /** 当前音量（0..20000，原版 volumeLevel）。 */
    val volumeLevel: Int = 0,
    /** 实时录音采样（每 100ms 一个，0.08..1）。 */
    val levels: List<Float> = emptyList(),
    val capture: WqVoiceCapture? = null,
    val transcript: String = "",
    /** 提示/错误（Idle 副标题提示、Error 态主文案、转写失败的 RoundToast）。 */
    val errorMessage: String? = null,
    val isPlaying: Boolean = false,
)

const val WQ_VOICE_MAX_DURATION_MS: Long = 120_000L
const val WQ_VOICE_MIN_DURATION_MS: Long = 800L
const val WQ_VOICE_SAMPLE_INTERVAL_MS: Long = 100L
const val WQ_VOICE_TRANSCRIPTION_DELAY_MS: Long = 1_600L
const val WQ_VOICE_HOLD_BUFFER: Int = 15
const val WQ_VOICE_BARS: Int = 17

/** 演示转写结果（演示包不联网、无离线 ASR）。 */
const val WQ_DEMO_TRANSCRIPT: String = "明天上午十点开会，记得带上项目资料。"

const val WQ_VOICE_PREVIEW: String = "[语音消息]"

/** 语音时长显示（原版 h7d.n）：四舍五入到秒，m:ss；负数按 0 处理。 */
fun formatVoiceDuration(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0L) + 500L) / 1000L
    return String.format(Locale.ROOT, "%d:%02d", totalSec / 60, totalSec % 60)
}

/** 录音音量 → 0..20000（原版 volumeLevel 量程；MediaRecorder.maxAmplitude 为 0..32767）。 */
fun normalizeVoiceVolume(maxAmplitude: Int): Int =
    (maxAmplitude.coerceIn(0, 32767) * 20000.0 / 32767.0).toInt().coerceIn(0, 20000)

/** 音量 → 波形高度系数（原版 coerceIn(volume / 20000f, 0.08f, 1f)）。 */
fun voiceLevelForVolume(volume: Int): Float = (volume / 20000f).coerceIn(0.08f, 1f)

/** 录音中实时采样缓冲：最多保留 [maxSize] 个（原版 15 点缓冲；聊天底栏/输入栏 26 点）。 */
fun pushVoiceLevel(buffer: List<Float>, volume: Int, maxSize: Int = WQ_VOICE_HOLD_BUFFER): List<Float> =
    (buffer + voiceLevelForVolume(volume)).takeLast(maxSize)

/**
 * 静态/实时波形数据（原版 h7d.o）：不足 count 根时前置补 0.08，超过时取最后 count 根。
 * 语音页 17 根；聊天底栏 / 输入栏录音键 26 根（同一算法，count 不同）。
 */
fun voiceWaveBars(levels: List<Float>, count: Int = WQ_VOICE_BARS): List<Float> {
    if (count <= 0) return emptyList()
    val clean = levels.map { it.coerceIn(0f, 1f) }
    if (clean.size >= count) return clean.takeLast(count)
    return List(count - clean.size) { 0.08f } + clean
}

/** 不足 800ms 的录音丢弃（原版 g8d 的「录音时间太短」）。 */
fun voiceTooShort(durationMs: Long): Boolean = durationMs < WQ_VOICE_MIN_DURATION_MS

/** 到达 2 分钟上限（原版 postDelayed(stop, 120300) 自动停止；按 120000ms 判定）。 */
fun voiceMaxReached(elapsedMs: Long): Boolean = elapsedMs >= WQ_VOICE_MAX_DURATION_MS

/** 音频文件大小显示（原版「m:ss · KB/MB」）。 */
fun formatAudioSize(bytes: Int): String {
    if (bytes < 0) return "0 KB"
    return if (bytes >= 1024 * 1024) {
        String.format(Locale.ROOT, "%.1f MB", bytes / 1048576f)
    } else {
        "${(bytes + 1023) / 1024} KB"
    }
}

/** 音频列表副标题（原版「m:ss · KB/MB」）。 */
fun formatAudioSampleSubtitle(sampleMs: Int, sizeBytes: Int): String =
    "${formatVoiceDuration(sampleMs.toLong())} · ${formatAudioSize(sizeBytes)}"
