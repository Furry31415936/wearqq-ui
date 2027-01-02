package rebuild.shell.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.foundation.pager.HorizontalPager
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import coil3.compose.AsyncImage
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqAnimatedSticker
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.components.WqBubbleCorners
import rebuild.shell.ui.main.components.WqChatBubbleStyle
import rebuild.shell.ui.main.components.WqRoundBottomPadding
import rebuild.shell.ui.main.components.rememberWqRoundScalingListState
import rebuild.shell.ui.main.components.wqScreenHorizontalPadding
import rebuild.shell.ui.main.components.LocalWqToast
import rebuild.shell.ui.main.components.WqOneHandedEnabled
import rebuild.shell.ui.main.components.wqChatTopSafeInset
import rebuild.shell.ui.main.composer.WqComposerDraft
import rebuild.shell.ui.main.composer.WqComposerTokenKind
import rebuild.shell.ui.main.composer.WqComposerTokens
import rebuild.shell.ui.main.model.ChatKind
import rebuild.shell.ui.main.model.WqAudioSample
import rebuild.shell.ui.main.model.WqAvatar
import rebuild.shell.ui.main.model.WqChatMessage
import rebuild.shell.ui.main.model.WqChatSummary
import rebuild.shell.ui.main.model.WqContact
import rebuild.shell.ui.main.model.WqOutgoingPart
import rebuild.shell.ui.main.model.WqReplyRef
import rebuild.shell.ui.main.model.WqSticker
import rebuild.shell.ui.main.model.WqVoiceMessage
import rebuild.shell.ui.main.settings.LocalWqSettings
import rebuild.shell.ui.main.voice.WqVoiceRecorderController
import rebuild.shell.ui.main.voice.WqVoiceWave
import rebuild.shell.ui.main.voice.formatVoiceDuration
import kotlin.math.abs
import kotlinx.coroutines.flow.first
import rebuild.shell.ui.main.components.WqListScaffold

/**
 * 聊天详情（M2-5 起，M2-7 接入语音/发消息全功能）：
 * 两页水平 Pager（复刻原版 chat/{chatId}）：第 0 页聊天页（无标题栏，消息/空态在 ScalingLazyColumn 内滚动，
 * 安全留白用原版 r7a 默认 5.2% 屏宽 / 10% 屏高；底栏固定贴底，仿原版 pf1.h），第 1 页聊天信息页（[ChatInfoPage]）。
 * 手指向左滑进信息页，向右滑回聊天页；信息页按原版无底部 EdgeButton，保留 Wear OS 7 单手手势。
 * 发消息、语音输入、图片/音频选择、表情（插入模式）是聊天页内的二级全屏面板，返回逐层回聊天页。
 * 语音录音/播放由 [WqVoiceRecorderController] 统一驱动（聊天底栏、发消息页、语音输入页共用）。
 */
@Composable
fun ChatDetailScreen(
    chat: WqChatSummary,
    messages: List<WqChatMessage>,
    onSend: (String) -> Unit,
    onBack: () -> Unit,
    stickers: List<WqSticker> = emptyList(),
    onSendSticker: (WqSticker) -> Unit = {},
    draft: WqComposerDraft = WqComposerDraft(),
    onDraftChange: (WqComposerDraft) -> Unit = {},
    onMarkRead: () -> Unit = {},
    galleryImages: List<String> = emptyList(),
    audioSamples: List<WqAudioSample> = emptyList(),
    onSendContent: (List<WqOutgoingPart>, WqReplyRef?) -> Unit = { _, _ -> },
    onSendVoice: (WqVoiceMessage, WqReplyRef?) -> Unit = { _, _ -> },
    contact: WqContact? = null,
    initialPage: Int = 0,
    onInfoPageChanged: (Boolean) -> Unit = {},
    onOpenContactProfile: (String) -> Unit = {},
    onOpenQzoneSpace: (uin: String, name: String, avatar: WqAvatar) -> Unit = { _, _, _ -> },
    onClearChatHistory: () -> Unit = {},
    onDeleteFriend: (String) -> Unit = {},
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    // 聊天页无标题栏：顶部安全区按圆屏上弧计算且不随列表滚动（228dp 屏约 56dp），
    // 保证左对齐的发送者名称/气泡不会进入上弧被裁掉。
    val chatTopInset = wqChatTopSafeInset()
    val listState = rememberWqRoundScalingListState()
    val infoListState = rememberWqRoundScalingListState()
    val pagerState = rememberPagerState(initialPage = initialPage.coerceIn(0, 1), pageCount = { 2 })
    val horizontalPadding = wqScreenHorizontalPadding()
    val voiceController = remember { WqVoiceRecorderController(context) }
    DisposableEffect(Unit) {
        onDispose { voiceController.release() }
    }
    var pane by remember { mutableStateOf<ChatPane?>(null) }
    // 语音输入页返回/重录回到调用方（聊天底栏→聊天页；发消息页→发消息页）。
    var voiceReturn by remember { mutableStateOf<ChatPane?>(null) }
    var recordingNow by remember { mutableStateOf(false) }
    var collapsed by remember { mutableStateOf(false) }
    // 长按消息 → 回复确认对话框。
    var replyTarget by remember { mutableStateOf<WqChatMessage?>(null) }
    val toast = LocalWqToast.current
    val wqSettings = LocalWqSettings.current.settings
    val density = LocalDensity.current
    val collapseThreshold = with(density) { 16.dp.toPx() }
    val recordingNowState = rememberUpdatedState(recordingNow)

    // 二级面板打开时拦截返回：语音页 → 重置录音并回调用方；媒体/音频/表情插入 → 回发消息页；其余 → 回聊天页。
    BackHandler(enabled = pane != null && !wqSettings.blockBackButton) {
        pane = when (pane) {
            ChatPane.Voice -> {
                voiceController.reset()
                voiceReturn
            }
            ChatPane.Media, ChatPane.Audio, ChatPane.InsertEmoji -> ChatPane.Input
            else -> null
        }
    }

    // 当前是否停留在信息页（供宿主保存/恢复页码：返回列表再进聊天始终第 0 页）。
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { onInfoPageChanged(it == 1) }
    }

    // 停留在聊天页时来了新消息（消息数变化）也要把它标为已读。
    LaunchedEffect(messages.size) { onMarkRead() }

    // 新消息自动滚到最后一条：仅初始进入、用户本就在最新位置，或自己发出的消息时才滚；
    // 正在看历史消息 / 切换表情与输入面板时不强制滚动（不打断阅读）。
    val lastMessageId = messages.lastOrNull()?.id
    val lastFromMe = messages.lastOrNull()?.fromMe == true
    val atLatest by remember {
        derivedStateOf {
            val li = listState.layoutInfo
            li.totalItemsCount > 0 && li.visibleItemsInfo.lastOrNull()?.index == li.totalItemsCount - 1
        }
    }
    var prevLastId by remember { mutableStateOf<String?>(null) }
    var pendingScroll by remember { mutableStateOf(false) }
    LaunchedEffect(lastMessageId, messages.size) {
        val changed = prevLastId != lastMessageId
        prevLastId = lastMessageId
        if (messages.isEmpty()) return@LaunchedEffect
        if (changed && (lastFromMe || atLatest)) pendingScroll = true
    }
    LaunchedEffect(pane, pendingScroll) {
        if (pane == null && pendingScroll) {
            pendingScroll = false
            if (messages.isNotEmpty()) {
                // 标题栏已移除：列表项 = 可选返回小胶囊 + 消息；最后一条消息的 index 随之减少 1。
                listState.animateScrollToItem((if (wqSettings.blockBackButton) 1 else 0) + messages.size - 1)
            }
        }
    }
    // 首次进入：等列表完成布局后，只有最新一条不在视口内才滚到末尾；
    // 短会话（全部消息都可见）保持在顶部完整显示，不把第一条发送者名顶到上边界。
    LaunchedEffect(messages.isNotEmpty()) {
        if (messages.isEmpty()) return@LaunchedEffect
        snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it > 0 }
        val target = (if (wqSettings.blockBackButton) 1 else 0) + messages.size - 1
        if (listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index != target) {
            listState.scrollToItem(target)
        }
    }

    // 原版 ka1 + ia1 底栏滚动收起状态机（原版列表 reverseLayout：index==0=最新/底部）：
    //  - 可见最后一项 == 最后一项（到最新/底部）→ 展开并清零；非滚动 → 清零（保持状态）；index 变化 → 不累计
    //  - lastScrolledBackward（向下拖/回看更早）累计 ≥16dp → 收起
    //  - 反向（向上拖/看更新）累计 ≥16dp → 展开
    LaunchedEffect(listState, collapseThreshold) {
        var lastIndex = -1
        var lastOffset = 0
        var collapseAcc = 0f
        var expandAcc = 0f
        snapshotFlow {
            val info = listState.layoutInfo.visibleItemsInfo.firstOrNull()
            Triple(info?.index ?: 0, info?.offset ?: 0, listState.isScrollInProgress)
        }.collect { (idx, off, scrolling) ->
            val delta = off - lastOffset
            val sameIndex = idx == lastIndex
            lastIndex = idx
            lastOffset = off
            val li = listState.layoutInfo
            val atLatest = li.totalItemsCount > 0 &&
                li.visibleItemsInfo.lastOrNull()?.index == li.totalItemsCount - 1
            if (recordingNowState.value) {
                collapseAcc = 0f
                expandAcc = 0f
                return@collect
            }
            if (atLatest) {
                collapsed = false
                collapseAcc = 0f
                expandAcc = 0f
                return@collect
            }
            if (!scrolling) {
                collapseAcc = 0f
                expandAcc = 0f
                return@collect
            }
            if (!sameIndex) return@collect
            if (listState.lastScrolledBackward) {
                collapseAcc += abs(delta)
                expandAcc = 0f
            } else {
                expandAcc += abs(delta)
                collapseAcc = 0f
            }
            if (!collapsed && collapseAcc >= collapseThreshold) {
                collapsed = true
            } else if (collapsed && expandAcc >= collapseThreshold) {
                collapsed = false
            }
        }
    }

    // 原版 ka1：chat_bottom_bar_collapse（spring(0.5f, 400f)）
    val collapse by animateFloatAsState(
        targetValue = if (collapsed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 400f),
        label = "chat_bottom_bar_collapse",
    )

    // 底栏位置可上移（chatBottomBarLiftDp）；列表底部留白随之上移，保证最新消息不被底栏遮住。
    val bottomBarLiftDp = (wqSettings.chatBottomBarLiftDp ?: 16).coerceIn(0, 120)
    val listBottomPadding = (bottomBarLiftDp + 56).dp

    Box(Modifier.fillMaxSize()) {
        if (pane == null) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                userScrollEnabled = !recordingNow,
            ) { page ->
                when (page) {
                    0 -> WqOneHandedEnabled(
                        enabled = pagerState.currentPage == 0 &&
                            !pagerState.isScrollInProgress && !recordingNow,
                    ) {
                    Box(Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(top = chatTopInset).clipToBounds(),
                    ) {
                    WqListScaffold(listState) { _ ->
                ScalingLazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    // 左右 5.2% 屏宽（原版 r7a 默认）；顶部圆屏安全区由外层不可滚动内边距提供；
                    // 底部保留固定底栏避让（底栏底距 + 56dp），保证最新消息不被底栏遮住。
                    contentPadding = PaddingValues(
                        start = horizontalPadding,
                        end = horizontalPadding,
                        top = 0.dp,
                        bottom = listBottomPadding,
                    ),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    autoCentering = null, // 同主界面：顶部对齐（页头/空态在上，底栏固定贴底）
                ) {
                    if (wqSettings.blockBackButton) {
                        item(key = "chat_back_escape") {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                WqBackEscapeChip(onBack)
                            }
                        }
                    }
                    if (messages.isEmpty()) {
                        item { ChatEmptyState() }
                    }
                    messages.forEachIndexed { index, m ->
                        val prev = messages.getOrNull(index - 1)
                        val next = messages.getOrNull(index + 1)
                        val samePrev = prev != null &&
                            WqChatBubbleStyle.isBubbleMessage(m) &&
                            WqChatBubbleStyle.isBubbleMessage(prev) &&
                            WqChatBubbleStyle.sameSender(m, prev)
                        val sameNext = next != null &&
                            WqChatBubbleStyle.isBubbleMessage(m) &&
                            WqChatBubbleStyle.isBubbleMessage(next) &&
                            WqChatBubbleStyle.sameSender(m, next)
                        val hideRepeated = chat.kind == ChatKind.Group && wqSettings.hideRepeatedSender
                        item(key = m.id) {
                            Box(
                                modifier = Modifier.fillMaxWidth().pointerInput(m.id) {
                                    detectTapGestures(onLongPress = { replyTarget = m })
                                },
                            ) {
                                MessageBubble(
                                    m = m,
                                    isGroup = chat.kind == ChatKind.Group,
                                    prevSender = messages.getOrNull(index - 1)?.takeIf { !it.fromMe }?.senderName,
                                    // 群聊显示头像 / 合并连续消息头 只作用于群聊；单聊不显示对方昵称与头像。
                                    showAvatar = chat.kind == ChatKind.Group && wqSettings.showGroupAvatar,
                                    hideRepeated = hideRepeated,
                                    textSizeSp = wqSettings.chatTextSizeSp,
                                    useOriginalBubble = WqChatBubbleStyle.useOriginalBubble(
                                        hideRepeated = hideRepeated,
                                        samePrev = samePrev,
                                        sameNext = sameNext,
                                    ),
                                    bubbleCorners = WqChatBubbleStyle.corners(
                                        fromMe = m.fromMe,
                                        samePrev = samePrev,
                                        sameNext = sameNext,
                                        hideRepeated = hideRepeated,
                                    ),
                                )
                            }
                        }
                    }
                }
                    }
                    }

                // 底栏（M2-5）：固定贴底，不随消息列表滚动；按住麦克风会展开并显示实时音量波形。
                ChatComposerBar(
                    controller = voiceController,
                    onEmoji = { pane = ChatPane.Emoji },
                    onInput = { pane = ChatPane.Input },
                    onVoiceRecorded = {
                        voiceReturn = null
                        pane = ChatPane.Voice
                    },
                    swapInputVoiceButtons = wqSettings.swapInputVoiceButtons,
                    hideChatVoiceButton = wqSettings.hideChatVoiceButton,
                    onTooShort = { toast.show("录音时间太短") },
                    onVoiceCancel = { toast.show("已取消发送") },
                    onRecordingChange = { active ->
                        recordingNow = active
                        if (active) collapsed = false
                    },
                    collapse = collapse,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = bottomBarLiftDp.dp),
                )
                    }
                    }
                    1 -> WqOneHandedEnabled(
                        enabled = pagerState.currentPage == 1 &&
                            !pagerState.isScrollInProgress && !recordingNow,
                    ) {
                        ChatInfoPage(
                            chat = chat,
                            contact = contact,
                            listState = infoListState,
                            onOpenContactProfile = onOpenContactProfile,
                            onOpenQzoneSpace = onOpenQzoneSpace,
                            onClearChatHistory = onClearChatHistory,
                            onDeleteFriend = onDeleteFriend,
                        )
                    }
                }
            }
        } else {
            when (pane) {
                ChatPane.Emoji -> ChatEmojiPane(
                    onSend = onSend,
                    onBack = { pane = null },
                    stickers = stickers,
                    onSendSticker = onSendSticker,
                )
                ChatPane.InsertEmoji -> ChatEmojiPane(
                    onSend = {},
                    onBack = { pane = ChatPane.Input },
                    stickers = stickers,
                    insertMode = true,
                    onInsertEmoji = { e ->
                        onDraftChange(draft.withText(draft.text + e))
                        pane = ChatPane.Input
                    },
                    onInsertSticker = { s ->
                        val tok = WqComposerTokens.register(
                            kind = WqComposerTokenKind.Sticker,
                            asset = s.asset,
                            description = s.description,
                            aspectRatio = s.aspectRatio,
                            stickerId = s.id,
                        )
                        onDraftChange(draft.withText(draft.text + tok.marker))
                        pane = ChatPane.Input
                    },
                )
                ChatPane.Input -> ChatInputPane(
                    draft = draft,
                    onDraftChange = onDraftChange,
                    onSendContent = onSendContent,
                    onBack = { pane = null },
                    isGroup = chat.kind == ChatKind.Group,
                    controller = voiceController,
                    onEmoji = { pane = ChatPane.InsertEmoji },
                    onImage = { pane = ChatPane.Media },
                    onAudio = { pane = ChatPane.Audio },
                    onVoice = {
                        voiceReturn = ChatPane.Input
                        pane = ChatPane.Voice
                    },
                    quickSendButtonEnabled = wqSettings.quickSendButtonEnabled,
                    hideVoiceButton = wqSettings.hideVoiceButton,
                )
                ChatPane.Media -> MediaPickerPane(
                    images = galleryImages,
                    onSend = { assets ->
                        var t = draft.text
                        assets.forEach { asset ->
                            val tok = WqComposerTokens.register(WqComposerTokenKind.Image, asset = asset)
                            t += tok.marker
                        }
                        onDraftChange(draft.withText(t))
                        pane = ChatPane.Input
                    },
                    onBack = { pane = ChatPane.Input },
                )
                ChatPane.Audio -> AudioPickerPane(
                    samples = audioSamples,
                    onPicked = { capture ->
                        voiceController.adoptCapture(capture)
                        voiceReturn = ChatPane.Input
                        pane = ChatPane.Voice
                    },
                    onBack = { pane = ChatPane.Input },
                )
                ChatPane.Voice -> VoiceInputPane(
                    controller = voiceController,
                    onBack = {
                        voiceController.reset()
                        pane = voiceReturn
                    },
                    onSendVoice = { voice ->
                        onSendVoice(voice, null)
                        voiceController.reset()
                        pane = null
                    },
                    onSendText = { text ->
                        onSend(text)
                        voiceController.reset()
                        pane = null
                    },
                    onInsertTranscript = { text ->
                        // 原版 xf1：t91.d(str) = 输入框文本 + 识别文本（直接拼接，无分隔符），回到发消息页。
                        onDraftChange(draft.withText(draft.text + text))
                        voiceController.reset()
                        pane = ChatPane.Input
                    },
                    isTroop = chat.kind == ChatKind.Group,
                )
                null -> Unit
            }
        }
    }

    // 长按消息 → 回复对话框（原版发消息页的回复卡片来源）：回复 → 设置 reply 并打开发消息页。
    val rt = replyTarget
    if (rt != null) {
        val preview = messagePreview(rt)
        val short = if (preview.length > 32) preview.take(32) + "…" else preview
        val sender = rt.senderName.ifBlank { if (rt.fromMe) "我" else "消息" }
        AlertDialog(
            visible = true,
            onDismissRequest = { replyTarget = null },
            title = { Text("回复消息") },
            text = { Text("回复 $sender：$short") },
            confirmButton = {
                AlertDialogDefaults.ConfirmButton(onClick = {
                    replyTarget = null
                    onDraftChange(draft.copy(reply = WqReplyRef(sender, preview)))
                    pane = ChatPane.Input
                })
            },
            dismissButton = {
                AlertDialogDefaults.DismissButton(onClick = { replyTarget = null })
            },
        )
    }
}

private fun messagePreview(m: WqChatMessage): String = when {
    m.voice != null -> "[语音消息]"
    m.sticker != null -> "[动态表情]"
    m.image != null -> if (m.text.isNotBlank()) m.text else "[图片]"
    else -> m.text.ifBlank { "[消息]" }
}

/** 空会话提示（原版 us1「暂无消息 / 发条消息，和大家打个招呼吧」）+ Pixel Watch 同款小奖杯。 */
@Composable
private fun ChatEmptyState() {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "暂无消息",
            color = cs.onSurface,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "发条消息，和大家打个招呼吧",
            color = cs.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 160.dp),
        )
        Spacer(Modifier.height(10.dp))
        Icon(
            WqIcons.Trophy,
            contentDescription = null,
            tint = cs.primary,
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
private fun MessageBubble(
    m: WqChatMessage,
    isGroup: Boolean = false,
    prevSender: String? = null,
    showAvatar: Boolean = false,
    hideRepeated: Boolean = false,
    textSizeSp: Float = 12f,
    useOriginalBubble: Boolean = false,
    bubbleCorners: WqBubbleCorners = WqBubbleCorners(18f, 18f, 18f, 6f),
) {
    val cs = MaterialTheme.colorScheme
    val repeatHidden = isGroup && !m.fromMe && hideRepeated && prevSender == m.senderName
    // 与联系人/用户空间共用同一个头像对象；只有后端没提供时才回退到发送者首字。
    val avatar = m.senderAvatar ?: WqAvatar(
        m.senderName.take(1).ifEmpty { "?" },
        m.senderUin?.hashCode() ?: m.senderName.hashCode(),
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (m.fromMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top,
    ) {
        if (!m.fromMe && showAvatar && !repeatHidden) {
            rebuild.shell.ui.main.components.WqAvatar(avatar, 22.dp)
            Spacer(Modifier.width(4.dp))
        }
        Column(horizontalAlignment = if (m.fromMe) Alignment.End else Alignment.Start) {
            if (isGroup && !m.fromMe && !repeatHidden) {
                Text(
                    m.senderName,
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyExtraSmall,
                    modifier = Modifier.padding(start = 4.dp, bottom = 1.dp),
                )
            }
            if (m.sticker != null) {
                // 大表情/动态表情（对应原版收藏表情）直接画在聊天页背景上：不加气泡、不垫底色，
                // 透明区域透出页面背景（参考原应用表情样式）。
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (m.reply != null) {
                        Text(
                            replyLine(m.reply),
                            color = cs.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyExtraSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 150.dp).padding(bottom = 2.dp),
                        )
                    }
                    WqAnimatedSticker(
                        sticker = m.sticker,
                        modifier = Modifier.size(96.dp),
                    )
                    if (m.text.isNotBlank()) {
                        Text(
                            m.text,
                            color = cs.onSurface,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = textSizeSp.sp,
                                lineHeight = (textSizeSp * 1.35f).sp,
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            } else {
                val bubbleShape = if (useOriginalBubble) {
                    RoundedCornerShape(
                        topStart = bubbleCorners.topStart.dp,
                        topEnd = bubbleCorners.topEnd.dp,
                        bottomEnd = bubbleCorners.bottomEnd.dp,
                        bottomStart = bubbleCorners.bottomStart.dp,
                    )
                } else {
                    RoundedCornerShape(14.dp)
                }
                val bubbleContainer = if (useOriginalBubble) {
                    if (m.fromMe) cs.primaryContainer else cs.surfaceContainer
                } else {
                    if (m.fromMe) cs.primaryContainer else cs.surfaceContainerHigh
                }
                Box(
                    modifier = Modifier.widthIn(max = 170.dp).clip(bubbleShape)
                        .background(bubbleContainer)
                        .padding(
                            horizontal = if (useOriginalBubble) 10.dp else 9.dp,
                            vertical = if (useOriginalBubble) 8.dp else 6.dp,
                        ),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (m.reply != null) {
                            Text(
                                replyLine(m.reply),
                                color = if (m.fromMe) cs.onPrimaryContainer.copy(alpha = 0.78f) else cs.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyExtraSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 150.dp).padding(bottom = 2.dp),
                            )
                        }
                        when {
                            m.image != null -> {
                                AsyncImage(
                                    model = "file:///android_asset/${m.image}",
                                    contentDescription = "图片",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.width(150.dp).aspectRatio(4f / 3f)
                                        .clip(RoundedCornerShape(10.dp)),
                                )
                                if (m.text.isNotBlank()) {
                                    Text(
                                        m.text,
                                        color = if (m.fromMe) cs.onPrimaryContainer else cs.onSurface,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = textSizeSp.sp,
                                            lineHeight = (textSizeSp * 1.35f).sp,
                                        ),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(top = 3.dp),
                                    )
                                }
                            }
                            m.voice != null -> VoiceMessageContent(m.voice, m.fromMe)
                            else -> {
                                Text(
                                    m.text,
                                    color = if (m.fromMe) cs.onPrimaryContainer else cs.onSurface,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = textSizeSp.sp,
                                        lineHeight = (textSizeSp * 1.35f).sp,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
            Text(
                m.timeLabel,
                color = cs.onSurfaceVariant,
                style = MaterialTheme.typography.bodyExtraSmall,
                modifier = Modifier.padding(top = 1.dp, start = 4.dp, end = 4.dp),
            )
        }
    }
}

private fun replyLine(reply: WqReplyRef): String =
    "回复 ${reply.senderName.ifBlank { "消息" }}：${reply.text.ifBlank { "[消息]" }}"

/** 聊天里的语音消息（原版语音消息的简化展示）：波形 + 时长；不内嵌播放（演示边界）。 */
@Composable
private fun VoiceMessageContent(voice: WqVoiceMessage, fromMe: Boolean) {
    val cs = MaterialTheme.colorScheme
    val c = if (fromMe) cs.onPrimaryContainer else cs.onSurface
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            WqIcons.GraphicEq,
            contentDescription = "语音消息",
            tint = c,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(4.dp))
        WqVoiceWave(
            levels = voice.amplitudes,
            color = c,
            barCount = 17,
            barWidth = 2.5.dp,
            spacing = 2.dp,
            baseHeight = 3.dp,
            heightRange = 15.dp,
            rowHeight = 20.dp,
            weakAlpha = 0.24f,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            formatVoiceDuration(voice.durationMs.toLong()),
            color = c,
            style = MaterialTheme.typography.bodyExtraSmall,
        )
    }
}
