package rebuild.shell.ui.main

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import rebuild.shell.ui.main.composer.WqComposerDraft
import rebuild.shell.ui.main.composer.WqComposerTokenKind
import rebuild.shell.ui.main.composer.WqComposerTokens
import rebuild.shell.ui.main.composer.buildComposerParts
import rebuild.shell.ui.main.composer.composerCharCount
import rebuild.shell.ui.main.composer.composerDisplayText
import rebuild.shell.ui.main.composer.composerPreviewText
import rebuild.shell.ui.main.composer.decodeComposerDraft
import rebuild.shell.ui.main.composer.encodeComposerDraft
import rebuild.shell.ui.main.model.WqOutgoingPart
import rebuild.shell.ui.main.model.WqReplyRef
import rebuild.shell.ui.main.model.WqSticker

/** 发消息页富文本纯逻辑单测：token 字数 / 显示 / 拆分发送内容 / 草稿编解码。 */
class ComposerTest {
    @Before
    fun setUp() {
        WqComposerTokens.resetForTest()
    }

    @Test
    fun charCountExcludesTokenMarkers() {
        val img = WqComposerTokens.register(WqComposerTokenKind.Image, asset = "photos/cover.jpg")
        val at = WqComposerTokens.register(WqComposerTokenKind.AtAll)
        val text = "hello${img.marker} ${at.marker}世界"
        // h e l l o + 空格 + 世 界 = 8，token 不计入
        assertEquals(8, composerCharCount(text))
        assertEquals(0, composerCharCount("${img.marker}${at.marker}"))
        assertEquals(3, composerCharCount("你好！"))
    }

    @Test
    fun displayTextReplacesTokensWithLabels() {
        val img = WqComposerTokens.register(WqComposerTokenKind.Image, asset = "photos/river.jpg")
        val sticker = WqSticker("s-heart", "stickers/wq_heart.gif", "心跳")
        val st = WqComposerTokens.register(
            WqComposerTokenKind.Sticker,
            asset = sticker.asset,
            description = sticker.description,
            aspectRatio = sticker.aspectRatio,
            stickerId = sticker.id,
        )
        val at = WqComposerTokens.register(WqComposerTokenKind.AtAll)
        assertEquals(
            "看[图片]图[动态表情]@全体成员 好",
            composerDisplayText("看${img.marker}图${st.marker}${at.marker}好"),
        )
    }

    @Test
    fun buildPartsSplitsAroundMediaAndMergesText() {
        val img = WqComposerTokens.register(WqComposerTokenKind.Image, asset = "photos/river.jpg")
        val sticker = WqSticker("s-heart", "stickers/wq_heart.gif", "心跳")
        val st = WqComposerTokens.register(
            WqComposerTokenKind.Sticker,
            asset = sticker.asset,
            description = sticker.description,
            aspectRatio = sticker.aspectRatio,
            stickerId = sticker.id,
        )
        val at = WqComposerTokens.register(WqComposerTokenKind.AtAll)
        val parts = buildComposerParts("看${img.marker}图${st.marker}${at.marker}好")
        assertEquals(5, parts.size)
        assertEquals(WqOutgoingPart.Text("看"), parts[0])
        assertEquals(WqOutgoingPart.Image("photos/river.jpg"), parts[1])
        assertEquals(WqOutgoingPart.Text("图"), parts[2])
        assertEquals(WqOutgoingPart.Sticker(sticker), parts[3])
        assertEquals(WqOutgoingPart.Text("@全体成员 好"), parts[4])

        // 纯 token / 空白
        assertEquals(listOf(WqOutgoingPart.Image("photos/river.jpg")), buildComposerParts("${img.marker}"))
        assertEquals(listOf(WqOutgoingPart.Text("@全体成员")), buildComposerParts("${at.marker}"))
        assertTrue(buildComposerParts("   ").isEmpty())
        assertTrue(buildComposerParts("").isEmpty())
    }

    @Test
    fun stickerPartsPreserveStickerIdentity() {
        val sticker = WqSticker("s-ball", "stickers/wq_ball.gif", "弹跳球", 1f)
        val st = WqComposerTokens.register(
            WqComposerTokenKind.Sticker,
            asset = sticker.asset,
            description = sticker.description,
            aspectRatio = sticker.aspectRatio,
            stickerId = sticker.id,
        )
        val parts = buildComposerParts("a${st.marker}b")
        assertEquals(3, parts.size)
        assertEquals(WqOutgoingPart.Sticker(sticker), parts[1])
    }

    @Test
    fun draftFlagsAndPreview() {
        assertTrue(WqComposerDraft().isEmpty)
        assertFalse(WqComposerDraft().canSend)
        assertFalse(WqComposerDraft(reply = WqReplyRef("林可", "在吗")).canSend)
        val replyOnly = WqComposerDraft(reply = WqReplyRef("林可", "在吗"))
        assertFalse(replyOnly.isEmpty)
        val draft = WqComposerDraft.of("你好", WqReplyRef("林可", "周末一起去看展吗？"))
        assertTrue(draft.canSend)
        assertEquals(2, draft.charCount)
        assertEquals(WqReplyRef("林可", "周末一起去看展吗？"), draft.reply)
        assertEquals("a b", composerPreviewText("a\nb"))
        val long = "1234567890"
        assertEquals("12345…", composerPreviewText(long, 5))
    }

    @Test
    fun draftEncodeDecodeRestoresTokensAndReply() {
        val img = WqComposerTokens.register(WqComposerTokenKind.Image, asset = "photos/cover.jpg")
        val sticker = WqSticker("s-ball", "stickers/wq_ball.gif", "弹跳球", 1f)
        val st = WqComposerTokens.register(
            WqComposerTokenKind.Sticker,
            asset = sticker.asset,
            description = sticker.description,
            aspectRatio = sticker.aspectRatio,
            stickerId = sticker.id,
        )
        val draft = WqComposerDraft.of("hi${img.marker}${st.marker}!", WqReplyRef("林可", "周末一起去看展吗？"))
        val enc = encodeComposerDraft(draft)
        // 模拟进程重建：清空注册表后恢复
        WqComposerTokens.resetForTest()
        val back = decodeComposerDraft(enc)
        assertEquals(draft.text, back.text)
        assertEquals(draft.reply, back.reply)
        assertEquals(2, back.tokens.size)
        assertEquals(setOf(img.marker, st.marker), back.tokens.map { it.marker }.toSet())
        val parts = buildComposerParts(back.text)
        assertEquals(4, parts.size)
        assertEquals(WqOutgoingPart.Text("hi"), parts[0])
        assertEquals(WqOutgoingPart.Image("photos/cover.jpg"), parts[1])
        assertEquals(WqOutgoingPart.Sticker(sticker), parts[2])
        assertEquals(WqOutgoingPart.Text("!"), parts[3])

        // 空草稿/无 token 草稿
        val empty = decodeComposerDraft(encodeComposerDraft(WqComposerDraft()))
        assertTrue(empty.isEmpty)
        val plain = decodeComposerDraft(encodeComposerDraft(WqComposerDraft.of("你好", null)))
        assertEquals("你好", plain.text)
        assertEquals(null, plain.reply)
        assertTrue(plain.tokens.isEmpty())
    }

    @Test
    fun tokenMarkersAreUniqueInPrivateUseArea() {
        val a = WqComposerTokens.register(WqComposerTokenKind.Image, asset = "a")
        val b = WqComposerTokens.register(WqComposerTokenKind.AtAll)
        val c = WqComposerTokens.register(WqComposerTokenKind.Sticker, asset = "s", stickerId = "id")
        assertTrue(a.marker in '\uE000'..'\uF8FF')
        assertTrue(b.marker in '\uE000'..'\uF8FF')
        assertTrue(c.marker in '\uE000'..'\uF8FF')
        assertEquals(3, setOf(a.marker, b.marker, c.marker).size)
        assertEquals(a, WqComposerTokens.find(a.marker))
        assertEquals(listOf(a, c), WqComposerTokens.tokensIn("x${a.marker}y${c.marker}${a.marker}"))
    }
}
