package rebuild.shell.ui.backend

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import rebuild.shell.ui.main.model.WqMainData
import rebuild.shell.ui.main.model.WqOutgoingPart
import rebuild.shell.ui.main.model.WqReplyRef
import rebuild.shell.ui.main.model.WqSticker
import rebuild.shell.ui.main.model.WqVoiceMessage

/**
 * UI ↔ QQ 内核（QQ 协议/业务引擎）的唯一出接口。
 *
 * - UI 模块（:ui）只依赖本接口，不引用 rebuild.shell.engine / cfd / fl6 等内核类。
 * - 独立 UI dev 包（无内核）：DemoBackend（合成示例数据，可交互）。
 * - 整合包（原版 APK + 注入壳 dex）：EngineBackend（反射 EngineBridge；主界面数据待 M2-2 接 cfd）。
 * - 后续登录态、会话数据、发送消息等全部从这里扩接口；UI 不感知内核是否在位。
 */
interface WqBackend {
    /** 内核类是否可加载（M1-A 锚点探测；dev 包恒 false）。 */
    fun classExists(fqcn: String): Boolean

    /** 主界面数据流（M2）。demo = 本地示例状态；engine 后续由 cfd/mgd 的 StateFlow 派生。 */
    val main: StateFlow<WqMainData>

    // —— 预留内核动作（M2-2 才接实现；demo 在本地模拟）——
    /** 刷新主界面数据。 */
    fun refreshMain() {}
    /** 置顶 / 取消置顶会话。 */
    fun toggleChatPinned(chatId: String) {}
    /** 免打扰 / 取消免打扰会话（M2-2）。 */
    fun toggleChatMuted(chatId: String) {}
    /** 单个会话未读清零（M2-2：进入会话 / 长按「标为已读」）。 */
    fun markChatRead(chatId: String) {}
    /** 全部会话未读清零（M2-2：聊天页头「全部已读」）。 */
    fun markAllChatsRead() {}
    /** 点赞 / 取消点赞一条动态。 */
    fun toggleQzoneLike(postId: String) {}
    /** 发布一条 QQ空间动态（纯文本；Demo 本地插入 feed；返回是否成功）。 */
    fun publishQzonePost(content: String): Boolean = false
    /** QQ空间动态消息标为已读（进入动态消息页时调用）。 */
    fun markQzoneNoticesRead() {}
    /** 发送一条聊天消息。 */
    fun sendChatMessage(chatId: String, text: String) {}
    /** 发送动态表情（GIF 贴纸；demo 在本地插入消息，真实内核待接入）。 */
    fun sendChatSticker(chatId: String, sticker: WqSticker) {}
    /** 通知中心（M2-4）：单条通知标已读。 */
    fun markNoticeRead(id: String) {}
    /** 通知中心（M2-4）：全部通知标已读。 */
    fun markAllNoticesRead() {}
    /** 通知中心（M2-4）：处理待处理通知（同意/拒绝申请）。 */
    fun handleNotice(id: String, accept: Boolean) {}
    /** 添加好友（M2-4）：向候选账号发送好友申请（Demo 本地模拟）。 */
    fun sendFriendRequest(candidateId: String) {}
    /**
     * 存储空间：清理所选会话的本地聊天记录，以及能归属到这些会话的媒体缓存。
     * 共享缓存（Coil 等被所有会话复用的文件）不在这里按会话删除，仍走「清理所选内容」。
     */
    fun clearChatLocalData(chatIds: Set<String>) {}

    /** 好友群聊多选：批量设置免打扰（同步联系人与关联会话）。 */
    fun setContactsMuted(ids: Set<String>, muted: Boolean) {}

    /** 好友群聊多选：批量移除联系人（退出群聊 / 删除好友；同时移除关联会话与本地消息）。 */
    fun removeContacts(ids: Set<String>) {}

    /** 账号管理：切换当前账号（账号需已存在于 accounts 中）。 */
    fun switchAccount(uin: String) {}

    /** 账号管理：删除账号（最后一个账号不可删除；删当前账号时自动切换到剩余账号）。 */
    fun deleteAccount(uin: String) {}

    /**
     * 发送发消息页的富文本内容（文本段/图片/表情 token 组合；原版 cw6）。
     * 连续文本合并为一条消息；图片/表情各成一条消息；[reply] 只挂在第一条消息上。
     */
    fun sendChatContent(chatId: String, parts: List<WqOutgoingPart>, reply: WqReplyRef? = null) {}

    /** 发送一条语音消息（原版语音输入页「发送语音 / 原语音」）。 */
    fun sendChatVoice(chatId: String, voice: WqVoiceMessage, reply: WqReplyRef? = null) {}
}

/** 无内核时的空实现。 */
object NoopBackend : WqBackend {
    override fun classExists(fqcn: String): Boolean = false
    override val main: StateFlow<WqMainData> = MutableStateFlow(WqMainData.Empty)
}
