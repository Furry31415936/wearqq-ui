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
}
