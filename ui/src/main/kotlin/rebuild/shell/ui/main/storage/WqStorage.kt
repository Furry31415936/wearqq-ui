package rebuild.shell.ui.main.storage

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

/** 存储空间可清理的缓存类型（对应存储页 图片 / 视频 / 语音 / 文件及其他 四行）。 */
enum class WqStorageCategory(val label: String) {
    Image("图片"),
    Video("视频"),
    Voice("语音"),
    Other("文件及其他"),
}

/**
 * 真实占用统计（扫描应用自己的 cacheDir 与 filesDir）：
 * - [totalBytes] = cache + files（对应「WearQQ 当前占用」）；
 * - [cacheByCategory] = cacheDir 内按扩展名分类的大小（分类行与「清理所选内容」只涉及缓存）。
 */
data class WqStorageUsage(
    val totalBytes: Long = 0L,
    val cacheBytes: Long = 0L,
    val filesBytes: Long = 0L,
    val cacheByCategory: Map<WqStorageCategory, Long> = emptyMap(),
)

/** 按扩展名把文件归入四类（不认识的一律算「文件及其他」）。 */
internal fun wqStorageCategoryOf(name: String): WqStorageCategory {
    val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
    return when (ext) {
        "png", "jpg", "jpeg", "webp", "gif", "bmp", "heic", "heif" -> WqStorageCategory.Image
        "mp4", "mkv", "webm", "mov", "avi", "3gp", "m4v" -> WqStorageCategory.Video
        "m4a", "amr", "ogg", "opus", "mp3", "aac", "wav", "flac", "silk", "slk" -> WqStorageCategory.Voice
        else -> WqStorageCategory.Other
    }
}

/** 递归遍历目录下的所有普通文件（迭代实现，避免深层目录栈溢出；不跟随符号链接）。 */
internal fun wqWalkFiles(root: File): Sequence<File> = sequence {
    if (!root.exists() || !root.isDirectory) return@sequence
    val stack = ArrayDeque<File>()
    stack.addLast(root)
    while (stack.isNotEmpty()) {
        val dir = stack.removeLast()
        val children = runCatching { dir.listFiles() }.getOrNull() ?: continue
        for (c in children) {
            if (c.isDirectory) {
                if (!c.name.equals("symlink", ignoreCase = true)) stack.addLast(c)
            } else if (c.isFile) {
                yield(c)
            }
        }
    }
}

/**
 * 文件 → 分类：先按扩展名，扩展名无法判断时嗅探文件头（Coil 的磁盘缓存文件没有扩展名，
 * 需要靠 PNG/JPEG/GIF/WEBP/BMP、ftyp、OggS/ID3 来判断图片/视频/语音）。
 */
internal fun wqStorageCategoryOfFile(f: File): WqStorageCategory {
    val byExt = wqStorageCategoryOf(f.name)
    if (byExt != WqStorageCategory.Other) return byExt
    return runCatching {
        f.inputStream().use { ins ->
            val head = ByteArray(16)
            val n = ins.read(head)
            if (n < 4) return@use WqStorageCategory.Other
            val b0 = head[0].toInt() and 0xFF
            val b1 = head[1].toInt() and 0xFF
            if (b0 == 0x89 && b1 == 0x50 && head[2] == 0x4E.toByte() && head[3] == 0x47.toByte()) {
                return@use WqStorageCategory.Image // PNG
            }
            if (b0 == 0xFF && b1 == 0xD8) return@use WqStorageCategory.Image // JPEG
            if (head[0] == 0x47.toByte() && head[1] == 0x49.toByte() && head[2] == 0x46.toByte()) {
                return@use WqStorageCategory.Image // GIF
            }
            if (b0 == 0x42 && b1 == 0x4D) return@use WqStorageCategory.Image // BMP
            val ascii = String(head, 0, n, Charsets.ISO_8859_1)
            if (ascii.startsWith("RIFF") && ascii.length >= 12 && ascii.substring(8, 12) == "WEBP") {
                return@use WqStorageCategory.Image
            }
            if (ascii.length >= 8 && ascii.substring(4, 8) == "ftyp") return@use WqStorageCategory.Video
            if (ascii.startsWith("OggS") || ascii.startsWith("ID3")) return@use WqStorageCategory.Voice
            WqStorageCategory.Other
        }
    }.getOrDefault(WqStorageCategory.Other)
}

/** 人类可读的字节数（B / KB / MB / GB）。 */
fun wqFormatBytes(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
    return String.format(Locale.US, "%.2f GB", mb / 1024.0)
}

/** 扫描应用 cacheDir / filesDir 的真实占用（IO 线程）。 */
suspend fun wqScanStorage(context: Context): WqStorageUsage = withContext(Dispatchers.IO) {
    val cacheDir = context.cacheDir
    val filesDir = context.filesDir
    val byCategory = mutableMapOf<WqStorageCategory, Long>()
    var cacheBytes = 0L
    wqWalkFiles(cacheDir).forEach { f ->
        val len = runCatching { f.length() }.getOrDefault(0L)
        cacheBytes += len
        val c = wqStorageCategoryOfFile(f)
        byCategory[c] = (byCategory[c] ?: 0L) + len
    }
    var filesBytes = 0L
    wqWalkFiles(filesDir).forEach { f -> filesBytes += runCatching { f.length() }.getOrDefault(0L) }
    WqStorageUsage(
        totalBytes = cacheBytes + filesBytes,
        cacheBytes = cacheBytes,
        filesBytes = filesBytes,
        cacheByCategory = byCategory,
    )
}

/**
 * 清理 cacheDir 内所选类型的文件（保留聊天文字与其他类型），返回释放的字节数（IO 线程）。
 */
suspend fun wqClearCache(context: Context, types: Set<WqStorageCategory>): Long =
    withContext(Dispatchers.IO) {
        if (types.isEmpty()) return@withContext 0L
        val targets = wqWalkFiles(context.cacheDir)
            .filter { wqStorageCategoryOfFile(it) in types }
            .toList()
        var freed = 0L
        for (f in targets) {
            val len = runCatching { f.length() }.getOrDefault(0L)
            if (runCatching { f.delete() }.getOrDefault(false)) freed += len
        }
        freed
    }

/** 单条会话本地数据（Demo 用内存消息估算：文本 UTF-8 字节 + 表情/图片引用长度 + 固定开销）。 */
fun wqChatLocalBytes(messages: List<rebuild.shell.ui.main.model.WqChatMessage>): Long =
    messages.sumOf { m ->
        m.text.toByteArray(Charsets.UTF_8).size.toLong() +
            (m.sticker?.asset?.length ?: 0).toLong() +
            (m.image?.length ?: 0).toLong() + 24L
    }
