package rebuild.shell.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.LocalWqToast
import rebuild.shell.ui.main.components.WqActionRow
import rebuild.shell.ui.main.components.WqAvatar
import rebuild.shell.ui.main.components.WqEdgeScaffold
import rebuild.shell.ui.main.model.ChatKind
import rebuild.shell.ui.main.model.WqChatSummary
import rebuild.shell.ui.main.model.WqContact
import rebuild.shell.ui.main.settings.LocalWqSettings
import rebuild.shell.ui.main.model.WqAvatar as WqAvatarModel

/** 信息页的二次确认弹窗（标题 / 正文对齐原版 us1.d + rkd.a）。 */
private enum class ChatInfoDialog(val title: String, val text: String) {
    DeleteFriend("删除好友", "确定删除该好友？"),
    ClearHistory("清空聊天记录？", "清空后聊天记录将无法恢复，确定继续吗？"),
    VoiceCall("发起语音通话", "确认发起语音通话？"),
    VideoCall("发起视频通话", "确认发起视频通话？"),
}

private fun chatInfoActionIcon(action: ChatInfoAction): ImageVector = when (action) {
    ChatInfoAction.SearchMessages -> WqIcons.Search
    ChatInfoAction.SummaryHistory -> WqIcons.Summarize
    ChatInfoAction.ContactProfile -> WqIcons.Person
    ChatInfoAction.QzoneSpace -> WqIcons.Public
    ChatInfoAction.VoiceCall -> WqIcons.Call
    ChatInfoAction.VideoCall -> WqIcons.Videocam
    ChatInfoAction.DeleteFriend -> WqIcons.PersonRemove
    ChatInfoAction.GroupMembers -> WqIcons.Group
    ChatInfoAction.GroupAnnouncements -> WqIcons.Campaign
    ChatInfoAction.Essences -> WqIcons.Star
    ChatInfoAction.GroupSettings -> WqIcons.Settings
    ChatInfoAction.ClearHistory -> WqIcons.DeleteSweep
}

/**
 * 聊天信息页（原版 1.8.7 `us1.d`，作为聊天页左滑的第 2 页）：
 * - 顶部 60dp 头像 + 名称 + 「QQ号/群号 uin」；
 * - 下方每行一张深色圆角卡片（圆底图标 + 标题 + 副标题 + chevron）；
 * - 使用 [WqEdgeScaffold] 默认回顶 EdgeButton（[WqIcons.KeyboardArrowUp]，点击回顶）与
 *   内建 Wear OS 7 单手滚动手势/滚动指示器（由外层按当前页门控 `WqOneHandedEnabled`）。
 */
@Composable
fun ChatInfoPage(
    chat: WqChatSummary,
    contact: WqContact?,
    listState: ScalingLazyListState,
    onOpenContactProfile: (String) -> Unit,
    onOpenQzoneSpace: (uin: String, name: String, avatar: WqAvatarModel) -> Unit,
    onClearChatHistory: () -> Unit,
    onDeleteFriend: (String) -> Unit,
) {
    val toast = LocalWqToast.current
    val wqSettings = LocalWqSettings.current.settings
    val subtitleMode = chatInfoSubtitleMode(wqSettings.infoSubtitleWrap)
    var dialog by remember { mutableStateOf<ChatInfoDialog?>(null) }
    val rows = remember(chat.kind) { chatInfoRows(chat.kind) }
    val cs = MaterialTheme.colorScheme
    WqEdgeScaffold(
        listState = listState,
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "chat_info_header") {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                WqAvatar(chat.avatar, 60.dp)
                Text(
                    chat.title,
                    color = cs.onSurface,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    chatInfoNumberText(chat.kind, chat.uin),
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        items(rows, key = { it.action.name }) { row ->
            WqActionRow(
                icon = chatInfoActionIcon(row.action),
                title = row.title,
                subtitle = row.subtitle,
                subtitleMarquee = subtitleMode == ChatInfoSubtitleMode.Scroll,
                subtitleWrap = subtitleMode == ChatInfoSubtitleMode.Wrap,
                titleStyle = MaterialTheme.typography.titleMedium,
                subtitleStyle = MaterialTheme.typography.bodySmall,
                onClick = {
                    when (row.action) {
                        ChatInfoAction.SearchMessages -> toast.show("查找聊天记录为演示")
                        ChatInfoAction.SummaryHistory ->
                            toast.show(if (chat.kind == ChatKind.Group) "AI 总结为演示" else "总结历史为演示")
                        ChatInfoAction.ContactProfile ->
                            contact?.let { onOpenContactProfile(it.id) } ?: toast.show("未找到联系人资料")
                        ChatInfoAction.QzoneSpace -> onOpenQzoneSpace(chat.uin, chat.title, chat.avatar)
                        ChatInfoAction.VoiceCall -> dialog = ChatInfoDialog.VoiceCall
                        ChatInfoAction.VideoCall -> dialog = ChatInfoDialog.VideoCall
                        ChatInfoAction.DeleteFriend -> dialog = ChatInfoDialog.DeleteFriend
                        ChatInfoAction.GroupMembers -> toast.show("群成员列表为演示")
                        ChatInfoAction.GroupAnnouncements -> toast.show("群公告为演示")
                        ChatInfoAction.Essences -> toast.show("精华消息为演示")
                        ChatInfoAction.GroupSettings -> toast.show("群设置为演示")
                        ChatInfoAction.ClearHistory -> dialog = ChatInfoDialog.ClearHistory
                    }
                },
            )
        }
    }

    val d = dialog
    if (d != null) {
        AlertDialog(
            visible = true,
            onDismissRequest = { dialog = null },
            title = { Text(d.title) },
            text = { Text(d.text) },
            confirmButton = {
                AlertDialogDefaults.ConfirmButton(onClick = {
                    dialog = null
                    when (d) {
                        ChatInfoDialog.DeleteFriend -> {
                            val id = contact?.id
                            if (id != null) onDeleteFriend(id) else toast.show("未找到联系人资料")
                        }
                        ChatInfoDialog.ClearHistory -> onClearChatHistory()
                        ChatInfoDialog.VoiceCall -> toast.show("语音通话为演示")
                        ChatInfoDialog.VideoCall -> toast.show("视频通话为演示")
                    }
                })
            },
            dismissButton = { AlertDialogDefaults.DismissButton(onClick = { dialog = null }) },
        )
    }
}
