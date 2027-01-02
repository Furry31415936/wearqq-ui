package rebuild.shell.ui.main.storage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import rebuild.shell.ui.main.model.WqChatMessage
import rebuild.shell.ui.main.model.WqSticker

/** 存储页纯逻辑测试：扩展名分类 / 字节格式化 / 会话本地大小估算（不依赖 Android）。 */
class StorageTest {

    @Test
    fun categoryByExtension() {
        assertEquals(WqStorageCategory.Image, wqStorageCategoryOf("a.png"))
        assertEquals(WqStorageCategory.Image, wqStorageCategoryOf("B.JPG"))
        assertEquals(WqStorageCategory.Image, wqStorageCategoryOf("cover.webp"))
        assertEquals(WqStorageCategory.Video, wqStorageCategoryOf("clip.mp4"))
        assertEquals(WqStorageCategory.Video, wqStorageCategoryOf("x.MOV"))
        assertEquals(WqStorageCategory.Voice, wqStorageCategoryOf("rec.m4a"))
        assertEquals(WqStorageCategory.Voice, wqStorageCategoryOf("v.ogg"))
        assertEquals(WqStorageCategory.Other, wqStorageCategoryOf("data.bin"))
        assertEquals(WqStorageCategory.Other, wqStorageCategoryOf("noext"))
    }

    @Test
    fun formatBytes() {
        assertEquals("0 B", wqFormatBytes(0))
        assertEquals("512 B", wqFormatBytes(512))
        assertEquals("1.0 KB", wqFormatBytes(1024))
        assertEquals("2.5 KB", wqFormatBytes(2560))
        assertEquals("1.0 MB", wqFormatBytes(1024L * 1024L))
        assertEquals("1.50 GB", wqFormatBytes(1024L * 1024L * 1536L))
    }

    @Test
    fun chatLocalBytesCountsTextStickerAndImage() {
        val m = listOf(
            WqChatMessage("a", false, "x", "你好", "10:00"),
            WqChatMessage("b", true, "我", "", "10:01", sticker = WqSticker("s", "stickers/a.gif", "d")),
            WqChatMessage("c", false, "x", "", "10:02", image = "photos/x.jpg"),
        )
        val expected = "你好".toByteArray(Charsets.UTF_8).size + 24L +
            "stickers/a.gif".length + 24L + "photos/x.jpg".length + 24L
        assertEquals(expected.toLong(), wqChatLocalBytes(m))
        assertEquals(0L, wqChatLocalBytes(emptyList()))
    }

    @Test
    fun undecoratedCacheFilesAreSniffed() {
        val dir = File(System.getProperty("java.io.tmpdir"), "wq-storage-test-" + System.nanoTime())
        dir.mkdirs()
        try {
            val png = File(dir, "0").apply { writeBytes(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A)) }
            val jpg = File(dir, "1").apply { writeBytes(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte())) }
            val mp4 = File(dir, "2").apply { writeBytes("....ftypisom".toByteArray()) }
            val ogg = File(dir, "3").apply { writeBytes("OggS....".toByteArray()) }
            val txt = File(dir, "4").apply { writeBytes("hello world".toByteArray()) }
            assertEquals(WqStorageCategory.Image, wqStorageCategoryOfFile(png))
            assertEquals(WqStorageCategory.Image, wqStorageCategoryOfFile(jpg))
            assertEquals(WqStorageCategory.Video, wqStorageCategoryOfFile(mp4))
            assertEquals(WqStorageCategory.Voice, wqStorageCategoryOfFile(ogg))
            assertEquals(WqStorageCategory.Other, wqStorageCategoryOfFile(txt))
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun chatMediaDirNameRejectsPathSeparators() {
        assertEquals("c1", wqChatMediaDirName("c1"))
        assertEquals("group_-_1", wqChatMediaDirName("group_-_1"))
        val safe = wqChatMediaDirName("../c1/../../evil")
        assertFalse(safe.contains('/'))
        assertFalse(safe.contains('.'))
        assertTrue(safe.isNotBlank())
    }

    @Test
    fun deletingChatMediaDirRemovesOnlyThatChatsFiles() {
        val root = File(System.getProperty("java.io.tmpdir"), "wq-chat-media-test-" + System.nanoTime())
        val c1 = File(root, "c1").apply { mkdirs() }
        val c3 = File(root, "c3").apply { mkdirs() }
        val f1 = File(c1, "a.jpg").apply { writeBytes(ByteArray(10) { 1 }) }
        val f2 = File(c3, "b.jpg").apply { writeBytes(ByteArray(20) { 2 }) }
        try {
            assertTrue(wqDeleteChatMediaDir(c1) >= 10L)
            assertFalse(c1.exists())
            assertTrue(f2.exists())
            assertEquals(20L, f2.length())
            assertTrue(c3.exists())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun storageCleanupModesMatchOriginal() {
        val all = WqStorageCategory.entries.toSet()
        assertTrue(wqStorageAllTypesSelected(all))
        assertFalse(wqStorageAllTypesSelected(all - WqStorageCategory.Image))
        assertFalse(wqStorageAllTypesSelected(emptySet()))
        assertEquals("清理所选内容", wqStorageCleanTitle(false))
        assertEquals("正在清理…", wqStorageCleanTitle(true))
        assertEquals("全部清除，包含聊天文字", wqStorageCleanSubtitle(true))
        assertEquals("仅清理全部会话中所选类型的缓存，保留聊天文字", wqStorageCleanSubtitle(false))
        // 四类全选：必须先选会话才能清理；未全选类型：只看所选类型缓存，不需要会话。
        assertFalse(wqStorageCleanEnabled(true, all, emptySet(), false))
        assertTrue(wqStorageCleanEnabled(true, all, setOf("c1"), false))
        assertTrue(wqStorageCleanEnabled(false, all - WqStorageCategory.Image, emptySet(), false))
        assertFalse(wqStorageCleanEnabled(false, emptySet(), setOf("c1"), false))
        assertFalse(wqStorageCleanEnabled(true, all, setOf("c1"), true))
    }

    @Test
    fun storageSelectAllRowMatchesOriginal() {
        assertEquals("选择全部会话", wqStorageSelectAllTitle(false))
        assertEquals("取消全选", wqStorageSelectAllTitle(true))
        assertEquals("0/28 个会话", wqStorageSelectAllSubtitle(true, 0, 28))
        assertEquals("按类型清理时无需选择会话", wqStorageSelectAllSubtitle(false, 0, 28))
        assertTrue(wqStorageSelectAllEnabled(true, 28, false))
        assertFalse(wqStorageSelectAllEnabled(true, 0, false))
        assertFalse(wqStorageSelectAllEnabled(false, 28, false))
        assertFalse(wqStorageSelectAllEnabled(true, 28, true))
        assertTrue(wqStorageChatsSelectable(true, false))
        assertFalse(wqStorageChatsSelectable(false, false))
        assertFalse(wqStorageChatsSelectable(true, true))
    }

    @Test
    fun storageConfirmCopyMatchesMode() {
        assertEquals("确认清理聊天记录", wqStorageConfirmTitle(true))
        assertEquals("确认清理缓存", wqStorageConfirmTitle(false))
        val chats = wqStorageConfirmText(true, 2)
        assertTrue(chats.contains("将清理 2 个会话的全部内容，包含聊天文字"))
        assertTrue(chats.contains("请等待 3 秒后再次确认"))
        val types = wqStorageConfirmText(false, 0)
        assertTrue(types.contains("将清理全部会话中所选类型的缓存文件，聊天文字会保留"))
        assertFalse(types.contains("全部内容"))
    }
}
