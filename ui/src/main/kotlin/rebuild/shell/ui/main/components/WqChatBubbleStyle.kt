package rebuild.shell.ui.main.components

import rebuild.shell.ui.main.model.WqChatMessage

/**
 * 聊天气泡四角圆角（dp）。顺序与 RoundedCornerShape 一致。
 * 原版 1.8.7 `k67.i`：默认四角 18dp，带一个 6dp 小角（对方在左下、自己在右下）；
 * 开启「合并连续消息头」后，与上一条同发送者的消息把发送者侧的上角也收成 6dp，
 * 同时处于连续组中间的消息不再带小角（下角恢复 18dp）。
 */
data class WqBubbleCorners(
    val topStart: Float,
    val topEnd: Float,
    val bottomEnd: Float,
    val bottomStart: Float,
)

object WqChatBubbleStyle {
    const val RADIUS_BIG = 18f
    const val RADIUS_SMALL = 6f

    /**
     * @param fromMe 是否自己发出
     * @param samePrev 与上一条（显示顺序）是否同一发送者
     * @param sameNext 与下一条（显示顺序）是否同一发送者
     * @param hideRepeated 群聊「合并连续消息头」是否开启（与原版 p37 的开关门控一致）
     */
    fun corners(
        fromMe: Boolean,
        samePrev: Boolean,
        sameNext: Boolean,
        hideRepeated: Boolean,
    ): WqBubbleCorners {
        val joinedPrev = hideRepeated && samePrev
        val topStart = if (!fromMe && joinedPrev) RADIUS_SMALL else RADIUS_BIG
        val topEnd = if (fromMe && joinedPrev) RADIUS_SMALL else RADIUS_BIG
        val bottomEnd = if (!fromMe || (joinedPrev && sameNext)) RADIUS_BIG else RADIUS_SMALL
        val bottomStart = if (fromMe || (joinedPrev && sameNext)) RADIUS_BIG else RADIUS_SMALL
        return WqBubbleCorners(topStart, topEnd, bottomEnd, bottomStart)
    }

    /** 同发送者：先按是否自己区分（自己与自己永远同发送者），对方按昵称/uin。 */
    fun sameSender(a: WqChatMessage, b: WqChatMessage): Boolean {
        if (a.fromMe != b.fromMe) return false
        if (a.fromMe) return true
        val aName = a.senderName.trim()
        val bName = b.senderName.trim()
        if (aName.isNotEmpty() && bName.isNotEmpty()) return aName == bName
        return !a.senderUin.isNullOrBlank() && a.senderUin == b.senderUin
    }

    /** 只有气泡消息（非大表情）参与连续气泡组；大表情本身不加气泡。 */
    fun isBubbleMessage(m: WqChatMessage): Boolean = m.sticker == null

    /**
     * 仅当开启合并连续消息头、且该气泡消息属于长度 ≥2 的同一发送者连续组时，
     * 才套用原版气泡样式；孤立消息（含好友只发一条）保持当前样式。
     */
    fun useOriginalBubble(
        hideRepeated: Boolean,
        samePrev: Boolean,
        sameNext: Boolean,
    ): Boolean = hideRepeated && (samePrev || sameNext)
}
