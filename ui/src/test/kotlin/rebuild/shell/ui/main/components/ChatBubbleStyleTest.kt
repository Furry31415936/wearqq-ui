package rebuild.shell.ui.main.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import rebuild.shell.ui.main.model.WqChatMessage

class ChatBubbleStyleTest {

    private fun msg(fromMe: Boolean, sender: String, id: String = "m") =
        WqChatMessage(id = id, fromMe = fromMe, senderName = sender, text = "x", timeLabel = "10:00")

    @Test
    fun singleMessageKeepsOriginalTailCornersButNotOriginalStyle() {
        // 原版单条：对方左下 6，自己右下 6；但孤立消息不套用原版样式。
        assertEquals(WqBubbleCorners(18f, 18f, 18f, 6f), WqChatBubbleStyle.corners(false, false, false, true))
        assertEquals(WqBubbleCorners(18f, 18f, 6f, 18f), WqChatBubbleStyle.corners(true, false, false, true))
        assertFalse(WqChatBubbleStyle.useOriginalBubble(true, false, false))
        assertFalse(WqChatBubbleStyle.useOriginalBubble(false, true, true))
    }

    @Test
    fun receivedRunFirstMiddleLast() {
        // 连续三条（对方）：首条保留左下小角；中间条左上 6、下角 18；末条左上 6、左下 6。
        val first = WqChatBubbleStyle.corners(false, samePrev = false, sameNext = true, hideRepeated = true)
        val middle = WqChatBubbleStyle.corners(false, samePrev = true, sameNext = true, hideRepeated = true)
        val last = WqChatBubbleStyle.corners(false, samePrev = true, sameNext = false, hideRepeated = true)
        assertEquals(WqBubbleCorners(18f, 18f, 18f, 6f), first)
        assertEquals(WqBubbleCorners(6f, 18f, 18f, 18f), middle)
        assertEquals(WqBubbleCorners(6f, 18f, 18f, 6f), last)
        assertTrue(WqChatBubbleStyle.useOriginalBubble(true, false, true))
        assertTrue(WqChatBubbleStyle.useOriginalBubble(true, true, false))
        assertTrue(WqChatBubbleStyle.useOriginalBubble(true, true, true))
    }

    @Test
    fun ownRunFirstMiddleLast() {
        // 连续三条（自己）：首条全 18 除右下小角；中间条右上 6、右下 18；末条右上 6、右下 6。
        val first = WqChatBubbleStyle.corners(true, samePrev = false, sameNext = true, hideRepeated = true)
        val middle = WqChatBubbleStyle.corners(true, samePrev = true, sameNext = true, hideRepeated = true)
        val last = WqChatBubbleStyle.corners(true, samePrev = true, sameNext = false, hideRepeated = true)
        assertEquals(WqBubbleCorners(18f, 18f, 6f, 18f), first)
        assertEquals(WqBubbleCorners(18f, 6f, 18f, 18f), middle)
        assertEquals(WqBubbleCorners(18f, 6f, 6f, 18f), last)
    }

    @Test
    fun sameSenderAndBubbleMessageRules() {
        val me1 = msg(true, "我")
        val me2 = msg(true, "我")
        val lin1 = msg(false, "林可")
        val lin2 = msg(false, "林可")
        val chen = msg(false, "陈屿")
        assertTrue(WqChatBubbleStyle.sameSender(me1, me2))
        assertTrue(WqChatBubbleStyle.sameSender(lin1, lin2))
        assertFalse(WqChatBubbleStyle.sameSender(lin1, chen))
        assertFalse(WqChatBubbleStyle.sameSender(lin1, me1))
        assertTrue(WqChatBubbleStyle.isBubbleMessage(lin1))
    }
}
