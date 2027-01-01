package rebuild.shell.ui.main.composer

import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.runtime.Immutable
import rebuild.shell.ui.main.model.WqOutgoingPart
import rebuild.shell.ui.main.model.WqReplyRef
import rebuild.shell.ui.main.model.WqSticker

/** 输入框内联 token 类型（原版 ra1 子类：图片 / 动态表情 / @全体成员）。 */
enum class WqComposerTokenKind { Image, Sticker, AtAll }

/**
 * 富文本 token：在输入文本里用私有区（PUA，U+E000..U+F8FF）单字符占位（原版 fgb/jgb 的做法），
 * 显示层由 [WqComposerOutputTransformation] 替换成 [label]，发送时由 [buildComposerParts] 还原成内容项。
 */
@Immutable
data class WqComposerToken(
    val marker: Char,
    val kind: WqComposerTokenKind,
    val asset: String = "",
    val description: String = "",
    val aspectRatio: Float = 1f,
    val stickerId: String = "",
) {
    val label: String
        get() = when (kind) {
            WqComposerTokenKind.Image -> "[图片]"
            WqComposerTokenKind.Sticker -> "[动态表情]"
            WqComposerTokenKind.AtAll -> "@全体成员 "
        }

    fun toSticker(): WqSticker? =
        if (kind == WqComposerTokenKind.Sticker) WqSticker(stickerId, asset, description, aspectRatio) else null
}

/**
 * PUA token 注册表（进程内）：标记字符 ↔ token 信息。
 * 草稿持久化（rememberSaveable）会同时保存 token 列表，恢复时经 [registerExisting] 重新注册。
 */
object WqComposerTokens {
    private const val START = 0xE000
    private const val END = 0xF8FF
    private val byMarker = HashMap<Char, WqComposerToken>()
    private var next = START

    @Synchronized
    fun register(
        kind: WqComposerTokenKind,
        asset: String = "",
        description: String = "",
        aspectRatio: Float = 1f,
        stickerId: String = "",
    ): WqComposerToken {
        val span = END - START + 1
        repeat(span) {
            val code = next
            next = if (next >= END) START else next + 1
            if (!byMarker.containsKey(code.toChar())) {
                val token = WqComposerToken(code.toChar(), kind, asset, description, aspectRatio, stickerId)
                byMarker[token.marker] = token
                return token
            }
        }
        throw IllegalStateException("composer token registry exhausted")
    }

    @Synchronized
    fun registerExisting(token: WqComposerToken): WqComposerToken {
        byMarker[token.marker] = token
        return token
    }

    @Synchronized
    fun find(marker: Char): WqComposerToken? = byMarker[marker]

    @Synchronized
    fun isToken(c: Char): Boolean = byMarker.containsKey(c)

    /** 文本中实际出现过的 token（按出现顺序去重）。 */
    @Synchronized
    fun tokensIn(text: String): List<WqComposerToken> {
        if (text.isEmpty()) return emptyList()
        val out = LinkedHashMap<Char, WqComposerToken>()
        for (c in text) byMarker[c]?.let { out[c] = it }
        return out.values.toList()
    }

    /** 测试用：清空注册表（正式流程不需要）。 */
    @Synchronized
    fun resetForTest() {
        byMarker.clear()
        next = START
    }
}

/**
 * 发消息页草稿（按会话保存在 MainScreen）：带 token 的文本 + 回复引用。
 * tokens 由文本中出现的 PUA 标记决定；reply 为回复卡片数据。
 */
@Immutable
data class WqComposerDraft(
    val text: String = "",
    val tokens: List<WqComposerToken> = emptyList(),
    val reply: WqReplyRef? = null,
) {
    val charCount: Int get() = composerCharCount(text)
    val parts: List<WqOutgoingPart> get() = buildComposerParts(text)
    val canSend: Boolean get() = parts.isNotEmpty()
    val isEmpty: Boolean get() = text.isEmpty() && reply == null

    fun withText(newText: String): WqComposerDraft =
        copy(text = newText, tokens = WqComposerTokens.tokensIn(newText))

    companion object {
        fun of(text: String, reply: WqReplyRef? = null): WqComposerDraft =
            WqComposerDraft(text = text, tokens = WqComposerTokens.tokensIn(text), reply = reply)
    }
}

/** 「N 字」计数：只数非 token 字符（原版 fgb 的字数语义）。 */
fun composerCharCount(text: String): Int = text.count { c -> !WqComposerTokens.isToken(c) }

/** 纯文本显示（token → 标签）；用于预览/回复摘要。 */
fun composerDisplayText(text: String): String = buildString {
    for (c in text) {
        val t = WqComposerTokens.find(c)
        if (t != null) append(t.label) else append(c)
    }
}

/** 回复摘要用的单行预览（换行折叠、超长截断）。 */
fun composerPreviewText(text: String, maxChars: Int = 32): String {
    val d = composerDisplayText(text).replace('\n', ' ').trim()
    return if (d.length > maxChars) d.take(maxChars) + "…" else d
}

/**
 * 把带 token 的输入文本拆成待发送内容项（原版 cw6 / t91 的转换）：
 * 连续文本（含 @全体成员）合并为文本段；图片 / 动态表情各成一项；文本段去首尾空白。
 */
fun buildComposerParts(text: String): List<WqOutgoingPart> {
    if (text.isEmpty()) return emptyList()
    val parts = ArrayList<WqOutgoingPart>()
    val buf = StringBuilder()
    fun flush() {
        val seg = buf.toString().trim()
        buf.setLength(0)
        if (seg.isNotEmpty()) parts.add(WqOutgoingPart.Text(seg))
    }
    for (c in text) {
        val t = WqComposerTokens.find(c)
        when (t?.kind) {
            null -> buf.append(c)
            WqComposerTokenKind.AtAll -> buf.append(t.label)
            WqComposerTokenKind.Image -> {
                flush()
                parts.add(WqOutgoingPart.Image(t.asset))
            }
            WqComposerTokenKind.Sticker -> {
                flush()
                t.toSticker()?.let { parts.add(WqOutgoingPart.Sticker(it)) }
            }
        }
    }
    flush()
    return parts
}

/**
 * 输入框显示变换：把 PUA 标记替换成标签（[图片] / [动态表情] / @全体成员 ）。
 * 仅影响显示；TextFieldState 内的文本、光标与选择不变（token 始终是 1 个字符）。
 */
val WqComposerOutputTransformation: OutputTransformation = object : OutputTransformation {
    override fun TextFieldBuffer.transformOutput() {
        val src = asCharSequence().toString()
        for (i in src.length - 1 downTo 0) {
            val t = WqComposerTokens.find(src[i])
            if (t != null) replace(i, i + 1, t.label)
        }
    }
}

// —— 草稿编解码（rememberSaveable 用；纯字符串列表）——

fun encodeComposerDraft(draft: WqComposerDraft): List<String> = buildList {
    add(draft.text)
    val r = draft.reply
    add(if (r != null) "1" else "0")
    add(r?.senderName.orEmpty())
    add(r?.text.orEmpty())
    val toks = draft.tokens.ifEmpty { WqComposerTokens.tokensIn(draft.text) }
    add(toks.size.toString())
    for (t in toks) {
        add(t.marker.code.toString())
        add(t.kind.name)
        add(t.asset)
        add(t.description)
        add(t.aspectRatio.toString())
        add(t.stickerId)
    }
}

fun decodeComposerDraft(items: List<String>): WqComposerDraft {
    if (items.isEmpty()) return WqComposerDraft()
    val text = items.getOrElse(0) { "" }
    val hasReply = items.getOrNull(1) == "1"
    val reply = if (hasReply) {
        WqReplyRef(items.getOrElse(2) { "" }, items.getOrElse(3) { "" })
    } else {
        null
    }
    val count = items.getOrNull(4)?.toIntOrNull() ?: 0
    var idx = 5
    val tokens = ArrayList<WqComposerToken>()
    repeat(count) {
        if (idx + 5 < items.size) {
            val marker = items[idx].toIntOrNull() ?: 0
            val kind = runCatching { WqComposerTokenKind.valueOf(items[idx + 1]) }
                .getOrDefault(WqComposerTokenKind.Image)
            val token = WqComposerToken(
                marker = marker.toChar(),
                kind = kind,
                asset = items[idx + 2],
                description = items[idx + 3],
                aspectRatio = items[idx + 4].toFloatOrNull() ?: 1f,
                stickerId = items[idx + 5],
            )
            WqComposerTokens.registerExisting(token)
            tokens.add(token)
            idx += 6
        }
    }
    return WqComposerDraft(text = text, tokens = tokens, reply = reply)
}
