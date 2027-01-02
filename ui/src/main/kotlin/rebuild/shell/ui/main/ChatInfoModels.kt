package rebuild.shell.ui.main

import rebuild.shell.ui.main.model.ChatKind

/**
 * 聊天信息页的行动作（与原版 1.8.7 `us1.d` 信息页逐行对应）。
 * 图标映射在 UI 层按 action 提供，模型保持纯 Kotlin 便于单测。
 */
enum class ChatInfoAction {
    SearchMessages,
    SummaryHistory,
    ContactProfile,
    QzoneSpace,
    VoiceCall,
    VideoCall,
    DeleteFriend,
    GroupMembers,
    GroupAnnouncements,
    Essences,
    GroupSettings,
    ClearHistory,
}

/** 信息页一行：标题 + 副标题（文案对齐原版 us1.d）。 */
data class ChatInfoRow(
    val action: ChatInfoAction,
    val title: String,
    val subtitle: String,
)

/** 信息页头部号码行：好友「QQ号 uin」、群聊「群号 uin」，空值显示「暂未获取」（原版 us1.b）。 */
fun chatInfoNumberText(kind: ChatKind, uin: String): String =
    (if (kind == ChatKind.Group) "群号" else "QQ号") + " " + uin.ifBlank { "暂未获取" }

/** 信息页行副标题的显示方式：原版单行滚动（Scroll）或可选的换行样式（Wrap）。 */
enum class ChatInfoSubtitleMode { Scroll, Wrap }

/** 显示设置「信息页副标题换行」开关 → 副标题显示方式；默认（关闭）走原版滚动。 */
fun chatInfoSubtitleMode(wrapEnabled: Boolean): ChatInfoSubtitleMode =
    if (wrapEnabled) ChatInfoSubtitleMode.Wrap else ChatInfoSubtitleMode.Scroll

/** 原版 us1.d 的行顺序与文案：好友 8 行、群聊 7 行。 */
fun chatInfoRows(kind: ChatKind): List<ChatInfoRow> = when (kind) {
    ChatKind.Friend -> listOf(
        ChatInfoRow(ChatInfoAction.SearchMessages, "查找聊天记录", "按消息类别或关键词查找"),
        ChatInfoRow(ChatInfoAction.SummaryHistory, "总结历史", "查看该会话的 AI 总结记录"),
        ChatInfoRow(ChatInfoAction.ContactProfile, "个人资料", "查看对方的详细资料"),
        ChatInfoRow(ChatInfoAction.QzoneSpace, "TA 的空间", "查看对方的 QQ 空间"),
        ChatInfoRow(ChatInfoAction.VoiceCall, "语音通话", "使用 QQ 音视频服务呼叫"),
        ChatInfoRow(ChatInfoAction.VideoCall, "视频通话", "开启摄像头与对方通话"),
        ChatInfoRow(ChatInfoAction.DeleteFriend, "删除好友", "解除好友关系"),
        ChatInfoRow(ChatInfoAction.ClearHistory, "清空聊天记录", "删除该会话中的全部聊天记录"),
    )
    ChatKind.Group -> listOf(
        ChatInfoRow(ChatInfoAction.SearchMessages, "查找聊天记录", "按消息类别或关键词查找"),
        ChatInfoRow(ChatInfoAction.SummaryHistory, "AI总结", "新建总结或查看历史记录"),
        ChatInfoRow(ChatInfoAction.GroupMembers, "群成员列表", "查看成员与资料"),
        ChatInfoRow(ChatInfoAction.GroupAnnouncements, "群公告", "查看群内公告"),
        ChatInfoRow(ChatInfoAction.Essences, "精华消息", "查看群内精选内容"),
        ChatInfoRow(ChatInfoAction.GroupSettings, "群设置", "置顶、免打扰与群聊管理"),
        ChatInfoRow(ChatInfoAction.ClearHistory, "清空聊天记录", "删除该会话中的全部聊天记录"),
    )
}
