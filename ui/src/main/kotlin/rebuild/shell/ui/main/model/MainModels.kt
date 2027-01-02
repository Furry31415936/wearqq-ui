package rebuild.shell.ui.main.model

import androidx.compose.runtime.Immutable

/** 会话类型（与内核无关的 UI 模型，由 WqBackend 适配）。 */
enum class ChatKind { Friend, Group }

/**
 * 头像：有 [image]（APK assets 下的相对路径，如 avatars/lin.png）时由 Coil 3 从本地 asset 加载；
 * 否则回退自研首字占位（seed 在 theme 的 tonal 容器色里轮换底色，text 是首字）。
 */
@Immutable
data class WqAvatar(
    val text: String,
    val seed: Int,
    /** APK assets 相对路径（如 avatars/lin.png）。 */
    val image: String? = null,
    /** 非 assets 的本地/内容 URI（内核返回的头像）；优先级低于 image。 */
    val uri: String? = null,
)

@Immutable
data class WqChatSummary(
    val id: String,
    val title: String,
    val preview: String,
    val timeLabel: String,
    val unread: Int = 0,
    val pinned: Boolean = false,
    val muted: Boolean = false,
    val kind: ChatKind = ChatKind.Friend,
    val avatar: WqAvatar,
    /** 好友 = QQ号，群聊 = 群号（聊天信息页头部显示；空值显示「暂未获取」）。 */
    val uin: String = "",
)

enum class ContactKind { Friend, Group }

@Immutable
data class WqContact(
    val id: String,
    val name: String,
    val subtitle: String,
    val kind: ContactKind,
    val online: Boolean = false,
    val memberCount: Int? = null,
    /** 免打扰（M3.2 联系人多选：批量静音）；与关联会话的 muted 由 WqBackend 保持同步。 */
    val muted: Boolean = false,
    val avatar: WqAvatar,
    /** 与之对应的会话 id（没有可为 null，用于「发消息」入口）。 */
    val chatId: String? = null,
)

/**
 * 多账号登录列表（原版「账号管理」o6）：uin 与 [WqMainData.me] 的 uin 相等者为当前账号。
 */
@Immutable
data class WqAccount(
    val uin: String,
    val nickname: String,
    val signature: String = "",
    val avatar: WqAvatar,
)

/** 收藏类型（原版 s24：文字 / 链接 / 图片 / 位置 / 视频 / 文件 / 语音 / 聊天记录 / 其他）。 */
enum class WqFavoriteType(val label: String) {
    Text("文字"),
    Link("链接"),
    Gallery("图片"),
    Location("位置"),
    Video("视频"),
    File("文件"),
    Audio("语音"),
    RichMedia("聊天记录"),
    Other("其他"),
}

/**
 * 我的收藏条目（原版 p24 FavoriteItem 的精简 UI 模型）：
 * images 为本包 assets 相对路径（如 photos/river.jpg）；collectedAtMillis 用于本地时间显示（MM-dd HH:mm）。
 */
@Immutable
data class WqFavorite(
    val id: String,
    val type: WqFavoriteType,
    val title: String,
    val summary: String = "",
    val source: String = "",
    val collectedAtMillis: Long,
    val images: List<String> = emptyList(),
    val linkUrl: String? = null,
    val starred: Boolean = false,
)

@Immutable
data class WqQzonePost(
    val id: String,
    val author: String,
    val authorUin: String,
    val content: String,
    val timeLabel: String,
    val imageCount: Int = 0,
    val likes: Int = 0,
    val comments: Int = 0,
    val likedByMe: Boolean = false,
    val avatar: WqAvatar,
    /** 动态附带的示例图片（assets 相对路径）；为空时按 imageCount 画占位块。 */
    val images: List<String> = emptyList(),
)

/**
 * QQ空间互动消息（仿原版 fa9 / QzoneNotifyItem 的精简 UI 模型）。
 * action 形如「赞了你的动态」「评论了你的动态」；text 为评论内容（点赞可为空）。
 */
@Immutable
data class WqQzoneNotice(
    val id: String,
    val actorUin: String,
    val actorName: String,
    val action: String,
    val text: String = "",
    val timeLabel: String,
    val unread: Boolean = false,
    val avatar: WqAvatar,
)

@Immutable
data class WqMe(
    val uin: String,
    val nickname: String,
    val signature: String,
    val avatar: WqAvatar,
)

@Immutable
data class WqChatMessage(
    val id: String,
    val fromMe: Boolean,
    val senderName: String,
    val text: String,
    val timeLabel: String,
    /** 动态表情消息（GIF 贴纸）；非空时气泡渲染动画表情而非纯文本。 */
    val sticker: WqSticker? = null,
    /** 静态图片消息（assets 相对路径，如 photos/cover.jpg）；由 Coil 3 从本地 asset 加载。 */
    val image: String? = null,
    /** 语音消息（真实录音或「插入语音文件」的示例音频）：时长 + 录音音量采样（0..1）。 */
    val voice: WqVoiceMessage? = null,
    /** 回复引用（原版发消息页的回复卡片）：被回复消息的发送者与摘要。 */
    val reply: WqReplyRef? = null,
    /** 发送者 uin（内核映射用；demo 可为空）。 */
    val senderUin: String? = null,
    /** 与联系人/用户空间资料卡同源的头像对象；空时 UI 才按发送者名回退。 */
    val senderAvatar: WqAvatar? = null,
)

/**
 * 一条语音消息。durationMs 为录音时长（毫秒）；amplitudes 为全程音量采样（0..1，约每 100ms 一个），
 * 气泡里按原版取最后 17 根（不足前补 0.08）绘制波形。transcript 为演示转写文本（可空）。
 */
@Immutable
data class WqVoiceMessage(
    val durationMs: Int,
    val amplitudes: List<Float> = emptyList(),
    val transcript: String? = null,
)

/** 回复引用（原版 t91.c 的回复卡片数据）：被回复消息的发送者与摘要。 */
@Immutable
data class WqReplyRef(
    val senderName: String,
    val text: String,
)

/**
 * 发消息页待发送内容的组成（按输入顺序）：文本段 / 图片 / 动态表情。
 * 由 ComposerModels 的 buildComposerParts 从带 PUA token 的输入文本生成。
 */
sealed interface WqOutgoingPart {
    @Immutable
    data class Text(val text: String) : WqOutgoingPart

    @Immutable
    data class Image(val asset: String) : WqOutgoingPart

    @Immutable
    data class Sticker(val sticker: WqSticker) : WqOutgoingPart
}

/**
 * 「插入语音文件」页的示例音频（演示包内置 WAV，位于 assets/audio/）。
 * sizeBytes 用于显示「m:ss · KB/MB」；amplitudes 为 17 根波形（来自生成脚本写入的元数据）。
 */
@Immutable
data class WqAudioSample(
    val id: String,
    val title: String,
    val asset: String,
    val durationMs: Int,
    val sizeBytes: Int,
    val amplitudes: List<Float> = emptyList(),
)

/**
 * 动态表情（GIF 贴纸）。asset 为 APK assets 下的相对路径（如 stickers/wq_heart.gif），
 * 由 Coil 3 AsyncImage 解码播放（对齐 1.8.2 聊天图片走 Coil AsyncImage / AsyncImagePainter 的路径，
 * 见 unpack/report/anim-182-vs-185.md）。
 */
@Immutable
data class WqSticker(
    val id: String,
    val asset: String,
    val description: String,
    val aspectRatio: Float = 1f,
)

/** 通知类型（M2-4：通知中心，仿原版 notificationMenu 的好友通知/群通知）。 */
enum class WqNoticeKind { FriendRequest, GroupInvite }

/**
 * 一条通知（好友申请 / 群通知）。
 * handled=false 为待处理；accepted=null 表示待处理，true/false 表示已同意/已拒绝。
 */
@Immutable
data class WqNotice(
    val id: String,
    val kind: WqNoticeKind,
    val title: String,        // 「好友通知」/「群通知」
    val sender: String,       // 申请人 / 群名
    val text: String,         // 「请求加为好友」/「申请加入群聊…」
    val timeLabel: String,
    val unread: Boolean = false,
    val handled: Boolean = false,
    val accepted: Boolean? = null,
    val avatar: WqAvatar? = null,
)

/** 添加好友页的候选账号（Demo：本地合成数据；搜索/添加都为客户端模拟）。 */
@Immutable
data class WqFriendCandidate(
    val id: String,
    val name: String,
    val uin: String,
    val subtitle: String,
    val avatar: WqAvatar,
    val requested: Boolean = false,
)

/** 主界面一次性数据快照（由 WqBackend.main 提供；未接内核时为空）。 */
@Immutable
data class WqMainData(
    val chats: List<WqChatSummary> = emptyList(),
    val contacts: List<WqContact> = emptyList(),
    val posts: List<WqQzonePost> = emptyList(),
    val qzoneNotices: List<WqQzoneNotice> = emptyList(),
    val me: WqMe = WqMe(uin = "", nickname = "", signature = "", avatar = WqAvatar("?", 0)),
    /** 动态表情面板可用的贴纸（本演示包内置 3 个原创 GIF，位于 assets/stickers/）。 */
    val stickers: List<WqSticker> = emptyList(),
    val messages: Map<String, List<WqChatMessage>> = emptyMap(),
    val notifications: List<WqNotice> = emptyList(),
    val friendSuggestions: List<WqFriendCandidate> = emptyList(),
    /** 发消息页「图片」选择页可用的内置示例图片（assets 相对路径）。 */
    val galleryImages: List<String> = emptyList(),
    /** 「插入语音文件」页可用的内置示例音频。 */
    val audioSamples: List<WqAudioSample> = emptyList(),
    /** 多账号登录列表（「我的 → 账号管理」；当前账号 = me.uin）。 */
    val accounts: List<WqAccount> = emptyList(),
    /** 「我的 → 我的收藏」条目（本地示例数据；空列表显示空态）。 */
    val favorites: List<WqFavorite> = emptyList(),
) {
    companion object {
        val Empty = WqMainData()
    }
}
