package rebuild.shell.ui.main

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.delete
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.LocalWqToast
import rebuild.shell.ui.main.components.WqAnimatedSticker
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.components.WqBasicTextField
import rebuild.shell.ui.main.components.WqEdgeButton
import rebuild.shell.ui.main.components.WqEdgeScaffold
import rebuild.shell.ui.main.composer.WqComposerDraft
import rebuild.shell.ui.main.composer.WqComposerOutputTransformation
import rebuild.shell.ui.main.composer.WqComposerTokenKind
import rebuild.shell.ui.main.composer.WqComposerTokens
import rebuild.shell.ui.main.composer.buildComposerParts
import rebuild.shell.ui.main.composer.composerCharCount
import rebuild.shell.ui.main.model.WqOutgoingPart
import rebuild.shell.ui.main.model.WqReplyRef
import rebuild.shell.ui.main.model.WqSticker
import rebuild.shell.ui.main.voice.WqVoiceCapture
import rebuild.shell.ui.main.voice.WqVoicePhase
import rebuild.shell.ui.main.voice.WqVoiceRecorderController
import rebuild.shell.ui.main.voice.WqVoiceState
import rebuild.shell.ui.main.voice.WqVoiceWave
import rebuild.shell.ui.main.voice.rememberWqVoiceHold
import rebuild.shell.ui.main.components.WqListScaffold
import rebuild.shell.ui.main.components.wqScreenHorizontalPadding

/** 聊天页的二级面板。 */
enum class ChatPane { Emoji, Input, Voice, Media, Audio, InsertEmoji }

/**
 * 聊天页底栏（原版 pf1.h / pf1.i / pf1.j）：
 * 左 表情、中 麦克风（真实按住录音：权限 → MediaRecorder → 波形；≥800ms 进语音输入页）、右 打开输入页面。
 * 底栏「收起/展开」动画参数照原版：spring(0.5f, 400f) / tween(160ms)；录音中跳过收起并强制展开。
 */
@Composable
fun ChatComposerBar(
    controller: WqVoiceRecorderController,
    onEmoji: () -> Unit,
    onInput: () -> Unit,
    onVoiceRecorded: (WqVoiceCapture) -> Unit = {},
    swapInputVoiceButtons: Boolean = false,
    hideChatVoiceButton: Boolean = false,
    onTooShort: () -> Unit = {},
    onVoiceCancel: () -> Unit = {},
    onRecordingChange: (Boolean) -> Unit = {},
    collapse: Float = 0f,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val toast = LocalWqToast.current
    val state = controller.state
    val recording = state.phase == WqVoicePhase.Recording
    var barHeight by remember { mutableStateOf(0) }

    val hold = rememberWqVoiceHold(
        controller = controller,
        onCapture = onVoiceRecorded,
        onTooShort = onTooShort,
        onCancel = onVoiceCancel,
        onPermissionGranted = { toast.show("录音权限已开启，请再次按住语音按钮") },
        onPermissionDenied = { toast.show("需要录音权限才能发送语音") },
        onError = { toast.show(it) },
    )

    val springSpec = spring<Dp>(dampingRatio = 0.5f, stiffness = 400f)
    val rowHeight by animateDpAsState(if (recording) 72.dp else 48.dp, springSpec, label = "chat_voice_row_height")
    val btnHeight by animateDpAsState(if (recording) 64.dp else 40.dp, springSpec, label = "chat_voice_button_height")
    val otherAlpha by animateFloatAsState(if (recording) 0f else 1f, tween(160), label = "chat_voice_other_buttons_alpha")
    // spring(0.5, 400) 欠阻尼会过冲到负值：与原版一样把间距/宽度夹到 ≥0、alpha 夹到 0..1（否则 Modifier 报 weight/尺寸非法）。
    val gap by animateDpAsState(if (recording) 0.dp else 4.dp, springSpec, label = "chat_voice_button_gap")
    val showVoice = !hideChatVoiceButton

    LaunchedEffect(recording) { onRecordingChange(recording) }

    LaunchedEffect(showVoice) {
        if (!showVoice && recording) controller.cancelRecording()
    }

    BoxWithConstraints(
        modifier.fillMaxWidth()
            .onSizeChanged { barHeight = it.height }
            .offset { IntOffset(0, (barHeight * collapse).toInt()) }
            .graphicsLayer {
                val s = 1f - 0.2f * collapse
                scaleX = s
                scaleY = s
                alpha = (1f - collapse).coerceIn(0f, 1f)
            },
    ) {
        val fullWidth = maxWidth - 72.dp          // 原版：水平 padding 36dp × 2
        // 原版 fD = (W - 8dp) / 3；隐藏语音按钮时改为两键等宽。
        val pillWidth = if (showVoice) (fullWidth - 8.dp) / 3 else (fullWidth - 4.dp) / 2
        val sideWidthRaw by animateDpAsState(if (recording) 0.dp else pillWidth, springSpec, label = "chat_voice_button_width")
        val micWidthRaw by animateDpAsState(if (recording) fullWidth else pillWidth, springSpec, label = "chat_voice_button_width")
        val sideWidth = sideWidthRaw.coerceAtLeast(0.dp)
        val micWidth = micWidthRaw.coerceAtLeast(0.dp)

        Box(
            modifier = Modifier.fillMaxWidth().height(rowHeight).padding(horizontal = 36.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(gap.coerceAtLeast(0.dp)),
            ) {
                val emojiPill: @Composable () -> Unit = {
                    ComposerPill(
                        icon = WqIcons.Mood,
                        contentDescription = "发送表情",
                        width = sideWidth,
                        height = btnHeight,
                        // 原版 pf1.h：表情键 = secondaryContainer / onSecondaryContainer。
                        container = cs.secondaryContainer,
                        contentColor = cs.onSecondaryContainer,
                        enabled = !recording,
                        onClick = onEmoji,
                        modifier = Modifier.alpha(otherAlpha.coerceIn(0f, 1f)),
                    )
                }
                val voicePill: @Composable () -> Unit = {
                    VoiceRecordButton(
                        width = micWidth,
                        height = btnHeight,
                        levels = state.levels,
                        recording = recording,
                        onPress = { hold.press() },
                        onRelease = { inside -> hold.release(inside) },
                    )
                }
                val keyboardPill: @Composable () -> Unit = {
                    ComposerPill(
                        icon = WqIcons.KeyboardTab,
                        contentDescription = "打开输入页面",
                        width = sideWidth,
                        height = btnHeight,
                        // 原版 pf1.h：打开输入页键 = primaryContainer / onPrimaryContainer。
                        container = cs.primaryContainer,
                        contentColor = cs.onPrimaryContainer,
                        enabled = !recording,
                        onClick = onInput,
                        modifier = Modifier.alpha(otherAlpha.coerceIn(0f, 1f)),
                    )
                }
                if (!showVoice) {
                    emojiPill()
                    keyboardPill()
                } else if (swapInputVoiceButtons) {
                    emojiPill()
                    keyboardPill()
                    voicePill()
                } else {
                    emojiPill()
                    voicePill()
                    keyboardPill()
                }
            }
        }
    }
}

@Composable
private fun ComposerPill(
    icon: ImageVector,
    contentDescription: String,
    width: Dp,
    height: Dp,
    container: Color,
    contentColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.size(width, height).clip(RoundedCornerShape(50))
            .background(container)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = contentColor,
            modifier = Modifier.size(24.dp),
        )
    }
}

/**
 * 录音按钮（原版 pf1.i / y7d）：待机 = 麦克风图标（desc「按住录音」）；按下进入 Recording，
 * 胶囊变宽显示 26 根实时音量波形；松手 <800ms 丢弃、滑出取消、≥800ms 进语音输入页。
 */
@Composable
private fun VoiceRecordButton(
    width: Dp,
    height: Dp,
    levels: List<Float>,
    recording: Boolean,
    onPress: () -> Unit,
    onRelease: (Boolean) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val curOnPress by rememberUpdatedState(onPress)
    val curOnRelease by rememberUpdatedState(onRelease)
    // 原版 pf1.i：待机 = primary / onPrimary（麦克风）；录音中 = errorContainer / onErrorContainer（波形）。
    val container = if (recording) cs.errorContainer else cs.primary
    val contentColor = if (recording) cs.onErrorContainer else cs.onPrimary
    Box(
        modifier = Modifier.size(width, height).clip(RoundedCornerShape(50))
            .background(container)
            .semantics {
                contentDescription = "按住录音"
                role = Role.Button
                // 读屏/TalkBack：点击可切换开始/结束（按住手势对读屏用户不可用）。
                onClick(label = if (recording) "结束录音" else "开始录音") {
                    if (!recording) curOnPress() else curOnRelease(true)
                    true
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        curOnPress()
                        // tryAwaitRelease() 返回 false 表示手势被取消（移出按钮范围 / 被消费）。
                        val releasedInside = tryAwaitRelease()
                        curOnRelease(releasedInside)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        if (recording) {
            WqVoiceWave(
                levels = levels,
                color = contentColor,
                barCount = 26,
                barWidth = 3.dp,
                spacing = 3.dp,
                baseHeight = 6.dp,
                heightRange = 26.dp,
                rowHeight = null,
                weakAlpha = 1f,
                modifier = Modifier.width(3.dp * 26 + 3.dp * 25),
            )
        } else {
            Icon(
                WqIcons.Mic,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

/**
 * 表情面板（原版 emotion/{id}/false 与聊天底栏共用）：
 * 聊天底栏 = 直发模式（选一个即发送并返回聊天页）；
 * 发消息页 = 插入模式（[insertMode]=true：选 emoji/贴纸后由上层插回输入框并回发消息页）。
 */
@Composable
fun ChatEmojiPane(
    onSend: (String) -> Unit,
    onBack: () -> Unit,
    stickers: List<WqSticker> = emptyList(),
    onSendSticker: (WqSticker) -> Unit = {},
    insertMode: Boolean = false,
    onInsertEmoji: (String) -> Unit = {},
    onInsertSticker: (WqSticker) -> Unit = {},
) {
    val cs = MaterialTheme.colorScheme
    val emojis = remember {
        listOf(
            "😀", "😄", "😂", "😊",
            "😉", "😍", "🥰", "😘",
            "👍", "👏", "🎉", "❤️",
            "🔥", "🌹", "😭", "😅",
        )
    }
    val rows = remember(emojis) { emojis.chunked(4) }
    val stickerRows = remember(stickers) { stickers.chunked(3) }
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    WqListScaffold(listState) { _ ->
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = wqScreenHorizontalPadding(),
                end = wqScreenHorizontalPadding(),
                top = 30.dp,
                bottom = 22.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            autoCentering = null,
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WqBackEscapeChip(onBack)
                    Spacer(Modifier.width(8.dp))
                    Text("表情", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                }
            }
            items(rows) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEach { e ->
                        Box(
                            modifier = Modifier.size(46.dp).clip(CircleShape)
                                .background(cs.surfaceContainerHigh)
                                .clickable {
                                    if (insertMode) {
                                        onInsertEmoji(e)
                                    } else {
                                        onSend(e)
                                        onBack()
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(e, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
            if (stickerRows.isNotEmpty()) {
                item {
                    Text(
                        "动态表情",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                items(stickerRows) { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        row.forEach { s ->
                            Box(
                                modifier = Modifier.size(46.dp).clip(CircleShape)
                                    .background(cs.surfaceContainerHigh)
                                    .clickable {
                                        if (insertMode) {
                                            onInsertSticker(s)
                                        } else {
                                            onSendSticker(s)
                                            onBack()
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                WqAnimatedSticker(sticker = s, modifier = Modifier.size(40.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 发消息页（原版 chatActions/{chatId} → ky1）：
 * 居中标题「发消息」；回复卡片；输入卡（「消息」+「N 字」+ 富文本 token 输入 + 占位「输入消息」+ 可选快速发送）；
 * 表情/按住录音/图片三键（录音时侧键收起、录音键增高到 84dp 显示 26 根波形）；
 * 插入语音文件、粘贴/换行、@全体成员（群聊且尚未 @ 全员）；
 * 底部官方 EdgeButton（70dp 弧形）「发送」：空文本禁用，滚到末尾才展开。
 * 文本/回复草稿由上层按会话保存（[draft]/[onDraftChange]）。
 */
@Composable
fun ChatInputPane(
    draft: WqComposerDraft,
    onDraftChange: (WqComposerDraft) -> Unit,
    onSendContent: (List<WqOutgoingPart>, WqReplyRef?) -> Unit,
    onBack: () -> Unit,
    isGroup: Boolean,
    controller: WqVoiceRecorderController,
    onEmoji: () -> Unit = {},
    onImage: () -> Unit = {},
    onAudio: () -> Unit = {},
    onVoice: (WqVoiceCapture) -> Unit = {},
    quickSendButtonEnabled: Boolean = false,
    hideVoiceButton: Boolean = false,
) {
    val cs = MaterialTheme.colorScheme
    val toast = LocalWqToast.current
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    // Compose 1.14：TextFieldState；token 以 PUA 单字符存于文本中，显示经 OutputTransformation 替换为标签。
    val textState = rememberTextFieldState(initialText = draft.text)
    val latestDraft by rememberUpdatedState(draft)
    val latestOnDraftChange by rememberUpdatedState(onDraftChange)
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    val voiceState = controller.state
    val recording = voiceState.phase == WqVoicePhase.Recording
    val stopping = voiceState.phase == WqVoicePhase.Stopping

    val hold = rememberWqVoiceHold(
        controller = controller,
        onCapture = onVoice,
        onTooShort = { toast.show("录音时间太短") },
        onCancel = { toast.show("已取消发送") },
        onPermissionGranted = { toast.show("录音权限已开启，请再次按住语音按钮") },
        onPermissionDenied = { toast.show("需要录音权限才能发送语音") },
        onError = { toast.show(it) },
    )

    // 编辑 → 回写草稿（上层保存，用于返回/切换会话/切换面板后保留）。
    LaunchedEffect(textState) {
        snapshotFlow { textState.text.toString() }.collect { t ->
            val cur = latestDraft
            val nd = WqComposerDraft(t, WqComposerTokens.tokensIn(t), cur.reply)
            if (nd != cur) latestOnDraftChange(nd)
        }
    }
    // 注意：不做「draft 变化 → 回写 textState」的反向同步（避免快速输入时回声截断字符）；
    // 输入框自身是编辑期间的唯一数据源；离开面板后重新进入由 rememberTextFieldState(initialText=draft.text) 播种。

    /** 切换面板前把当前输入同步给上层（避免 snapshotFlow 尚未派发导致丢字）。 */
    fun syncDraft() {
        val t = textState.text.toString()
        latestOnDraftChange(WqComposerDraft(t, WqComposerTokens.tokensIn(t), latestDraft.reply))
    }

    // 光标处替换插入（粘贴 / 换行 / token 共用）：replace 选中段或插入到光标，再把光标放到插入内容之后。
    fun insertAtCursor(insert: String) {
        if (insert.isEmpty()) return
        textState.edit {
            val start = selection.min
            val end = selection.max
            replace(start, end, insert)
            placeCursorAfterCharAt(start + insert.length - 1)
        }
    }

    fun doSend() {
        // 必须在这里读最新 state 文本（IME 提交后立即触发时，组合时捕获的旧值不可用）
        val t = textState.text.toString()
        val parts = buildComposerParts(t)
        if (parts.isEmpty()) return
        onSendContent(parts, latestDraft.reply)
        // 发送成功：清空输入框与草稿，返回聊天页。
        latestOnDraftChange(WqComposerDraft())
        textState.edit { delete(0, length) }
        focus.clearFocus()
        onBack()
    }

    fun pasteFromClipboard() {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clipText = cm?.primaryClip?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)?.coerceToText(context)?.toString()
        // 原版：空剪贴板无提示（不弹吐司），静默忽略。
        if (!clipText.isNullOrEmpty()) insertAtCursor(clipText)
    }

    LaunchedEffect(Unit) {
        // 首次组合后请求焦点（若 Requester 尚未挂上，忽略即可，不影响输入）。
        try {
            focusRequester.requestFocus()
        } catch (_: IllegalStateException) {
        }
    }

    val textStr = textState.text.toString()
    val charCount = composerCharCount(textStr)
    val canSend = buildComposerParts(textStr).isNotEmpty()
    val hasAtAll = WqComposerTokens.tokensIn(textStr).any { it.kind == WqComposerTokenKind.AtAll }

    // 三键行录音状态动画（原版 ky1.d / ky1.h）：侧键 weight→0.001、alpha→0（tween 150ms）、间距 6→0
    // （spring 0.5/400）、录音键高 58↔84dp（spring 0.5/400），两侧键高度固定 58dp。
    // spring(0.5, 400) 欠阻尼会过冲：weight 必须 > 0（原版 ky1.d：coerceAtLeast(0.001f)）、
    // spacing 夹到 ≥0、alpha 夹到 0..1，否则 Modifier.weight 抛 invalid weight。
    val springSpec = spring<Float>(dampingRatio = 0.5f, stiffness = 400f)
    val sideWeight by animateFloatAsState(if (recording) 0.001f else 1f, springSpec, label = "composer_side_weight")
    val sideAlpha by animateFloatAsState(if (recording) 0f else 1f, tween(150), label = "composer_side_alpha")
    val recordHeight by animateDpAsState(
        if (recording) 84.dp else 58.dp,
        spring(dampingRatio = 0.5f, stiffness = 400f),
        label = "voice_tool_button_height",
    )
    val toolGap by animateDpAsState(
        if (recording) 0.dp else 6.dp,
        spring(dampingRatio = 0.5f, stiffness = 400f),
        label = "composer_tool_gap",
    )
    val clampedSideWeight = sideWeight.coerceAtLeast(0.001f)
    val clampedToolGap = toolGap.coerceAtLeast(0.dp)
    val clampedSideAlpha = sideAlpha.coerceIn(0f, 1f)

    WqEdgeScaffold(
        listState = listState,
        // 原版发消息页 ky1 的 ScreenScaffold edgeButtonSpacing = 4dp。
        edgeButtonSpacing = 4.dp,
        // 原版 fhc.a 默认列表项间距 = Arrangement.spacedBy(4.dp)。
        verticalArrangement = Arrangement.spacedBy(4.dp),
        edge = {
            WqEdgeButton(
                icon = WqIcons.Send,
                contentDescription = "发送",
                onClick = { doSend() },
                enabled = canSend,
                // 原版 ky1.f：禁用容器 surfaceContainerHigh、禁用前景 onSurfaceVariant。
                disabledContentColor = cs.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    ) {
        // 标题：居中「发消息」；仅「屏蔽返回键」开启时左端显示返回胶囊。
        item(key = "title") {
            Box(Modifier.fillMaxWidth()) {
                WqBackEscapeChip(onBack, Modifier.align(Alignment.CenterStart))
                Text(
                    "发消息",
                    style = MaterialTheme.typography.titleMedium,
                    // 原版 ib2.fb2：标题 primary 色。
                    color = cs.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
        // 回复卡片（原版 ky1.e）：回复图标 + 「回复 名字」+ 原文摘要 + 关闭。
        val reply = draft.reply
        if (reply != null) {
            item(key = "reply") {
                ComposerReplyCard(
                    reply = reply,
                    onClose = {
                        val t = textState.text.toString()
                        latestOnDraftChange(WqComposerDraft(t, WqComposerTokens.tokensIn(t), null))
                    },
                )
            }
        }
        // 输入卡（原版 ky1.c）：「消息」+「N 字」；富文本输入（token 内联显示）；
        // 20dp 圆角、surfaceContainerHigh、顶部 10dp / 内部水平 12dp；快速发送按钮 28dp 叠加在右下。
        item(key = "input") {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(cs.surfaceContainerHigh)
                    .padding(top = 10.dp),
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("消息", color = cs.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.weight(1f))
                        if (charCount > 0) {
                            Text(
                                "$charCount 字",
                                color = cs.onSurfaceVariant,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    WqBasicTextField(
                        state = textState,
                        singleLine = false,
                        maxLines = 4,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurface),
                        cursorBrush = SolidColor(cs.primary),
                        // 原版 ky1.c：开启快速发送时文本框 end padding 30dp，给右下角 28dp 按钮让位。
                        modifier = Modifier.fillMaxWidth()
                            .padding(end = if (quickSendButtonEnabled) 30.dp else 0.dp)
                            .heightIn(min = 44.dp)
                            .focusRequester(focusRequester),
                        placeholder = {
                            Text("输入消息", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        },
                        showPlaceholder = textState.text.isEmpty(),
                        outputTransformation = WqComposerOutputTransformation,
                    )
                }
                if (quickSendButtonEnabled) {
                    // 原版 ky1.c + ib2.b：28dp 圆形 surfaceContainer/onSurface，Send 16dp，右下 8dp。
                    Box(
                        modifier = Modifier.align(Alignment.BottomEnd).padding(end = 8.dp, bottom = 8.dp)
                            .size(28.dp).clip(CircleShape)
                            .background(cs.surfaceContainer)
                            .clickable(enabled = canSend, role = Role.Button, onClick = { doSend() })
                            .semantics { contentDescription = "快速发送" },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            WqIcons.Send,
                            contentDescription = null,
                            tint = if (canSend) cs.onSurface else cs.onSurface.copy(alpha = 0.38f),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
        // 三键行（原版 ky1.d）：表情 / 按住录音 / 图片 —— 图标在上、文案在下；两侧键固定 58dp，
        // 仅录音键 58↔84dp；录音中侧键收起、录音键显示 26 根波形。
        item(key = "tools") {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(clampedToolGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ComposerActionPill(
                    icon = WqIcons.Mood,
                    label = "表情",
                    container = cs.surfaceContainer,
                    contentColor = cs.onSurface,
                    enabled = !recording,
                    onClick = {
                        syncDraft()
                        onEmoji()
                    },
                    modifier = Modifier.weight(clampedSideWeight).alpha(clampedSideAlpha),
                )
                if (!hideVoiceButton) {
                    ComposerRecordKey(
                        state = voiceState,
                        height = recordHeight,
                        onPress = { hold.press() },
                        onRelease = { inside -> hold.release(inside) },
                        modifier = Modifier.weight(1f),
                    )
                }
                ComposerActionPill(
                    icon = WqIcons.Image,
                    label = "图片",
                    container = cs.surfaceContainer,
                    contentColor = cs.onSurface,
                    enabled = !recording,
                    onClick = {
                        syncDraft()
                        onImage()
                    },
                    modifier = Modifier.weight(clampedSideWeight).alpha(clampedSideAlpha),
                )
            }
        }
        // 插入语音文件（原版 → audioPicker/{chatId}）
        item(key = "insert_voice") {
            ComposerWidePill(
                icon = WqIcons.MusicNote,
                label = "插入语音文件",
                onClick = {
                    syncDraft()
                    onAudio()
                },
            )
        }
        // 粘贴 / 换行（各半宽）；空剪贴板静默忽略。
        item(key = "paste_row") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ComposerWidePill(
                    icon = WqIcons.ContentPaste,
                    label = "粘贴",
                    onClick = { pasteFromClipboard() },
                    modifier = Modifier.weight(1f),
                )
                ComposerWidePill(
                    icon = WqIcons.KeyboardReturn,
                    label = "换行",
                    onClick = { insertAtCursor("\n") },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        // @全体成员：仅群聊且文本中还没有 @ 全员 token 时显示（原版 z26 = 群主/管理员判定，我方演示群聊均可用）。
        if (isGroup && !hasAtAll) {
            item(key = "at_all") {
                ComposerWidePill(
                    icon = WqIcons.AlternateEmail,
                    label = "@全体成员",
                    onClick = {
                        val token = WqComposerTokens.register(WqComposerTokenKind.AtAll)
                        insertAtCursor(token.marker.toString())
                    },
                )
            }
        }
    }
}

/**
 * 回复卡片（原版 ky1.e）：18dp 圆角、secondaryContainer 底、padding-start 10dp；
 * Reply 20dp + 「回复 名字」/摘要（onSecondaryContainer，摘要 0.78 alpha；labelSmall 变体）；
 * 右侧 48dp 触摸区的 20dp Close（contentDescription「取消回复」）。
 */
@Composable
private fun ComposerReplyCard(reply: WqReplyRef, onClose: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .background(cs.secondaryContainer)
            .padding(start = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(WqIcons.Reply, contentDescription = null, tint = cs.onSecondaryContainer, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(4.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "回复 ${reply.senderName.ifBlank { "消息" }}",
                color = cs.onSecondaryContainer,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                reply.text.ifBlank { "[消息]" },
                color = cs.onSecondaryContainer.copy(alpha = 0.78f),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onClose)
                .semantics { contentDescription = "取消回复" },
            contentAlignment = Alignment.Center,
        ) {
            Icon(WqIcons.Close, contentDescription = null, tint = cs.onSecondaryContainer, modifier = Modifier.size(20.dp))
        }
    }
}

/**
 * 发消息页三键之一（原版 ky1.g 非紧凑形态）：Column 图标 22dp 在上 + labelSmall 在下；
 * shapes.medium（18dp）圆角、高 58dp、内边距 4dp 水平 / 7dp 垂直（颜色由调用方传入）。
 */
@Composable
private fun ComposerActionPill(
    icon: ImageVector,
    label: String,
    container: Color,
    contentColor: Color,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    // 原版 ky1.g 是“最小高度”而不是固定高度；内容变高时按钮必须跟着长，不能裁掉标签。
    var base = modifier.heightIn(min = 58.dp).clip(MaterialTheme.shapes.medium).background(container)
    if (onClick != null) base = base.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
    Box(
        modifier = base.padding(horizontal = 4.dp, vertical = 7.dp)
            .semantics {
                contentDescription = label
                role = Role.Button
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(22.dp))
            Text(
                label,
                color = contentColor,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
            )
        }
    }
}

/**
 * 发消息页录音键（原版 ky1.h / y7d / pf1.i）：
 * - 待机 primaryContainer/onPrimaryContainer：Mic 22dp + 「按住录音」（Column，图标在上）；
 * - 录音中 errorContainer/onErrorContainer：增高到 84dp，仅显示 26 根实时波形；
 * - Stopping surfaceContainerHigh/onSurfaceVariant：GraphicEq 22dp + 「处理中」。
 * <800ms 丢弃（吐司「录音时间太短」）、滑出取消（「已取消发送」）、≥800ms 松手进语音输入页。
 */
@Composable
private fun ComposerRecordKey(
    state: WqVoiceState,
    height: Dp,
    onPress: () -> Unit,
    onRelease: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val recording = state.phase == WqVoicePhase.Recording
    val stopping = state.phase == WqVoicePhase.Stopping
    val curOnPress by rememberUpdatedState(onPress)
    val curOnRelease by rememberUpdatedState(onRelease)
    val label = if (stopping) "处理中" else if (recording) "松开完成" else "按住录音"
    val container = when {
        stopping -> cs.surfaceContainerHigh
        recording -> cs.errorContainer
        else -> cs.primaryContainer
    }
    val contentColor = when {
        stopping -> cs.onSurfaceVariant
        recording -> cs.onErrorContainer
        else -> cs.onPrimaryContainer
    }
    val icon = if (stopping) WqIcons.GraphicEq else if (recording) WqIcons.Stop else WqIcons.Mic
    Box(
        modifier = modifier.height(height).clip(MaterialTheme.shapes.medium).background(container)
            .padding(horizontal = 4.dp, vertical = 7.dp)
            .semantics {
                contentDescription = label
                role = Role.Button
                onClick(label = if (recording) "结束录音" else "开始录音") {
                    if (stopping) return@onClick false
                    if (recording) curOnRelease(true) else curOnPress()
                    true
                }
            }
            .then(
                if (stopping) Modifier else Modifier.pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            curOnPress()
                            val releasedInside = tryAwaitRelease()
                            curOnRelease(releasedInside)
                        },
                    )
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (recording) {
            WqVoiceWave(
                levels = state.levels,
                color = contentColor,
                barCount = 26,
                barWidth = 3.dp,
                spacing = 3.dp,
                baseHeight = 6.dp,
                heightRange = 26.dp,
                rowHeight = null,
                weakAlpha = 1f,
                modifier = Modifier.width(3.dp * 26 + 3.dp * 25),
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(22.dp))
                Text(
                    label,
                    color = contentColor,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * 发消息页紧凑按钮（原版 ky1.g 紧凑形态「插入语音文件 / @全体成员 / 粘贴 / 换行」）：
 * shapes.medium（18dp）圆角、高 48dp、surfaceContainer/onSurface、Column（图标 20dp + 5dp + labelMedium）。
 */
@Composable
private fun ComposerWidePill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Box(
        // 原版紧凑形态（粘贴/换行/插入语音文件/@全体成员）只保底 48dp 高；
        // 20dp 图标 + 5dp 间距 + labelMedium + 上下 8dp 内边距会超过 48dp，固定高度会裁字。
        modifier = modifier.heightIn(min = 48.dp).clip(MaterialTheme.shapes.medium)
            .background(cs.surfaceContainer)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = cs.onSurface, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(5.dp))
            Text(label, color = cs.onSurface, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}
