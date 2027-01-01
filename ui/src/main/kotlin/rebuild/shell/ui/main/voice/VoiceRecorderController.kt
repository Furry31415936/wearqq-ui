package rebuild.shell.ui.main.voice

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.SystemClock
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

/**
 * 语音录制 / 播放 / 转写引擎（原版 q8d 的 UI 层等价实现）：
 * - 真实录音：MediaRecorder → AAC/M4A 写入 cacheDir/voice/voice-<ts>.m4a，每 100ms 采样 maxAmplitude
 *   （归一化到 0..20000 的量程，与原版 volumeLevel 一致），120s 自动停止。
 * - 真实播放：音源 = 本地 m4a 或 assets 示例 WAV；播放完成自动回到「录音完成」。
 * - 转写：演示（延时 1600ms 后给出示例文本）；支持取消。
 * 状态机与文案对齐原版 s8d / r8d / q8d（详见 REBUILD.md）。
 */
@Stable
class WqVoiceRecorderController(context: Context) {
    private val appContext: Context = context.applicationContext ?: context
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var recordFile: File? = null
    private var recordStartedAt = 0L
    private var tickJob: Job? = null
    private var transcribeJob: Job? = null
    private val liveLevels = ArrayList<Float>()
    private var released = false

    var state by mutableStateOf(WqVoiceState())
        private set

    private fun voiceDir(): File = File(appContext.cacheDir, "voice").apply { mkdirs() }

    private fun deleteFile(file: File?) {
        if (file != null) runCatching { if (file.exists()) file.delete() }
    }

    private fun deleteCaptureFile(capture: WqVoiceCapture?) {
        capture?.filePath?.let { deleteFile(File(it)) }
    }

    /** 开始录音（原版 q8d.e）：失败 → Error「无法开始录音」。 */
    fun startRecording(): Boolean {
        if (released) return false
        if (state.phase == WqVoicePhase.Recording || state.phase == WqVoicePhase.Stopping) return false
        transcribeJob?.cancel()
        transcribeJob = null
        stopPlaybackInternal()
        deleteCaptureFile(state.capture)
        val file = File(voiceDir(), "voice-${System.currentTimeMillis()}.m4a")
        val r = try {
            if (Build.VERSION.SDK_INT >= 31) MediaRecorder(appContext) else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
        } catch (t: Throwable) {
            state = WqVoiceState(phase = WqVoicePhase.Error, errorMessage = "无法开始录音")
            return false
        }
        return try {
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioSamplingRate(16000)
            r.setAudioEncodingBitRate(32000)
            r.setOutputFile(file.absolutePath)
            r.prepare()
            r.start()
            recorder = r
            recordFile = file
            recordStartedAt = SystemClock.elapsedRealtime()
            liveLevels.clear()
            state = WqVoiceState(phase = WqVoicePhase.Recording)
            startTick()
            true
        } catch (t: Throwable) {
            runCatching { r.release() }
            deleteFile(file)
            recorder = null
            recordFile = null
            state = WqVoiceState(phase = WqVoicePhase.Error, errorMessage = "无法开始录音")
            false
        }
    }

    private fun startTick() {
        tickJob?.cancel()
        tickJob = scope.launch {
            while (isActive) {
                delay(WQ_VOICE_SAMPLE_INTERVAL_MS)
                if (state.phase != WqVoicePhase.Recording) break
                val elapsed = (SystemClock.elapsedRealtime() - recordStartedAt).coerceAtLeast(0L)
                val amp = runCatching { recorder?.maxAmplitude ?: 0 }.getOrDefault(0)
                val volume = normalizeVoiceVolume(amp)
                liveLevels.add(voiceLevelForVolume(volume))
                // 120s 最多 1200 点；限制缓冲避免异常长时间占用
                while (liveLevels.size > 2400) liveLevels.removeAt(0)
                state = state.copy(
                    elapsedMillis = elapsed,
                    volumeLevel = volume,
                    levels = liveLevels.toList(),
                )
                if (voiceMaxReached(elapsed)) {
                    stopRecording()
                    break
                }
            }
        }
    }

    /** 停止录音（原版 q8d.f）：成功 → Ready + capture；失败 → Error「停止录音失败」。 */
    fun stopRecording() {
        if (state.phase != WqVoicePhase.Recording) return
        val elapsed = (SystemClock.elapsedRealtime() - recordStartedAt).coerceAtLeast(0L)
        state = state.copy(phase = WqVoicePhase.Stopping, volumeLevel = 0)
        tickJob?.cancel()
        tickJob = null
        val r = recorder
        recorder = null
        val file = recordFile
        recordFile = null
        var failed = false
        try {
            r?.stop()
        } catch (t: Throwable) {
            failed = true
        } finally {
            runCatching { r?.release() }
        }
        if (failed) {
            deleteFile(file)
            state = WqVoiceState(phase = WqVoicePhase.Error, errorMessage = "停止录音失败")
            return
        }
        val levels = liveLevels.toList()
        val capture = WqVoiceCapture(durationMs = elapsed, levels = levels, filePath = file?.absolutePath)
        state = WqVoiceState(
            phase = WqVoicePhase.Ready,
            elapsedMillis = elapsed,
            levels = levels,
            capture = capture,
        )
    }

    /** 丢弃当前录音（太短 / 滑出取消）：停录、删临时文件、回 Idle。 */
    fun cancelRecording() {
        tickJob?.cancel()
        tickJob = null
        val r = recorder
        recorder = null
        if (r != null) {
            runCatching { r.stop() }
            runCatching { r.release() }
        }
        deleteFile(recordFile)
        recordFile = null
        deleteCaptureFile(state.capture)
        state = WqVoiceState(phase = WqVoicePhase.Idle)
    }

    /** 重置（原版 q8d.d）：停录/停播/取消转写、删除临时录音、回 Idle（重录 / 返回 / 发送后）。 */
    fun reset() {
        tickJob?.cancel()
        tickJob = null
        transcribeJob?.cancel()
        transcribeJob = null
        stopPlaybackInternal()
        val r = recorder
        recorder = null
        if (r != null) {
            runCatching { r.stop() }
            runCatching { r.release() }
        }
        deleteFile(recordFile)
        recordFile = null
        deleteCaptureFile(state.capture)
        state = WqVoiceState(phase = WqVoicePhase.Idle)
    }

    /** 采用一段已有的录音（聊天底栏/输入栏录完后进语音页；「插入语音文件」转换完成）。 */
    fun adoptCapture(capture: WqVoiceCapture) {
        tickJob?.cancel()
        tickJob = null
        transcribeJob?.cancel()
        transcribeJob = null
        stopPlaybackInternal()
        val r = recorder
        recorder = null
        if (r != null) {
            runCatching { r.stop() }
            runCatching { r.release() }
        }
        deleteFile(recordFile)
        recordFile = null
        if (state.capture?.filePath != capture.filePath) deleteCaptureFile(state.capture)
        state = WqVoiceState(
            phase = WqVoicePhase.Ready,
            elapsedMillis = capture.durationMs,
            levels = capture.levels,
            capture = capture,
        )
    }

    /** 播放 / 暂停（原版 q8d.togglePlayback）。 */
    fun togglePlayback() {
        if (state.isPlaying) {
            stopPlayback()
            return
        }
        val cap = state.capture ?: return
        stopPlaybackInternal()
        val p = try {
            MediaPlayer()
        } catch (t: Throwable) {
            state = state.copy(isPlaying = false, errorMessage = "无法播放录音")
            return
        }
        try {
            if (cap.assetPath != null) {
                val afd = appContext.assets.openFd(cap.assetPath)
                p.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
            } else {
                val path = cap.filePath
                if (path == null || !File(path).isFile) {
                    runCatching { p.release() }
                    state = state.copy(isPlaying = false, errorMessage = "录音文件不可用，请重新录制")
                    return
                }
                p.setDataSource(path)
            }
            p.setOnCompletionListener { mp ->
                runCatching { mp.reset() }
                runCatching { mp.release() }
                if (player === mp) player = null
                if (state.phase == WqVoicePhase.Ready || state.phase == WqVoicePhase.TranscriptReady) {
                    state = state.copy(isPlaying = false)
                }
            }
            p.prepare()
            p.start()
            player = p
            state = state.copy(isPlaying = true, errorMessage = null)
        } catch (t: Throwable) {
            runCatching { p.release() }
            player = null
            state = state.copy(isPlaying = false, errorMessage = "无法播放录音")
        }
    }

    private fun stopPlaybackInternal() {
        val p = player
        player = null
        if (p != null) {
            runCatching { if (p.isPlaying) p.stop() }
            runCatching { p.reset() }
            runCatching { p.release() }
        }
    }

    fun stopPlayback() {
        stopPlaybackInternal()
        if (state.isPlaying) state = state.copy(isPlaying = false)
    }

    /**
     * 启动转写（原版 q8d.h）：置 Transcribing、清空 transcript；演示 1600ms 后给示例文本 → TranscriptReady。
     * 文件缺失 → 保持 Ready 并给出「录音文件不可用，请重新录制」。
     */
    fun startTranscription() {
        if (state.phase == WqVoicePhase.Transcribing) return
        val cap = state.capture
        if (cap == null) {
            if (state.phase != WqVoicePhase.Error) {
                state = state.copy(errorMessage = "录音文件不可用，请重新录制")
            }
            return
        }
        val fileOk = when {
            cap.assetPath != null -> true
            cap.filePath != null -> File(cap.filePath).isFile
            else -> false
        }
        if (!fileOk) {
            state = state.copy(
                phase = WqVoicePhase.Ready,
                transcript = "",
                errorMessage = "录音文件不可用，请重新录制",
                isPlaying = false,
            )
            return
        }
        stopPlaybackInternal()
        transcribeJob?.cancel()
        state = state.copy(
            phase = WqVoicePhase.Transcribing,
            transcript = "",
            errorMessage = null,
            isPlaying = false,
        )
        transcribeJob = scope.launch {
            delay(WQ_VOICE_TRANSCRIPTION_DELAY_MS)
            if (state.phase == WqVoicePhase.Transcribing) {
                state = state.copy(phase = WqVoicePhase.TranscriptReady, transcript = WQ_DEMO_TRANSCRIPT)
            }
        }
    }

    /** 取消转写（原版 q8d.cancelTranscription）：回 Ready、清空识别文本。 */
    fun cancelTranscription() {
        if (state.phase != WqVoicePhase.Transcribing) return
        transcribeJob?.cancel()
        transcribeJob = null
        state = state.copy(phase = WqVoicePhase.Ready, transcript = "", errorMessage = null)
    }

    /** 识别结果可编辑（原版 TranscriptReady 的文本框）。 */
    fun setTranscript(text: String) {
        if (state.phase == WqVoicePhase.TranscriptReady) state = state.copy(transcript = text)
    }

    /** 清除提示/错误消息（UI 以吐司显示后调用）。 */
    fun clearMessage() {
        if (state.errorMessage != null) state = state.copy(errorMessage = null)
    }

    /** 释放（离开聊天页时调用）：停止一切并删除临时录音文件。 */
    fun release() {
        if (released) return
        released = true
        tickJob?.cancel()
        transcribeJob?.cancel()
        stopPlaybackInternal()
        val r = recorder
        recorder = null
        if (r != null) {
            runCatching { r.stop() }
            runCatching { r.release() }
        }
        deleteFile(recordFile)
        recordFile = null
        deleteCaptureFile(state.capture)
        scope.cancel()
    }
}
