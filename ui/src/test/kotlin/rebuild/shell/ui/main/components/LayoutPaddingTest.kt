package rebuild.shell.ui.main.components

import org.junit.Assert.assertEquals
import org.junit.Test

/** 原版 `r7a` 默认水平内容边距 = 屏宽 5.2%（主界面四页 / 聊天 / 设置 / 存储统一）。 */
class LayoutPaddingTest {
    @Test
    fun originalHorizontalPaddingIsFivePointTwoPercentOfScreenWidth() {
        assertEquals(11.856f, wqScreenHorizontalPaddingDp(228), 0.0001f)
        assertEquals(12.116f, wqScreenHorizontalPaddingDp(233), 0.0001f)
        assertEquals(0f, wqScreenHorizontalPaddingDp(0), 0.0001f)
    }

    @Test
    fun roundTopSafeInsetKeepsLeftAlignedChatNameInsideArc() {
        // 228dp 圆屏，消息/发送者名起始 x≈15.86dp → 需约 56dp 顶部安全距离。
        val inset = wqRoundTopSafeInsetDp(
            screenWidthDp = 228f,
            screenHeightDp = 228f,
            contentStartDp = 15.856f,
            round = true,
        )
        assertEquals(56.03f, inset, 0.15f)
    }

    @Test
    fun squareScreenFallsBackToOriginalTenPercentBaseline() {
        val inset = wqRoundTopSafeInsetDp(
            screenWidthDp = 228f,
            screenHeightDp = 300f,
            contentStartDp = 15.856f,
            round = false,
        )
        assertEquals(30f, inset, 0.0001f)
    }

    @Test
    fun roundTopSafeInsetNeverBelowTenPercentBaseline() {
        val atCenter = wqRoundTopSafeInsetDp(228f, 300f, 114f, round = true)
        assertEquals(30f, atCenter, 0.0001f)
    }
}
