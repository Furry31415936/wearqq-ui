package rebuild.shell.ui.main

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import rebuild.shell.ui.main.voice.WQ_DEMO_TRANSCRIPT
import rebuild.shell.ui.main.voice.WQ_VOICE_MAX_DURATION_MS
import rebuild.shell.ui.main.voice.WQ_VOICE_MIN_DURATION_MS
import rebuild.shell.ui.main.voice.WQ_VOICE_PREVIEW
import rebuild.shell.ui.main.voice.WqVoiceCapture
import rebuild.shell.ui.main.voice.WqVoicePhase
import rebuild.shell.ui.main.voice.WqVoiceState

/** 语音输入页数据模型单测（状态机结构 / 语音消息转换 / 演示转写常量）。 */
class VoiceStateTest {
    @Test
    fun stateDefaultsToIdle() {
        val s = WqVoiceState()
        assertEquals(WqVoicePhase.Idle, s.phase)
        assertEquals(0L, s.elapsedMillis)
        assertEquals(0, s.volumeLevel)
        assertTrue(s.levels.isEmpty())
        assertNull(s.capture)
        assertEquals("", s.transcript)
        assertNull(s.errorMessage)
        assertFalse(s.isPlaying)
    }

    @Test
    fun phaseOrderMatchesOriginalStateMachine() {
        assertEquals(
            listOf("Idle", "Recording", "Stopping", "Ready", "Transcribing", "TranscriptReady", "Error"),
            WqVoicePhase.entries.map { it.name },
        )
    }

    @Test
    fun captureConvertsToVoiceMessage() {
        val cap = WqVoiceCapture(durationMs = 1234, levels = listOf(0.2f, 0.8f), filePath = "/tmp/x.m4a")
        val msg = cap.toVoiceMessage("转写")
        assertEquals(1234, msg.durationMs)
        assertEquals(listOf(0.2f, 0.8f), msg.amplitudes)
        assertEquals("转写", msg.transcript)
        // 负数时长夹到 0
        assertEquals(0, WqVoiceCapture(durationMs = -10).toVoiceMessage().durationMs)
    }

    @Test
    fun audioCaptureKeepsAssetPath() {
        val cap = WqVoiceCapture(durationMs = 3000, levels = listOf(0.5f), assetPath = "audio/memo_3s.wav")
        assertEquals("audio/memo_3s.wav", cap.assetPath)
        assertNull(cap.filePath)
        assertEquals(3000, cap.toVoiceMessage().durationMs)
    }

    @Test
    fun demoConstants() {
        assertEquals(120_000L, WQ_VOICE_MAX_DURATION_MS)
        assertEquals(800L, WQ_VOICE_MIN_DURATION_MS)
        assertEquals("[语音消息]", WQ_VOICE_PREVIEW)
        assertTrue(WQ_DEMO_TRANSCRIPT.isNotBlank())
    }
}
