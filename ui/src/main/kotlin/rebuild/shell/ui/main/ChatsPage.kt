package rebuild.shell.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqAvatar
import rebuild.shell.ui.main.components.WqEmptyState
import rebuild.shell.ui.main.components.WqListScaffold
import rebuild.shell.ui.main.components.WqMiniButton
import rebuild.shell.ui.main.components.WqOptionRow
import rebuild.shell.ui.main.components.WqPageHeader
import rebuild.shell.ui.main.components.WqRoundBottomPadding
import rebuild.shell.ui.main.components.WqRoundTopWithCapsule
import rebuild.shell.ui.main.components.WqTopCapsule
import rebuild.shell.ui.main.components.WqUnreadBadge
import rebuild.shell.ui.main.components.rememberWqRoundScalingListState
import rebuild.shell.ui.main.components.wqScreenHorizontalPadding
import rebuild.shell.ui.main.model.WqChatSummary
import rebuild.shell.ui.main.model.WqMainData
import rebuild.shell.ui.main.settings.LocalWqSettings

/** ① 聊天：会话列表（置顶在前；未读/静音/时间；长按→置顶/免打扰/标为已读）。 */
@Composable
fun ChatsPage(
    data: WqMainData,
    onOpenChat: (String) -> Unit,
    onPin: (String) -> Unit = {},
    onMute: (String) -> Unit = {},
    onMarkRead: (String) -> Unit = {},
    onMarkAllRead: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
) {
    val chats = data.chats
    val unreadTotal = chats.sumOf { it.unread }
    val hasUnreadNotice = data.notifications.any { it.unread }
    var actionChat by remember { mutableStateOf<WqChatSummary?>(null) }
    val listState = rememberWqRoundScalingListState()
    val horizontalPadding = wqScreenHorizontalPadding()

    val blockBack = LocalWqSettings.current.settings.blockBackButton
    BackHandler(enabled = actionChat != null && !blockBack) { actionChat = null }

    WqListScaffold(listState) { _ ->
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            // 水平边距 = 原版 r7a 默认（屏宽 5.2%）；顶部仍是圆屏安全留白（胶囊在首项时标题需再往下）。
            contentPadding = PaddingValues(
                start = horizontalPadding,
                end = horizontalPadding,
                top = WqRoundTopWithCapsule,
                bottom = WqRoundBottomPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            autoCentering = null, // 同原版：顶部对齐滚动，不把页头滚到中心
        ) {
            // 顶部小胶囊（M2-4，仿原版 home_header）：通知铃铛；作为列表首项，随列表滚动/缩放。
            item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    WqTopCapsule(
                        icon = WqIcons.Notifications,
                        contentDescription = if (hasUnreadNotice) "通知，有未读通知" else "通知",
                        unread = hasUnreadNotice,
                        onClick = onOpenNotifications,
                    )
                }
            }
            item {
                WqPageHeader("聊天") {
                    if (unreadTotal > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            WqMiniButton("全部已读") { onMarkAllRead() }
                            WqUnreadBadge(unreadTotal)
                        }
                    }
                }
            }
            if (chats.isEmpty()) {
                item { WqEmptyState("暂无会话，去看看好友吧", WqIcons.ChatBubble) }
            }
            items(chats, key = { it.id }) { c ->
                ConversationRow(
                    c = c,
                    onClick = { onOpenChat(c.id) },
                    onLongClick = { actionChat = c },
                )
            }
        }

        actionChat?.let { c ->
            ChatActionMenu(
                chat = c,
                onDismiss = { actionChat = null },
                onPin = { onPin(c.id) },
                onMute = { onMute(c.id) },
                onMarkRead = { onMarkRead(c.id) },
            )
        }
    }
}

@Composable
private fun ConversationRow(c: WqChatSummary, onClick: () -> Unit, onLongClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
            .background(cs.surfaceContainerLow)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WqAvatar(c.avatar, 38.dp)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    c.title,
                    color = cs.onSurface,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (c.pinned) {
                    Spacer(Modifier.width(2.dp))
                    Icon(WqIcons.PushPin, contentDescription = "已置顶", tint = cs.primary, modifier = Modifier.size(12.dp))
                }
            }
            Text(
                c.preview,
                color = cs.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(6.dp))
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(c.timeLabel, color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall, maxLines = 1)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                // 免打扰图标始终显示（即使有未读 badge 也同时可见）。
                if (c.muted) {
                    Icon(WqIcons.NotificationsOff, contentDescription = "已静音", tint = cs.onSurfaceVariant, modifier = Modifier.size(13.dp))
                }
                if (c.unread > 0) WqUnreadBadge(c.unread)
            }
        }
    }
}

/**
 * 长按会话的动作页 —— 对齐原版 `jn6.a`（全屏列表 + `p11.b` 选项行）：
 * 顶部居中 primary 会话名；置顶 / 免打扰 / 标为已读 / 取消 均为 52dp 全胶囊行。
 * 关闭方式：返回键/右滑（ChatsPage 的 BackHandler，受屏蔽返回键设置约束）或「取消」行。
 */
@Composable
private fun ChatActionMenu(
    chat: WqChatSummary,
    onDismiss: () -> Unit,
    onPin: () -> Unit,
    onMute: () -> Unit,
    onMarkRead: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    WqListScaffold(listState, modifier = Modifier.background(cs.background)) { _ ->
        val horizontalPadding = wqScreenHorizontalPadding()
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = horizontalPadding, end = horizontalPadding, top = 30.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            autoCentering = null,
        ) {
            item(key = "chat_action_header") {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        chat.title,
                        color = cs.primary,
                        style = MaterialTheme.typography.titleSmall,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            item(key = "chat_action_pin") {
                WqOptionRow(
                    title = if (chat.pinned) "取消置顶" else "置顶",
                    icon = WqIcons.PushPin,
                    modifier = Modifier.clickable { onPin(); onDismiss() },
                )
            }
            item(key = "chat_action_mute") {
                WqOptionRow(
                    title = if (chat.muted) "取消免打扰" else "免打扰",
                    icon = WqIcons.NotificationsOff,
                    modifier = Modifier.clickable { onMute(); onDismiss() },
                )
            }
            if (chat.unread > 0) {
                item(key = "chat_action_read") {
                    WqOptionRow(
                        title = "标为已读",
                        icon = WqIcons.Check,
                        modifier = Modifier.clickable { onMarkRead(); onDismiss() },
                    )
                }
            }
            item(key = "chat_action_cancel") {
                WqOptionRow(
                    title = "取消",
                    icon = WqIcons.Close,
                    modifier = Modifier.clickable(onClick = onDismiss),
                )
            }
        }
    }
}
