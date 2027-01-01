package rebuild.shell.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import coil3.compose.AsyncImage
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.components.WqAnimatedSticker
import rebuild.shell.ui.main.components.LocalWqToast
import rebuild.shell.ui.main.model.ChatKind
import rebuild.shell.ui.main.model.WqAvatar
import rebuild.shell.ui.main.model.WqChatMessage
import rebuild.shell.ui.main.model.WqChatSummary
import rebuild.shell.ui.main.model.WqSticker
import rebuild.shell.ui.main.settings.LocalWqSettings
import kotlin.math.abs

/**
 * 聊天详情（M2-5）：
 * 顶栏 + 消息/空态 在 ScalingLazyColumn 内滚动；底栏固定贴底（表情 / 按住录音 / 打开输入页面，仿原版 pf1.h）。
 * 输入/表情是聊天页内的二级全屏面板（ChatComposer.kt），返回逐层回聊天页。
 */
@Composable
fun ChatDetailScreen(
    chat: WqChatSummary,
    messages: List<WqChatMessage>,
    onSend: (String) -> Unit,
    onBack: () -> Unit,
    stickers: List<WqSticker> = emptyList(),
    onSendSticker: (WqSticker) -> Unit = {},
    draft: String = "",
    onDraftChange: (String) -> Unit = {},
    onMarkRead: () -> Unit = {},
) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    var pane by remember { mutableStateOf<ChatPane?>(null) }
    // 一次「录音」（演示）的结果与来源页：语音输入页发送/重录/返回时使用。
    var voiceCapture by remember { mutableStateOf<WqVoiceCapture?>(null) }
    var voiceReturn by remember { mutableStateOf<ChatPane?>(null) }
    var recordingNow by remember { mutableStateOf(false) }
    var collapsed by remember { mutableStateOf(false) }
    val toast = LocalWqToast.current
    val wqSettings = LocalWqSettings.current.settings
    val density = LocalDensity.current
    val collapseThreshold = with(density) { 16.dp.toPx() }
    val recordingNowState = rememberUpdatedState(recordingNow)

    // 二级面板打开时拦截返回 → 回聊天页；否则交给上级（MainScreen 详情返回）。
    // 语音输入页的返回/重录回到调用方（聊天底栏→聊天页；发消息页→发消息页）。
    BackHandler(enabled = pane != null && !wqSettings.blockBackButton) {
        pane = if (pane == ChatPane.Voice) voiceReturn else null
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
        val first = prevLastId == null
        val changed = prevLastId != lastMessageId
        prevLastId = lastMessageId
        if (messages.isEmpty()) return@LaunchedEffect
        if (first || (changed && (lastFromMe || atLatest))) pendingScroll = true
    }
    LaunchedEffect(pane, pendingScroll) {
        if (pane == null && pendingScroll) {
            pendingScroll = false
            if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size)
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
            ScalingLazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 24.dp, bottom = listBottomPadding),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                autoCentering = null, // 同主界面：顶部对齐（页头/空态在上，底栏固定贴底）
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        WqBackEscapeChip(onBack)
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                chat.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                if (chat.kind == ChatKind.Group) "群聊" else "好友",
                                color = cs.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyExtraSmall,
                            )
                        }
                    }
                }
                if (messages.isEmpty()) {
                    item { ChatEmptyState() }
                }
                messages.forEachIndexed { index, m ->
                    item(key = m.id) {
                        MessageBubble(
                            m = m,
                            isGroup = chat.kind == ChatKind.Group,
                            prevSender = messages.getOrNull(index - 1)?.takeIf { !it.fromMe }?.senderName,
                            // 群聊显示头像 / 合并连续消息头 只作用于群聊；单聊不显示对方昵称与头像。
                            showAvatar = chat.kind == ChatKind.Group && wqSettings.showGroupAvatar,
                            hideRepeated = chat.kind == ChatKind.Group && wqSettings.hideRepeatedSender,
                            textSizeSp = wqSettings.chatTextSizeSp,
                        )
                    }
                }
            }

            // 底栏（M2-5）：固定贴底，不随消息列表滚动；按住麦克风会展开并显示音量波形。
            ChatComposerBar(
                onEmoji = { pane = ChatPane.Emoji },
                onInput = { pane = ChatPane.Input },
                onVoiceRecorded = { ms, levels ->
                    voiceCapture = WqVoiceCapture(ms, levels)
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
        } else {
            when (pane) {
                ChatPane.Emoji -> ChatEmojiPane(
                    onSend = onSend,
                    onBack = { pane = null },
                    stickers = stickers,
                    onSendSticker = onSendSticker,
                )
                ChatPane.Input -> ChatInputPane(
                    onSend = onSend,
                    onBack = { pane = null },
                    draft = draft,
                    onDraftChange = onDraftChange,
                    onVoice = { ms, levels ->
                        voiceCapture = WqVoiceCapture(ms, levels)
                        voiceReturn = ChatPane.Input
                        pane = ChatPane.Voice
                    },
                    onEmoji = { pane = ChatPane.Emoji },
                )
                ChatPane.Voice -> {
                    val cap = voiceCapture
                    if (cap != null) {
                        VoiceInputPane(
                            capture = cap,
                            onSend = {
                                onSend("[语音消息]（演示）")
                                pane = null
                            },
                            onRerecord = { pane = voiceReturn },
                            onBack = { pane = voiceReturn },
                        )
                    }
                }
                null -> Unit
            }
        }
    }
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
) {
    val cs = MaterialTheme.colorScheme
    val repeatHidden = isGroup && !m.fromMe && hideRepeated && prevSender == m.senderName
    val avatar = WqAvatar(m.senderName.take(1).ifEmpty { "?" }, m.senderName.hashCode())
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
                Box(
                    modifier = Modifier.widthIn(max = 170.dp).clip(RoundedCornerShape(14.dp))
                        .background(if (m.fromMe) cs.primaryContainer else cs.surfaceContainerHigh)
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                ) {
                    if (m.image != null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
                    } else {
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
            Text(
                m.timeLabel,
                color = cs.onSurfaceVariant,
                style = MaterialTheme.typography.bodyExtraSmall,
                modifier = Modifier.padding(top = 1.dp, start = 4.dp, end = 4.dp),
            )
        }
    }
}
