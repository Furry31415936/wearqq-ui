package rebuild.shell.ui.main

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 语音输入页纯函数单测（时长格式 / 大波形重采样）。 */
class ChatVoiceTest {
    @Test
    fun durationFormatsAsMinutesAndSeconds() {
        assertEquals("0:00", formatVoiceDuration(0L))
        assertEquals("0:00", formatVoiceDuration(-5L))
        assertEquals("0:00", formatVoiceDuration(999L))
        assertEquals("0:01", formatVoiceDuration(1000L))
        assertEquals("0:59", formatVoiceDuration(59_000L))
        assertEquals("1:00", formatVoiceDuration(60_000L))
        assertEquals("1:01", formatVoiceDuration(61_000L))
        assertEquals("2:05", formatVoiceDuration(125_000L))
    }

    @Test
    fun resampleEmptyLevelsUsesDefaultProfile() {
        val out = resampleVoiceLevels(emptyList(), 32)
        assertEquals(32, out.size)
        assertTrue(out.all { it in 0.1f..1.0f })
        // 默认轮廓应随位置变化（不是常量）
        assertTrue(out.distinct().size > 4)
        // 空采样时 count 参数也生效
        assertEquals(10, resampleVoiceLevels(emptyList(), 10).size)
    }

    @Test
    fun resampleSingleSampleIsConstant() {
        val out = resampleVoiceLevels(listOf(0.5f), 8)
        assertEquals(8, out.size)
        assertTrue(out.all { it == 0.5f })
    }

    @Test
    fun resampleInterpolatesEndpointsAndMidpoint() {
        val out = resampleVoiceLevels(listOf(0.2f, 0.8f), 5)
        val expected = listOf(0.2f, 0.35f, 0.5f, 0.65f, 0.8f)
        assertEquals(5, out.size)
        expected.forEachIndexed { i, v ->
            assertEquals(v, out[i], 0.0001f)
        }
    }

    @Test
    fun resampleClampsOutOfRangeSamples() {
        val out = resampleVoiceLevels(listOf(5f, -3f), 3)
        assertEquals(3, out.size)
        assertEquals(1.0f, out.first(), 0.0001f)
        assertEquals(0.1f, out.last(), 0.0001f)
        assertTrue(out.all { it in 0.1f..1.0f })
    }

    @Test
    fun resampleNonPositiveCountReturnsEmpty() {
        assertTrue(resampleVoiceLevels(listOf(0.4f), 0).isEmpty())
        assertTrue(resampleVoiceLevels(emptyList(), -3).isEmpty())
    }
}
