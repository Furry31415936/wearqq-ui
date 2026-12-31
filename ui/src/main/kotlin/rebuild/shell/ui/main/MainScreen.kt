package rebuild.shell.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.pager.HorizontalPager
import androidx.wear.compose.foundation.pager.PagerState
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.material3.HorizontalPagerScaffold
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.backend.WqBackend
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqBackButton
import rebuild.shell.ui.main.components.LocalWqToast
import rebuild.shell.ui.main.model.WqAvatar
import rebuild.shell.ui.main.model.WqMainData
import rebuild.shell.ui.main.settings.LocalWqSettings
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
    data class Chat(val chatId: String) : MainDetail
    data class Contact(val id: String) : MainDetail
    data class QzonePost(val postId: String, val returnTo: MainDetail? = null) : MainDetail
    data object QzonePublish : MainDetail
    data class QzoneUserSpace(
        val uin: String,
        val name: String = "",
        val avatar: WqAvatar? = null,
        val returnTo: MainDetail? = null,
    ) : MainDetail
    data object QzoneNotifications : MainDetail
    data object Statements : MainDetail
    data object Settings : MainDetail
    data object Notifications : MainDetail
    data object AddFriend : MainDetail
}

/** 逐级返回目标（Qzone 嵌套：动态消息→对方空间→动态 等；其余详情返回 null=回到 Pager）。 */
private fun MainDetail.backTarget(): MainDetail? = when (this) {
    is MainDetail.QzonePost -> returnTo
    is MainDetail.QzoneUserSpace -> returnTo
    else -> null
}

/**
 * 主界面宿主（M2-1）：读取 WqBackend.main → 4 页 Pager；点条目进详情（AnimatedContent + BackHandler）。
 * 数据/动作全部经 WqBackend（demo=DemoBackend；整合包=EngineBackend）。
 */
@Composable
fun MainScreen(backend: WqBackend, onLogout: () -> Unit = {}) {
    val data by backend.main.collectAsState()
    var detail by remember { mutableStateOf<MainDetail?>(null) }
    // 跨详情保留：当前 tab（pagerState）+ 好友群聊筛选。
    val pagerState = rememberPagerState(pageCount = { MainTab.entries.size })
    var contactFilter by remember { mutableStateOf(ContactFilter.All) }
    val wqSettings = LocalWqSettings.current.settings
    val toast = LocalWqToast.current
    BackHandler(enabled = detail != null && !wqSettings.blockBackButton) { detail = detail?.backTarget() }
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
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "MainDetail",
    ) { d ->
        when (d) {
            null -> MainTabs(
                data = data,
                pagerState = pagerState,
                contactFilter = contactFilter,
                onContactFilterChange = { contactFilter = it },
                onOpen = { detail = it },
                onPin = { backend.toggleChatPinned(it) },
                onMute = { backend.toggleChatMuted(it) },
                onMarkRead = { backend.markChatRead(it) },
                onMarkAllRead = { backend.markAllChatsRead() },
                onToggleLike = { backend.toggleQzoneLike(it) },
                onLogout = onLogout,
                onOpenNotifications = { detail = MainDetail.Notifications },
                onOpenAddFriend = { detail = MainDetail.AddFriend },
            )

            is MainDetail.Chat -> {
                val chat = data.chats.firstOrNull { it.id == d.chatId }
                if (chat == null) {
                    MissingDetail("会话不存在了", onBack = { detail = null })
                } else {
                    ChatDetailScreen(
                        chat = chat,
                        messages = data.messages[chat.id].orEmpty(),
                        onSend = { backend.sendChatMessage(chat.id, it) },
                        onBack = { detail = null },
                        stickers = data.stickers,
                        onSendSticker = { backend.sendChatSticker(chat.id, it) },
                    )
                }
            }

            is MainDetail.Contact -> {
                val contact = data.contacts.firstOrNull { it.id == d.id }
                if (contact == null) {
                    MissingDetail("联系人不存在了", onBack = { detail = null })
                } else {
                    ContactDetailScreen(
                        contact = contact,
                        onBack = { detail = null },
                        onMessage = { chatId -> detail = MainDetail.Chat(chatId) },
                    )
                }
            }

            is MainDetail.QzonePost -> {
                val post = data.posts.firstOrNull { it.id == d.postId }
                if (post == null) {
                    MissingDetail("动态不存在了", onBack = { detail = d.backTarget() })
                } else {
                    QzonePostDetailScreen(
                        post = post,
                        onBack = { detail = d.backTarget() },
                        onToggleLike = { backend.toggleQzoneLike(post.id) },
                    )
                }
            }

            MainDetail.QzonePublish -> QzonePublishScreen(
                onBack = { detail = null },
                onPublish = { text ->
                    if (backend.publishQzonePost(text)) {
                        toast.show("发表成功")
                        detail = null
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
                    onOpenPost = { postId -> detail = MainDetail.QzonePost(postId, returnTo = d) },
                    onToggleLike = { backend.toggleQzoneLike(it) },
                    onBack = { detail = d.backTarget() },
                )
            }

            MainDetail.QzoneNotifications -> QzoneNotificationsScreen(
                notices = data.qzoneNotices,
                onOpenActor = { n ->
                    detail = MainDetail.QzoneUserSpace(
                        uin = n.actorUin,
                        name = n.actorName,
                        avatar = n.avatar,
                        returnTo = d,
                    )
                },
                onReplyUnsupported = { toast.show("该消息暂不支持回复") },
                onBack = { detail = null },
            )

            MainDetail.Statements -> StatementsDetailScreen(onBack = { detail = null })
            MainDetail.Settings -> SettingsScreen(
                contacts = data.contacts,
                chats = data.chats,
                onBack = { detail = null },
            )
            MainDetail.Notifications -> NotificationsScreen(
                notices = data.notifications,
                onMarkRead = { backend.markNoticeRead(it) },
                onMarkAllRead = { backend.markAllNoticesRead() },
                onHandle = { id, accept -> backend.handleNotice(id, accept) },
                onBack = { detail = null },
            )
            MainDetail.AddFriend -> AddFriendScreen(
                candidates = data.friendSuggestions,
                onSendRequest = { backend.sendFriendRequest(it) },
                onBack = { detail = null },
            )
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
    onToggleLike: (String) -> Unit,
    onLogout: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAddFriend: () -> Unit,
) {
    HorizontalPagerScaffold(pagerState = pagerState, modifier = Modifier.fillMaxSize()) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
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
                )
                MainTab.Qzone -> QzonePage(
                    data = data,
                    onOpen = onOpen,
                    onToggleLike = onToggleLike,
                )
                MainTab.Me -> MePage(
                    data = data,
                    onOpenStatements = { onOpen(MainDetail.Statements) },
                    onOpenSettings = { onOpen(MainDetail.Settings) },
                    onLogout = onLogout,
                )
            }
        }
    }
}

@Composable
private fun MissingDetail(text: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 16.dp)) { WqBackButton(onBack) }
        Spacer(Modifier.height(16.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}
