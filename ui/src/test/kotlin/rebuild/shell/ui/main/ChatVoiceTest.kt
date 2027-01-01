package rebuild.shell.ui.main

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import rebuild.shell.ui.main.voice.WQ_VOICE_MAX_DURATION_MS
import rebuild.shell.ui.main.voice.WQ_VOICE_MIN_DURATION_MS
import rebuild.shell.ui.main.voice.formatAudioSize
import rebuild.shell.ui.main.voice.formatVoiceDuration
import rebuild.shell.ui.main.voice.normalizeVoiceVolume
import rebuild.shell.ui.main.voice.pushVoiceLevel
import rebuild.shell.ui.main.voice.voiceLevelForVolume
import rebuild.shell.ui.main.voice.voiceMaxReached
import rebuild.shell.ui.main.voice.voiceTooShort
import rebuild.shell.ui.main.voice.voiceWaveBars

/** 语音输入页/录音引擎纯函数单测（时长四舍五入 / 17 根波形 / 实时缓冲 / 音量归一 / 音频大小）。 */
class ChatVoiceTest {
    @Test
    fun durationRoundsToNearestSecond() {
        assertEquals("0:00", formatVoiceDuration(0L))
        assertEquals("0:00", formatVoiceDuration(-5L))
        assertEquals("0:00", formatVoiceDuration(499L))
        assertEquals("0:01", formatVoiceDuration(500L))
        assertEquals("0:01", formatVoiceDuration(999L))
        assertEquals("0:01", formatVoiceDuration(1000L))
        assertEquals("0:59", formatVoiceDuration(59_000L))
        assertEquals("1:00", formatVoiceDuration(59_500L))
        assertEquals("1:00", formatVoiceDuration(60_000L))
        assertEquals("1:01", formatVoiceDuration(60_500L))
        assertEquals("2:00", formatVoiceDuration(120_000L))
        assertEquals("2:05", formatVoiceDuration(125_000L))
    }

    @Test
    fun waveBarsPadLeftWithMinimumAndTakeLast() {
        val empty = voiceWaveBars(emptyList())
        assertEquals(17, empty.size)
        assertTrue(empty.all { it == 0.08f })
        val short = voiceWaveBars(listOf(0.2f, 0.6f))
        assertEquals(17, short.size)
        assertEquals(15, short.count { it == 0.08f })
        assertEquals(0.2f, short[15], 0.0001f)
        assertEquals(0.6f, short[16], 0.0001f)
        val full = (0..40).map { it / 100f }
        val last17 = voiceWaveBars(full)
        assertEquals(17, last17.size)
        assertEquals(full.last(), last17.last(), 0.0001f)
        assertEquals(full[full.size - 17], last17.first(), 0.0001f)
        // 越界值夹到 0..1
        val clamped = voiceWaveBars(listOf(5f, -1f))
        assertEquals(1f, clamped[15], 0.0001f)
        assertEquals(0f, clamped[16], 0.0001f)
        // 聊天底栏/输入栏录音键的 26 根
        assertEquals(26, voiceWaveBars(listOf(0.5f), 26).size)
        assertTrue(voiceWaveBars(listOf(0.5f), 0).isEmpty())
    }

    @Test
    fun liveBufferKeepsLastSamplesAndClampsVolume() {
        var buf = emptyList<Float>()
        repeat(20) { buf = pushVoiceLevel(buf, 20000) }
        assertEquals(15, buf.size)
        assertTrue(buf.all { it == 1f })
        assertEquals(listOf(0.08f), pushVoiceLevel(emptyList(), 0))
        var bars = emptyList<Float>()
        repeat(30) { bars = pushVoiceLevel(bars, 10000, 26) }
        assertEquals(26, bars.size)
        assertEquals(0.5f, bars.last(), 0.0001f)
    }

    @Test
    fun volumeNormalizationMatchesOriginalScale() {
        assertEquals(0, normalizeVoiceVolume(0))
        assertTrue(normalizeVoiceVolume(32767) in 19999..20000)
        assertEquals(0, normalizeVoiceVolume(-5))
        assertEquals(20000, normalizeVoiceVolume(40000))
        assertEquals(0.08f, voiceLevelForVolume(0), 0.0001f)
        assertEquals(1f, voiceLevelForVolume(20000), 0.0001f)
        assertEquals(0.5f, voiceLevelForVolume(10000), 0.0001f)
    }

    @Test
    fun durationThresholds() {
        assertTrue(voiceTooShort(799))
        assertTrue(!voiceTooShort(800))
        assertTrue(!voiceMaxReached(WQ_VOICE_MAX_DURATION_MS - 1))
        assertTrue(voiceMaxReached(WQ_VOICE_MAX_DURATION_MS))
    }

    @Test
    fun audioSizeFormatting() {
        assertEquals("0 KB", formatAudioSize(0))
        assertEquals("47 KB", formatAudioSize(48044))
        assertEquals("157 KB", formatAudioSize(160044))
        assertEquals("1.0 MB", formatAudioSize(1048576))
        assertEquals("0 KB", formatAudioSize(-5))
    }
}
