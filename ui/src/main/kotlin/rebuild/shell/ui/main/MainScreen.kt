package rebuild.shell.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.pager.HorizontalPager
import androidx.wear.compose.foundation.pager.PagerState
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.material3.HorizontalPagerScaffold
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.backend.WqBackend
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.components.LocalWqToast
import rebuild.shell.ui.main.components.WqOneHandedEnabled
import rebuild.shell.ui.main.composer.WqComposerDraft
import rebuild.shell.ui.main.composer.decodeComposerDraft
import rebuild.shell.ui.main.composer.encodeComposerDraft
import rebuild.shell.ui.main.model.WqAvatar
import rebuild.shell.ui.main.model.WqMainData
import rebuild.shell.ui.main.model.WqOutgoingPart
import rebuild.shell.ui.main.settings.LocalWqSettings
import rebuild.shell.ui.main.storage.wqCacheChatAsset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** 主界面 4 个顶层页（横向 Pager，Wear 官方 PagerScaffold + 页指示）。 */
enum class MainTab(val label: String, val icon: ImageVector) {
    Chats("聊天", WqIcons.ChatBubble),
    Contacts("好友群聊", WqIcons.Group),
    Qzone("QQ空间", WqIcons.Public),
    Me("我的", WqIcons.Person),
}

/** 主界面的一层详情页路由。 */
sealed interface MainDetail {
    data class Chat(val chatId: String, val returnTo: MainDetail? = null) : MainDetail
    data class Contact(val id: String, val returnTo: MainDetail? = null) : MainDetail
    data class QzonePost(val postId: String, val returnTo: MainDetail? = null) : MainDetail
    data object QzonePublish : MainDetail
    data class QzoneUserSpace(
        val uin: String,
        val name: String = "",
        val avatar: WqAvatar? = null,
        val returnTo: MainDetail? = null,
    ) : MainDetail
    data object QzoneNotifications : MainDetail
    data object About : MainDetail
    data object AccountManagement : MainDetail
    data object MyFavorites : MainDetail
    data object Settings : MainDetail
    data object Notifications : MainDetail
    data object AddFriend : MainDetail
}

/** 逐级返回目标（Qzone 嵌套：动态消息→对方空间→动态 等；其余详情返回 null=回到 Pager）。 */
private fun MainDetail.backTarget(): MainDetail? = when (this) {
    is MainDetail.Chat -> returnTo
    is MainDetail.Contact -> returnTo
    is MainDetail.QzonePost -> returnTo
    is MainDetail.QzoneUserSpace -> returnTo
    else -> null
}

/** 详情路由的可保存编码（rememberSaveable 用；URL 编码字段避免分隔符冲突；空串 = 无详情）。 */
private fun enc(s: String): String = java.net.URLEncoder.encode(s, "UTF-8")

private fun dec(s: String): String = java.net.URLDecoder.decode(s, "UTF-8")

internal fun MainDetail?.encodeToken(): String {
    val d = this ?: return ""
    return when (d) {
        is MainDetail.Chat -> "chat|${enc(d.chatId)}|${d.returnTo.encodeToken()}"
        is MainDetail.Contact -> "contact|${enc(d.id)}|${d.returnTo.encodeToken()}"
        is MainDetail.QzonePost -> "qpost|${enc(d.postId)}|${d.returnTo.encodeToken()}"
        MainDetail.QzonePublish -> "qpublish"
        is MainDetail.QzoneUserSpace -> "qspace|${enc(d.uin)}|${enc(d.name)}|" +
            "${enc(d.avatar?.text.orEmpty())}|${d.avatar?.seed ?: 0}|${if (d.avatar != null) 1 else 0}|" +
            "${d.returnTo.encodeToken()}"
        MainDetail.QzoneNotifications -> "qnotices"
        MainDetail.About -> "about"
        MainDetail.AccountManagement -> "accounts"
        MainDetail.MyFavorites -> "favorites"
        MainDetail.Settings -> "settings"
        MainDetail.Notifications -> "notifications"
        MainDetail.AddFriend -> "addfriend"
    }
}

internal fun String.decodeDetailToken(): MainDetail? {
    if (isEmpty()) return null
    val p = split("|")
    return when (p[0]) {
        // returnTo 链嵌在最后一段：把它之后的所有段重新拼回再递归解码（嵌套 token 自身也含 '|'）。
        "chat" -> MainDetail.Chat(dec(p[1]), p.drop(2).joinToString("|").decodeDetailToken())
        "contact" -> MainDetail.Contact(dec(p[1]), returnTo = p.drop(2).joinToString("|").decodeDetailToken())
        "qpost" -> MainDetail.QzonePost(dec(p[1]), p.drop(2).joinToString("|").decodeDetailToken())
        "qpublish" -> MainDetail.QzonePublish
        "qspace" -> MainDetail.QzoneUserSpace(
            uin = dec(p[1]),
            name = dec(p.getOrNull(2).orEmpty()),
            avatar = if (p.getOrNull(5) == "1") {
                WqAvatar(dec(p.getOrNull(3).orEmpty()), p.getOrNull(4)?.toIntOrNull() ?: 0)
            } else {
                null
            },
            returnTo = p.drop(6).joinToString("|").decodeDetailToken(),
        )
        "qnotices" -> MainDetail.QzoneNotifications
        "about" -> MainDetail.About
        "accounts" -> MainDetail.AccountManagement
        "favorites" -> MainDetail.MyFavorites
        "settings" -> MainDetail.Settings
        "notifications" -> MainDetail.Notifications
        "addfriend" -> MainDetail.AddFriend
        else -> null
    }
}

/**
 * 聊天草稿（chatId → WqComposerDraft：带 token 的文本 + 回复引用）的可保存 Saver。
 * 编码格式：count, [chatId, size, ...encodedDraft]...（全部字符串列表）。
 */
private val WqComposerDraftMapSaver = listSaver<Map<String, WqComposerDraft>, String>(
    save = { m ->
        buildList {
            add(m.size.toString())
            m.forEach { (chatId, draft) ->
                add(chatId)
                val enc = encodeComposerDraft(draft)
                add(enc.size.toString())
                addAll(enc)
            }
        }
    },
    restore = { list ->
        val out = LinkedHashMap<String, WqComposerDraft>()
        if (list.isNotEmpty()) {
            var i = 0
            val count = list.getOrNull(i)?.toIntOrNull() ?: 0
            i++
            repeat(count) {
                if (i < list.size) {
                    val chatId = list[i]
                    i++
                    val size = list.getOrNull(i)?.toIntOrNull() ?: 0
                    i++
                    val enc = list.subList(i, minOf(list.size, i + size))
                    i += size
                    out[chatId] = decodeComposerDraft(enc)
                }
            }
        }
        out
    },
)

/**
 * 主界面宿主（M2-1）：读取 WqBackend.main → 4 页 Pager；点条目进详情（AnimatedContent + BackHandler）。
 * 数据/动作全部经 WqBackend（demo=DemoBackend；整合包=EngineBackend）。
 */
@Composable
fun MainScreen(backend: WqBackend, onLogout: () -> Unit = {}) {
    val data by backend.main.collectAsState()
    // 详情路由存成可保存 token：界面重建/进程回收后回到原详情（嵌套 returnTo 链也保留）。
    var detailToken by rememberSaveable { mutableStateOf("") }
    val detail = detailToken.decodeDetailToken()
    val go: (MainDetail?) -> Unit = { detailToken = it.encodeToken() }
    // 聊天草稿按 chatId 保存（带 token 的文本 + 回复引用；返回聊天列表/重进聊天/进程重建后仍在；发送成功清空）。
    var chatDrafts by rememberSaveable(stateSaver = WqComposerDraftMapSaver) {
        mutableStateOf(emptyMap<String, WqComposerDraft>())
    }
    // 发布动态草稿（返回 QQ空间后仍在；发表成功清空）。
    var qzoneDraft by rememberSaveable { mutableStateOf("") }
    // 打开过信息页的会话（从信息页进个人资料/空间再返回时恢复信息页；重进聊天从列表/联系人入口清掉）。
    var chatInfoOpen by rememberSaveable { mutableStateOf(emptyList<String>()) }
    // 跨详情保留：当前 tab（pagerState）+ 好友群聊筛选。
    val pagerState = rememberPagerState(pageCount = { MainTab.entries.size })
    var contactFilter by rememberSaveable { mutableStateOf(ContactFilter.All) }
    val wqSettings = LocalWqSettings.current.settings
    val toast = LocalWqToast.current
    val context = LocalContext.current
    BackHandler(enabled = detail != null && !wqSettings.blockBackButton) {
        (detail as? MainDetail.Chat)?.let { chatInfoOpen = chatInfoOpen - it.chatId }
        go(detail?.backTarget())
    }
    // 「通用设置 → 返回时先回消息」：在其它顶层页（无详情）按系统返回时先切回聊天页。
    val scope = rememberCoroutineScope()
    BackHandler(
        enabled = detail == null && !wqSettings.blockBackButton && wqSettings.returnToChatsOnBack &&
            pagerState.currentPage != MainTab.Chats.ordinal,
    ) {
        scope.launch { pagerState.scrollToPage(MainTab.Chats.ordinal) }
    }

    // 进入聊天 → 该会话未读清零（M2-2）。
    LaunchedEffect(detail) {
        (detail as? MainDetail.Chat)?.let { backend.markChatRead(it.chatId) }
        if (detail == MainDetail.QzoneNotifications) backend.markQzoneNoticesRead()
    }

    AnimatedContent(
        targetState = detail,
        // 原版 1.8.7 主路由用 Wear Compose Navigation（rt8/CX）：进入二级页为
        // 右滑半宽 + 0.8 缩放入场 + 淡入（spring 0.8/300、1/500、1/1500），
        // 旧页 0.85 缩小 + 左滑半宽 + 淡出到 0.6（spring 1/150、0.8/200、1/1400）；
        // 返回时按同一组参数反向播放（旧页从左滑入，当前页向右滑出）。
        transitionSpec = {
            if (targetState != null) {
                (
                    slideInHorizontally(animationSpec = spring(dampingRatio = 0.8f, stiffness = 300f)) { it / 2 } +
                        scaleIn(initialScale = 0.8f, animationSpec = spring(dampingRatio = 1f, stiffness = 500f)) +
                        fadeIn(animationSpec = spring(dampingRatio = 1f, stiffness = 1500f))
                    ) togetherWith (
                    scaleOut(targetScale = 0.85f, animationSpec = spring(dampingRatio = 1f, stiffness = 150f)) +
                        slideOutHorizontally(animationSpec = spring(dampingRatio = 0.8f, stiffness = 200f)) { -it / 2 } +
                        fadeOut(targetAlpha = 0.6f, animationSpec = spring(dampingRatio = 1f, stiffness = 1400f))
                    )
            } else {
                (
                    slideInHorizontally(animationSpec = spring(dampingRatio = 0.8f, stiffness = 300f)) { -it / 2 } +
                        scaleIn(initialScale = 0.85f, animationSpec = spring(dampingRatio = 1f, stiffness = 150f)) +
                        fadeIn(initialAlpha = 0.6f, animationSpec = spring(dampingRatio = 1f, stiffness = 1400f))
                    ) togetherWith (
                    scaleOut(targetScale = 0.8f, animationSpec = spring(dampingRatio = 1f, stiffness = 500f)) +
                        slideOutHorizontally(animationSpec = spring(dampingRatio = 0.8f, stiffness = 200f)) { it / 2 } +
                        fadeOut(animationSpec = spring(dampingRatio = 1f, stiffness = 1500f))
                    )
            }
        },
        label = "MainDetail",
    ) { d ->
        WqOneHandedEnabled(enabled = d == detail) {
        when (d) {
            null -> MainTabs(
                data = data,
                pagerState = pagerState,
                contactFilter = contactFilter,
                onContactFilterChange = { contactFilter = it },
                onOpen = { target ->
                    if (target is MainDetail.Chat) chatInfoOpen = chatInfoOpen - target.chatId
                    go(target)
                },
                onPin = { backend.toggleChatPinned(it) },
                onMute = { backend.toggleChatMuted(it) },
                onMarkRead = { backend.markChatRead(it) },
                onMarkAllRead = { backend.markAllChatsRead() },
                onMuteContacts = { ids, muted -> backend.setContactsMuted(ids, muted) },
                onRemoveContacts = { ids -> backend.removeContacts(ids) },
                onToggleLike = { backend.toggleQzoneLike(it) },
                onLogout = onLogout,
                onOpenNotifications = { go(MainDetail.Notifications) },
                onOpenAddFriend = { go(MainDetail.AddFriend) },
            )

            is MainDetail.Chat -> {
                val chat = data.chats.firstOrNull { it.id == d.chatId }
                if (chat == null) {
                    MissingDetail("会话不存在了", onBack = { go(d.backTarget()) })
                } else {
                    val contact = data.contacts.firstOrNull { it.chatId == chat.id }
                    ChatDetailScreen(
                        chat = chat,
                        messages = data.messages[chat.id].orEmpty(),
                        onSend = { backend.sendChatMessage(chat.id, it) },
                        onBack = {
                            chatInfoOpen = chatInfoOpen - chat.id
                            go(d.backTarget())
                        },
                        stickers = data.stickers,
                        onSendSticker = { sticker ->
                            backend.sendChatSticker(chat.id, sticker)
                            scope.launch(Dispatchers.IO) { wqCacheChatAsset(context, chat.id, sticker.asset) }
                        },
                        draft = chatDrafts[chat.id] ?: WqComposerDraft(),
                        onDraftChange = { v ->
                            chatDrafts = if (v.isEmpty) chatDrafts - chat.id else chatDrafts + (chat.id to v)
                        },
                        onMarkRead = { backend.markChatRead(chat.id) },
                        galleryImages = data.galleryImages,
                        audioSamples = data.audioSamples,
                        onSendContent = { parts, reply ->
                            backend.sendChatContent(chat.id, parts, reply)
                            val media = parts.mapNotNull { p ->
                                when (p) {
                                    is WqOutgoingPart.Image -> p.asset
                                    is WqOutgoingPart.Sticker -> p.sticker.asset
                                    is WqOutgoingPart.Text -> null
                                }
                            }
                            if (media.isNotEmpty()) {
                                scope.launch(Dispatchers.IO) {
                                    media.forEach { wqCacheChatAsset(context, chat.id, it) }
                                }
                            }
                        },
                        onSendVoice = { voice, reply -> backend.sendChatVoice(chat.id, voice, reply) },
                        contact = contact,
                        initialPage = if (chat.id in chatInfoOpen) 1 else 0,
                        onInfoPageChanged = { open ->
                            chatInfoOpen = if (open) {
                                (chatInfoOpen + chat.id).distinct()
                            } else {
                                chatInfoOpen - chat.id
                            }
                        },
                        onOpenContactProfile = { id -> go(MainDetail.Contact(id, returnTo = d)) },
                        onOpenQzoneSpace = { uin, name, avatar ->
                            go(MainDetail.QzoneUserSpace(uin, name, avatar, returnTo = d))
                        },
                        onClearChatHistory = {
                            backend.clearChatLocalData(setOf(chat.id))
                            toast.show("已清空聊天记录")
                        },
                        onDeleteFriend = { id ->
                            backend.removeContacts(setOf(id))
                            toast.show("已删除好友")
                            chatInfoOpen = chatInfoOpen - chat.id
                            val target = d.backTarget()
                            go(if (target is MainDetail.Contact && target.id == id) target.backTarget() else target)
                        },
                    )
                }
            }

            is MainDetail.Contact -> {
                val contact = data.contacts.firstOrNull { it.id == d.id }
                if (contact == null) {
                    MissingDetail("联系人不存在了", onBack = { go(null) })
                } else {
                    ContactDetailScreen(
                        contact = contact,
                        onBack = { go(d.backTarget()) },
                        onMessage = { chatId ->
                            chatInfoOpen = chatInfoOpen - chatId
                            go(MainDetail.Chat(chatId, returnTo = d))
                        },
                    )
                }
            }

            is MainDetail.QzonePost -> {
                val post = data.posts.firstOrNull { it.id == d.postId }
                if (post == null) {
                    MissingDetail("动态不存在了", onBack = { go(d.backTarget()) })
                } else {
                    QzonePostDetailScreen(
                        post = post,
                        onBack = { go(d.backTarget()) },
                        onToggleLike = { backend.toggleQzoneLike(post.id) },
                    )
                }
            }

            MainDetail.QzonePublish -> QzonePublishScreen(
                onBack = { go(null) },
                draft = qzoneDraft,
                onDraftChange = { qzoneDraft = it },
                onPublish = { text ->
                    if (backend.publishQzonePost(text)) {
                        toast.show("发表成功")
                        qzoneDraft = ""
                        go(null)
                    } else {
                        toast.show("发表失败")
                    }
                },
            )

            is MainDetail.QzoneUserSpace -> {
                val me = data.me
                val isMe = d.uin == me.uin
                val name = d.name.ifBlank { if (isMe) me.nickname else "" }
                val avatar = d.avatar ?: if (isMe) me.avatar else WqAvatar(
                    text = name.take(1).ifEmpty { "?" },
                    seed = d.uin.hashCode(),
                )
                QzoneUserSpaceScreen(
                    uin = d.uin,
                    name = name,
                    avatar = avatar,
                    signature = if (isMe) me.signature else "",
                    posts = data.posts.filter { it.authorUin == d.uin },
                    onOpenPost = { postId -> go(MainDetail.QzonePost(postId, returnTo = d)) },
                    onToggleLike = { backend.toggleQzoneLike(it) },
                    onBack = { go(d.backTarget()) },
                )
            }

            MainDetail.QzoneNotifications -> QzoneNotificationsScreen(
                notices = data.qzoneNotices,
                onOpenActor = { n ->
                    go(MainDetail.QzoneUserSpace(
                        uin = n.actorUin,
                        name = n.actorName,
                        avatar = n.avatar,
                        returnTo = d,
                    ))
                },
                onReplyUnsupported = { toast.show("该消息暂不支持回复") },
                onBack = { go(null) },
            )

            MainDetail.About -> AboutScreen(onBack = { go(null) })
            MainDetail.AccountManagement -> AccountManagementScreen(
                accounts = data.accounts,
                currentUin = data.me.uin,
                onSwitch = { backend.switchAccount(it) },
                onDelete = { backend.deleteAccount(it) },
                onAdd = { toast.show("演示版本不支持添加账号") },
                onBack = { go(null) },
            )
            MainDetail.MyFavorites -> MyFavoritesScreen(
                favorites = data.favorites,
                onBack = { go(null) },
            )
            MainDetail.Settings -> SettingsScreen(
                contacts = data.contacts,
                chats = data.chats,
                messages = data.messages,
                onClearChatLocalData = { backend.clearChatLocalData(it) },
                onBack = { go(null) },
            )
            MainDetail.Notifications -> NotificationsScreen(
                notices = data.notifications,
                onMarkRead = { backend.markNoticeRead(it) },
                onMarkAllRead = { backend.markAllNoticesRead() },
                onHandle = { id, accept -> backend.handleNotice(id, accept) },
                onBack = { go(null) },
            )
            MainDetail.AddFriend -> AddFriendScreen(
                candidates = data.friendSuggestions,
                onSendRequest = { backend.sendFriendRequest(it) },
                onBack = { go(null) },
            )
        }
        }
    }
}

@Composable
private fun MainTabs(
    data: WqMainData,
    pagerState: PagerState,
    contactFilter: ContactFilter,
    onContactFilterChange: (ContactFilter) -> Unit,
    onOpen: (MainDetail) -> Unit,
    onPin: (String) -> Unit,
    onMute: (String) -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onMuteContacts: (Set<String>, Boolean) -> Unit,
    onRemoveContacts: (Set<String>) -> Unit,
    onToggleLike: (String) -> Unit,
    onLogout: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAddFriend: () -> Unit,
) {
    HorizontalPagerScaffold(
        pagerState = pagerState,
        modifier = Modifier.fillMaxSize(),
        // 复刻原版页点行为：bf8.a 传 x4a.b = spring(dampingRatio = 1f, stiffness = 400f) 作为页指示器动画规格，
        // 官方 AnimatedIndicator 在屏幕空闲约 2 秒后把页点淡出，翻页滚动时再淡入；
        // 默认 null 不启用淡入淡出（页点会常显）。
        pageIndicatorAnimationSpec = spring(dampingRatio = 1f, stiffness = 400f),
    ) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            WqOneHandedEnabled(
                enabled = pagerState.currentPage == page && !pagerState.isScrollInProgress,
            ) {
            when (MainTab.entries[page]) {
                MainTab.Chats -> ChatsPage(
                    data = data,
                    onOpenChat = { onOpen(MainDetail.Chat(it)) },
                    onPin = onPin,
                    onMute = onMute,
                    onMarkRead = onMarkRead,
                    onMarkAllRead = onMarkAllRead,
                    onOpenNotifications = onOpenNotifications,
                )
                MainTab.Contacts -> ContactsPage(
                    data = data,
                    filter = contactFilter,
                    onFilterChange = onContactFilterChange,
                    onOpenContact = { onOpen(MainDetail.Contact(it)) },
                    onOpenAddFriend = onOpenAddFriend,
                    onMuteContacts = onMuteContacts,
                    onRemoveContacts = onRemoveContacts,
                )
                MainTab.Qzone -> QzonePage(
                    data = data,
                    onOpen = onOpen,
                    onToggleLike = onToggleLike,
                )
                MainTab.Me -> MePage(
                    data = data,
                    onOpenFavorites = { onOpen(MainDetail.MyFavorites) },
                    onOpenAccountManagement = { onOpen(MainDetail.AccountManagement) },
                    onOpenSettings = { onOpen(MainDetail.Settings) },
                    onOpenAbout = { onOpen(MainDetail.About) },
                    onLogout = onLogout,
                )
            }
            }
        }
    }
}

@Composable
private fun MissingDetail(text: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 16.dp)) { WqBackEscapeChip(onBack) }
        Spacer(Modifier.height(16.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}
