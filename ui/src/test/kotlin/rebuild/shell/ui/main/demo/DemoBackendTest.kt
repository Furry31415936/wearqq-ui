package rebuild.shell.ui.main.demo

import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import rebuild.shell.ui.main.model.WqMainData
import rebuild.shell.ui.main.model.WqSticker

/**
 * DemoBackend 行为检查（JVM 单元测试，不依赖 Android / 网络）。
 * DemoBackend 是单例且状态可变：每个测试前用反射调用其私有 seed() 复位状态与 seq。
 */
class DemoBackendTest {

    private fun mainFlow(): MutableStateFlow<WqMainData> {
        val f = DemoBackend::class.java.getDeclaredField("_main").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        return f.get(DemoBackend) as MutableStateFlow<WqMainData>
    }

    private fun reset() {
        val cls = DemoBackend::class.java
        val seed = cls.getDeclaredMethod("seed").apply { isAccessible = true }
            .invoke(DemoBackend) as WqMainData
        mainFlow().value = seed
        cls.getDeclaredField("seq").apply { isAccessible = true }.setInt(DemoBackend, 0)
    }

    @Before
    fun setUp() = reset()

    @Test
    fun seedContainsStickersAndStickerMessage() {
        val d = DemoBackend.main.value
        assertEquals(3, d.stickers.size)
        assertTrue(d.stickers.all { it.asset.startsWith("stickers/") && it.asset.endsWith(".gif") })
        assertEquals(listOf("s-heart", "s-ball", "s-star"), d.stickers.map { it.id })
        val c0 = d.messages["c0"].orEmpty()
        assertEquals(4, c0.size)
        val stickerMsg = c0.last()
        assertEquals("m-c0-s0", stickerMsg.id)
        assertFalse(stickerMsg.fromMe)
        assertEquals("", stickerMsg.text)
        assertEquals("心跳", stickerMsg.sticker?.description)
        assertEquals("stickers/wq_heart.gif", stickerMsg.sticker?.asset)
        assertEquals(6, d.chats.size)
        assertEquals(5, d.posts.size)
    }

    @Test
    fun sendChatMessageTrimsInsertsAndUpdatesChat() {
        val before = DemoBackend.main.value
        DemoBackend.sendChatMessage("c1", "  hi  ")
        val d = DemoBackend.main.value
        val c1msgs = d.messages["c1"].orEmpty()
        assertEquals(before.messages["c1"].orEmpty().size + 1, c1msgs.size)
        val msg = c1msgs.last()
        assertEquals("local-1", msg.id)
        assertTrue(msg.fromMe)
        assertEquals("青柠", msg.senderName)
        assertEquals("hi", msg.text)
        assertEquals("刚刚", msg.timeLabel)
        assertEquals(null, msg.sticker)
        val c1 = d.chats.first { it.id == "c1" }
        assertEquals("hi", c1.preview)
        assertEquals("刚刚", c1.timeLabel)
        assertEquals(0, c1.unread)
    }

    @Test
    fun sendChatMessageIgnoresBlankText() {
        val before = mainFlow().value
        DemoBackend.sendChatMessage("c1", "   ")
        assertEquals(before.messages, mainFlow().value.messages)
    }

    @Test
    fun sendChatStickerAppendsMessageAndUpdatesPreview() {
        val star = DemoBackend.main.value.stickers.first { it.id == "s-star" }
        val beforeSize = mainFlow().value.messages["c1"].orEmpty().size
        DemoBackend.sendChatSticker("c1", star)
        val d = DemoBackend.main.value
        val msgs = d.messages["c1"].orEmpty()
        assertEquals(beforeSize + 1, msgs.size)
        val msg = msgs.last()
        assertEquals("local-1", msg.id)
        assertTrue(msg.fromMe)
        assertEquals("", msg.text)
        assertEquals("刚刚", msg.timeLabel)
        assertEquals(star, msg.sticker)
        val c1 = d.chats.first { it.id == "c1" }
        assertEquals("[动态表情]", c1.preview)
        assertEquals("刚刚", c1.timeLabel)
        assertEquals(0, c1.unread)
        assertEquals("c0", d.chats.first().id) // 置顶会话仍在最前
    }

    @Test
    fun toggleChatPinnedKeepsPinnedFirst() {
        // 初始仅 c0 置顶
        assertEquals("c0", DemoBackend.main.value.chats.first().id)
        // 再置顶 c3 → 置顶组内保持稳定顺序：c0 在 c3 前，且都在未置顶会话前
        DemoBackend.toggleChatPinned("c3")
        var ids = DemoBackend.main.value.chats.map { it.id }
        assertEquals(listOf("c0", "c3", "c1", "c2", "c4", "c5"), ids)
        // 取消 c0 置顶 → 仅 c3 置顶，c3 排到最前
        DemoBackend.toggleChatPinned("c0")
        val chats = DemoBackend.main.value.chats
        assertFalse(chats.first { it.id == "c0" }.pinned)
        assertEquals("c3", chats.first().id)
        ids = chats.map { it.id }
        assertTrue(ids.indexOf("c3") < ids.indexOf("c1"))
        // 重新置顶 c0 → 两个置顶会话，稳定排序（c3 当前在前，仍在 c0 前）
        DemoBackend.toggleChatPinned("c0")
        assertTrue(DemoBackend.main.value.chats.first { it.id == "c0" }.pinned)
        assertEquals("c3", DemoBackend.main.value.chats.first().id)
    }

    @Test
    fun toggleChatMutedFlipsFlag() {
        DemoBackend.toggleChatMuted("c1")
        assertTrue(DemoBackend.main.value.chats.first { it.id == "c1" }.muted)
        DemoBackend.toggleChatMuted("c1")
        assertFalse(DemoBackend.main.value.chats.first { it.id == "c1" }.muted)
    }

    @Test
    fun markChatReadAndMarkAllChatsRead() {
        assertTrue(DemoBackend.main.value.chats.any { it.unread > 0 })
        DemoBackend.markChatRead("c2")
        assertEquals(0, DemoBackend.main.value.chats.first { it.id == "c2" }.unread)
        DemoBackend.markAllChatsRead()
        assertTrue(DemoBackend.main.value.chats.all { it.unread == 0 })
    }

    @Test
    fun toggleQzoneLikeTogglesCountSafely() {
        val p1 = DemoBackend.main.value.posts.first { it.id == "p1" }
        assertFalse(p1.likedByMe)
        DemoBackend.toggleQzoneLike("p1")
        var after = DemoBackend.main.value.posts.first { it.id == "p1" }
        assertTrue(after.likedByMe)
        assertEquals(p1.likes + 1, after.likes)
        DemoBackend.toggleQzoneLike("p1")
        after = DemoBackend.main.value.posts.first { it.id == "p1" }
        assertFalse(after.likedByMe)
        assertEquals(p1.likes, after.likes)
    }

    @Test
    fun publishQzonePostValidatesAndPrepends() {
        val before = DemoBackend.main.value.posts
        assertFalse(DemoBackend.publishQzonePost("   "))
        assertEquals(before.size, DemoBackend.main.value.posts.size)
        assertTrue(DemoBackend.publishQzonePost("  今天也要开心  "))
        val posts = DemoBackend.main.value.posts
        assertEquals(before.size + 1, posts.size)
        val p = posts.first()
        assertEquals("今天也要开心", p.content)
        assertEquals("青柠", p.author)
        assertEquals("28601", p.authorUin)
        assertEquals("刚刚", p.timeLabel)
        assertEquals(0, p.likes)
        assertTrue(p.id.startsWith("my-"))
    }

    @Test
    fun sendFriendRequestMarksOnlyThatCandidate() {
        DemoBackend.sendFriendRequest("s1")
        val list = DemoBackend.main.value.friendSuggestions
        assertTrue(list.first { it.id == "s1" }.requested)
        assertFalse(list.first { it.id == "s2" }.requested)
    }

    @Test
    fun handleAndReadNotices() {
        DemoBackend.handleNotice("n1", true)
        var n = DemoBackend.main.value.notifications.first { it.id == "n1" }
        assertTrue(n.handled)
        assertEquals(true, n.accepted)
        assertFalse(n.unread)
        // 已处理的不会被再次改写
        DemoBackend.handleNotice("n1", false)
        n = DemoBackend.main.value.notifications.first { it.id == "n1" }
        assertEquals(true, n.accepted)
    }

    @Test
    fun markQzoneNoticesReadClearsUnread() {
        val d = DemoBackend.main.value
        // 示例数据初始均为已读：先造两条未读再验证 markQzoneNoticesRead
        mainFlow().value = d.copy(qzoneNotices = d.qzoneNotices.map { it.copy(unread = true) })
        assertTrue(mainFlow().value.qzoneNotices.all { it.unread })
        DemoBackend.markQzoneNoticesRead()
        assertTrue(mainFlow().value.qzoneNotices.all { !it.unread })
    }

    @Test
    fun stickerModelDefaults() {
        val s = WqSticker("id", "stickers/x.gif", "desc")
        assertNotNull(s)
        assertEquals(1f, s.aspectRatio)
    }

    @Test
    fun clearChatMessagesRemovesOnlySelectedChats() {
        val before = DemoBackend.main.value
        assertTrue(before.messages.containsKey("c1"))
        assertTrue(before.messages.containsKey("c3"))
        DemoBackend.clearChatMessages(setOf("c1", "c3"))
        val d = DemoBackend.main.value
        assertFalse(d.messages.containsKey("c1"))
        assertFalse(d.messages.containsKey("c3"))
        assertEquals(before.messages["c0"], d.messages["c0"])
        assertEquals("", d.chats.first { it.id == "c1" }.preview)
        assertEquals(0, d.chats.first { it.id == "c1" }.unread)
        assertEquals(before.chats.first { it.id == "c0" }.preview, d.chats.first { it.id == "c0" }.preview)
        // 空集合不应改动任何数据
        val snap = DemoBackend.main.value
        DemoBackend.clearChatMessages(emptySet())
        assertEquals(snap, DemoBackend.main.value)
    }

    @Test
    fun seedUsesLocalAssetsForAvatarsAndImages() {
        val d = DemoBackend.main.value
        assertTrue(d.chats.any { it.avatar.image != null })
        val withImage = d.messages.values.flatten().filter { it.image != null }
        assertTrue(withImage.isNotEmpty())
        assertTrue(withImage.all { it.image!!.startsWith("photos/") })
        assertTrue(d.posts.any { it.images.isNotEmpty() })
        // 没有图片的头像仍保留首字回退字段
        assertTrue(d.contacts.any { it.avatar.image == null && it.avatar.text.isNotBlank() })
    }

    @Test
    fun sendMovesChatToTopOfItsGroup() {
        // 初始顺序：c0(置顶), c1, c2, c3, c4, c5
        DemoBackend.sendChatMessage("c5", "hi")
        var ids = DemoBackend.main.value.chats.map { it.id }
        assertEquals(listOf("c0", "c5", "c1", "c2", "c3", "c4"), ids)
        // 置顶组内也按最近活动：置顶 c3 后发送 c3 → c3 排到 c0 之前
        DemoBackend.toggleChatPinned("c3")
        DemoBackend.sendChatMessage("c3", "x")
        ids = DemoBackend.main.value.chats.map { it.id }
        assertEquals("c3", ids.first())
        assertEquals("c0", ids[1])
        // 贴纸发送同样触发重排
        DemoBackend.sendChatSticker("c1", DemoBackend.main.value.stickers[0])
        assertEquals("c1", DemoBackend.main.value.chats[2].id)
    }
}
