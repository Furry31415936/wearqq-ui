package rebuild.shell.ui.main.demo

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import rebuild.shell.ui.backend.WqBackend
import rebuild.shell.ui.main.model.ChatKind
import rebuild.shell.ui.main.model.ContactKind
import rebuild.shell.ui.main.model.WqAccount
import rebuild.shell.ui.main.model.WqAvatar
import rebuild.shell.ui.main.model.WqAudioSample
import rebuild.shell.ui.main.model.WqChatMessage
import rebuild.shell.ui.main.model.WqChatSummary
import rebuild.shell.ui.main.model.WqContact
import rebuild.shell.ui.main.model.WqFavorite
import rebuild.shell.ui.main.model.WqFavoriteType
import rebuild.shell.ui.main.model.WqFriendCandidate
import rebuild.shell.ui.main.model.WqMainData
import rebuild.shell.ui.main.model.WqMe
import rebuild.shell.ui.main.model.WqNotice
import rebuild.shell.ui.main.model.WqNoticeKind
import rebuild.shell.ui.main.model.WqOutgoingPart
import rebuild.shell.ui.main.model.WqQzoneNotice
import rebuild.shell.ui.main.model.WqQzonePost
import rebuild.shell.ui.main.model.WqReplyRef
import rebuild.shell.ui.main.model.WqSticker
import rebuild.shell.ui.main.model.WqVoiceMessage

/**
 * 独立 UI dev 包的示例后端（合成数据，全部自拟，不含真实账号数据）。
 * 实现 WqBackend 的主界面数据与本地模拟动作；真实内核接入由 EngineBackend 承担。
 */
object DemoBackend : WqBackend {
    private var seq = 0

    /** 示例动态表情（原创 GIF，位于 assets/stickers 下；由 Coil 3 解码播放）。 */
    private val demoStickers = listOf(
        WqSticker("s-heart", "stickers/wq_heart.gif", "心跳"),
        WqSticker("s-ball", "stickers/wq_ball.gif", "弹跳球"),
        WqSticker("s-star", "stickers/wq_star.gif", "旋转星"),
    )

    /** 消息发送者与联系人/用户空间共用的同一套头像（不要再用 senderName.hashCode() 另造）。 */
    private val demoAvatars = mapOf(
        "林可" to WqAvatar("林", 1, "avatars/lin.png"),
        "陈屿" to WqAvatar("陈", 3, "avatars/chen.png"),
        "周小满" to WqAvatar("周", 0),
        "妈妈" to WqAvatar("妈", 2, "avatars/mom.png"),
        "我" to WqAvatar("青", 2, "avatars/me.png"),
    )

    private fun demoAvatar(name: String): WqAvatar =
        demoAvatars[name] ?: WqAvatar(name.take(1).ifEmpty { "?" }, name.hashCode())

    private val _main = MutableStateFlow(seed())
    override val main: StateFlow<WqMainData> = _main

    override fun classExists(fqcn: String): Boolean = false

    override fun refreshMain() { /* 示例数据：无操作 */ }

    override fun toggleChatPinned(chatId: String) {
        _main.update { d ->
            d.copy(chats = d.chats
                .map { if (it.id == chatId) it.copy(pinned = !it.pinned) else it }
                .sortedWith(PINNED_FIRST))
        }
    }

    override fun toggleChatMuted(chatId: String) {
        _main.update { d ->
            val target = d.chats.firstOrNull { it.id == chatId } ?: return@update d
            val muted = !target.muted
            d.copy(
                chats = d.chats.map { if (it.id == chatId) it.copy(muted = muted) else it },
                contacts = d.contacts.map {
                    if (it.chatId == chatId) it.copy(muted = muted) else it
                },
            )
        }
    }

    override fun markChatRead(chatId: String) {
        _main.update { d ->
            d.copy(chats = d.chats.map { if (it.id == chatId) it.copy(unread = 0) else it })
        }
    }

    override fun markAllChatsRead() {
        _main.update { d -> d.copy(chats = d.chats.map { it.copy(unread = 0) }) }
    }

    override fun toggleQzoneLike(postId: String) {
        _main.update { d ->
            d.copy(posts = d.posts.map { p ->
                if (p.id == postId) {
                    val liked = !p.likedByMe
                    p.copy(likedByMe = liked, likes = (p.likes + if (liked) 1 else -1).coerceAtLeast(0))
                } else p
            })
        }
    }

    override fun publishQzonePost(content: String): Boolean {
        val t = content.trim()
        if (t.isEmpty()) return false
        val now = System.currentTimeMillis()
        _main.update { d ->
            val post = WqQzonePost(
                id = "my-$now",
                author = d.me.nickname,
                authorUin = d.me.uin,
                content = t,
                timeLabel = "刚刚",
                imageCount = 0,
                likes = 0,
                comments = 0,
                likedByMe = false,
                avatar = d.me.avatar,
            )
            d.copy(posts = listOf(post) + d.posts)
        }
        return true
    }

    override fun markQzoneNoticesRead() {
        _main.update { d ->
            d.copy(qzoneNotices = d.qzoneNotices.map { if (it.unread) it.copy(unread = false) else it })
        }
    }

    override fun sendChatMessage(chatId: String, text: String) {
        val t = text.trim()
        if (t.isEmpty()) return
        _main.update { d ->
            val msg = WqChatMessage(
                "local-${++seq}", true, d.me.nickname, t, "刚刚",
                senderUin = d.me.uin, senderAvatar = d.me.avatar,
            )
            d.copy(
                messages = d.messages + (chatId to (d.messages[chatId].orEmpty() + msg)),
                chats = d.chats.map { c ->
                    if (c.id == chatId) c.copy(preview = t, timeLabel = "刚刚", unread = 0) else c
                }.let { bumpToFront(it, chatId) },
            )
        }
    }

    override fun sendChatSticker(chatId: String, sticker: WqSticker) {
        _main.update { d ->
            val msg = WqChatMessage(
                "local-${++seq}", true, d.me.nickname, "", "刚刚", sticker = sticker,
                senderUin = d.me.uin, senderAvatar = d.me.avatar,
            )
            d.copy(
                messages = d.messages + (chatId to (d.messages[chatId].orEmpty() + msg)),
                chats = d.chats.map { c ->
                    if (c.id == chatId) c.copy(preview = "[动态表情]", timeLabel = "刚刚", unread = 0) else c
                }.let { bumpToFront(it, chatId) },
            )
        }
    }

    /**
     * 发消息页发送（原版 cw6）：连续文本合并为一条文本消息，图片/动态表情各成一条消息，
     * reply 只挂在第一条消息上；会话预览取最后一条消息，并移到所在分组最前。
     */
    override fun sendChatContent(chatId: String, parts: List<WqOutgoingPart>, reply: WqReplyRef?) {
        if (parts.isEmpty()) return
        _main.update { d ->
            val out = ArrayList<WqChatMessage>()
            val textBuf = StringBuilder()
            fun addTextMsg(text: String, preview: String) {
                out.add(
                    WqChatMessage(
                        "local-${++seq}", true, d.me.nickname, text, "刚刚",
                        senderUin = d.me.uin, senderAvatar = d.me.avatar,
                    ),
                )
            }
            fun flushText() {
                val t = textBuf.toString().trim()
                textBuf.setLength(0)
                if (t.isNotEmpty()) addTextMsg(t, t)
            }
            for (p in parts) {
                when (p) {
                    is WqOutgoingPart.Text -> textBuf.append(p.text)
                    is WqOutgoingPart.Image -> {
                        flushText()
                        out.add(
                            WqChatMessage(
                                "local-${++seq}", true, d.me.nickname, "", "刚刚", image = p.asset,
                                senderUin = d.me.uin, senderAvatar = d.me.avatar,
                            ),
                        )
                    }
                    is WqOutgoingPart.Sticker -> {
                        flushText()
                        out.add(
                            WqChatMessage(
                                "local-${++seq}", true, d.me.nickname, "", "刚刚", sticker = p.sticker,
                                senderUin = d.me.uin, senderAvatar = d.me.avatar,
                            ),
                        )
                    }
                }
            }
            flushText()
            if (out.isEmpty()) return@update d
            val stamped = out.mapIndexed { i, m -> if (i == 0 && reply != null) m.copy(reply = reply) else m }
            val last = stamped.last()
            val preview = when {
                last.voice != null -> "[语音消息]"
                last.sticker != null -> "[动态表情]"
                last.image != null -> if (last.text.isNotBlank()) last.text else "[图片]"
                else -> last.text
            }
            d.copy(
                messages = d.messages + (chatId to (d.messages[chatId].orEmpty() + stamped)),
                chats = d.chats.map { c ->
                    if (c.id == chatId) c.copy(preview = preview, timeLabel = "刚刚", unread = 0) else c
                }.let { bumpToFront(it, chatId) },
            )
        }
    }

    /** 语音输入页发送语音（原版 vf1）：生成语音消息，预览「[语音消息]」，移到所在分组最前。 */
    override fun sendChatVoice(chatId: String, voice: WqVoiceMessage, reply: WqReplyRef?) {
        _main.update { d ->
            val msg = WqChatMessage(
                "local-${++seq}", true, d.me.nickname, "", "刚刚", voice = voice, reply = reply,
                senderUin = d.me.uin, senderAvatar = d.me.avatar,
            )
            d.copy(
                messages = d.messages + (chatId to (d.messages[chatId].orEmpty() + msg)),
                chats = d.chats.map { c ->
                    if (c.id == chatId) c.copy(preview = "[语音消息]", timeLabel = "刚刚", unread = 0) else c
                }.let { bumpToFront(it, chatId) },
            )
        }
    }

    override fun markNoticeRead(id: String) {
        _main.update { d ->
            d.copy(notifications = d.notifications.map { if (it.id == id) it.copy(unread = false) else it })
        }
    }

    override fun markAllNoticesRead() {
        _main.update { d -> d.copy(notifications = d.notifications.map { it.copy(unread = false) }) }
    }

    override fun handleNotice(id: String, accept: Boolean) {
        _main.update { d ->
            d.copy(notifications = d.notifications.map {
                if (it.id == id && !it.handled) it.copy(handled = true, accepted = accept, unread = false) else it
            })
        }
    }

    override fun sendFriendRequest(candidateId: String) {
        _main.update { d ->
            d.copy(friendSuggestions = d.friendSuggestions.map {
                if (it.id == candidateId) it.copy(requested = true) else it
            })
        }
    }

    override fun clearChatLocalData(chatIds: Set<String>) {
        if (chatIds.isEmpty()) return
        _main.update { d ->
            d.copy(
                messages = d.messages - chatIds,
                chats = d.chats.map { c ->
                    if (c.id in chatIds) c.copy(preview = "", unread = 0) else c
                },
            )
        }
    }

    override fun setContactsMuted(ids: Set<String>, muted: Boolean) {
        if (ids.isEmpty()) return
        _main.update { d ->
            val chatIds = d.contacts.filter { it.id in ids && it.chatId != null }.mapNotNull { it.chatId }.toSet()
            d.copy(
                contacts = d.contacts.map { if (it.id in ids) it.copy(muted = muted) else it },
                chats = d.chats.map { if (it.id in chatIds) it.copy(muted = muted) else it },
            )
        }
    }

    override fun removeContacts(ids: Set<String>) {
        if (ids.isEmpty()) return
        _main.update { d ->
            val chatIds = d.contacts.filter { it.id in ids }.mapNotNull { it.chatId }.toSet()
            d.copy(
                contacts = d.contacts.filterNot { it.id in ids },
                chats = d.chats.filterNot { it.id in chatIds },
                messages = d.messages - chatIds,
            )
        }
    }

    override fun switchAccount(uin: String) {
        _main.update { d ->
            val target = d.accounts.firstOrNull { it.uin == uin } ?: return@update d
            if (d.me.uin == uin) return@update d
            d.copy(me = d.me.copy(uin = target.uin, nickname = target.nickname, signature = target.signature, avatar = target.avatar))
        }
    }

    override fun deleteAccount(uin: String) {
        _main.update { d ->
            if (d.accounts.size <= 1) return@update d
            val target = d.accounts.firstOrNull { it.uin == uin } ?: return@update d
            val remaining = d.accounts.filterNot { it.uin == uin }
            val me = if (d.me.uin == uin) {
                val next = remaining.first()
                d.me.copy(uin = next.uin, nickname = next.nickname, signature = next.signature, avatar = next.avatar)
            } else {
                d.me
            }
            d.copy(accounts = remaining, me = me)
        }
    }

    private val PINNED_FIRST = compareByDescending<WqChatSummary> { it.pinned }

    /** 最近活动重排：把会话移到其所在分组（置顶组 / 非置顶组）最前，其余保持相对顺序。 */
    private fun bumpToFront(chats: List<WqChatSummary>, chatId: String): List<WqChatSummary> {
        val target = chats.firstOrNull { it.id == chatId } ?: return chats
        val rest = chats.filter { it.id != chatId }
        val idx = if (target.pinned) {
            0
        } else {
            rest.indexOfFirst { !it.pinned }.let { if (it < 0) rest.size else it }
        }
        return rest.toMutableList().also { it.add(idx, target) }
    }

    private fun seed(): WqMainData = WqMainData(
        me = WqMe(
            uin = "28601",
            nickname = "青柠",
            signature = "把每一天过成喜欢的样子。",
            avatar = WqAvatar("青", 2, "avatars/me.png"),
        ),
        stickers = demoStickers,
        accounts = listOf(
            WqAccount("28601", "青柠", "把每一天过成喜欢的样子。", WqAvatar("青", 2, "avatars/me.png")),
            WqAccount("20011", "林可", "去看展，去吹风。", WqAvatar("林", 1, "avatars/lin.png")),
            WqAccount("20013", "苏木", "读书、播客与晚风。", WqAvatar("苏", 3, "avatars/su.png")),
        ),
        chats = listOf(
            WqChatSummary("c0", "WearQQ Nova 开发者群", "林可：新的主界面稿子已经贴到仓库了", "10:24", 3, true, false, ChatKind.Group, WqAvatar("开", 0, "avatars/group_dev.png"), uin = "10001"),
            WqChatSummary("c1", "林可", "周末一起去看展吗？", "09:12", 0, false, false, ChatKind.Friend, WqAvatar("林", 1, "avatars/lin.png"), uin = "20011"),
            WqChatSummary("c2", "产品讨论组", "周报记得在周五前提交~", "昨天", 12, false, true, ChatKind.Group, WqAvatar("产", 2, "avatars/group_product.png"), uin = "10002"),
            WqChatSummary("c3", "陈屿", "[图片] 新一期的封面做好了", "周三", 0, false, false, ChatKind.Friend, WqAvatar("陈", 3, "avatars/chen.png"), uin = "20012"),
            WqChatSummary("c4", "摄影同好会", "今晚八点线上分享会，别迟到", "周二", 0, false, true, ChatKind.Group, WqAvatar("摄", 1, "avatars/group_photo.png"), uin = "10003"),
            WqChatSummary("c5", "妈妈", "天冷了记得加衣服", "周一", 0, false, false, ChatKind.Friend, WqAvatar("妈", 2, "avatars/mom.png"), uin = "20006"),
        ),
        contacts = listOf(
            WqContact("g0", "WearQQ Nova 开发者群", "128 人", ContactKind.Group, memberCount = 128, avatar = WqAvatar("开", 0, "avatars/group_dev.png"), chatId = "c0"),
            WqContact("g1", "产品讨论组", "24 人", ContactKind.Group, memberCount = 24, avatar = WqAvatar("产", 2, "avatars/group_product.png"), chatId = "c2"),
            WqContact("g2", "摄影同好会", "57 人", ContactKind.Group, memberCount = 57, avatar = WqAvatar("摄", 1, "avatars/group_photo.png"), chatId = "c4"),
            WqContact("f0", "林可", "在线", ContactKind.Friend, online = true, avatar = WqAvatar("林", 1, "avatars/lin.png"), chatId = "c1"),
            WqContact("f1", "陈屿", "2 小时前在线", ContactKind.Friend, online = false, avatar = WqAvatar("陈", 3, "avatars/chen.png"), chatId = "c3"),
            WqContact("f2", "妈妈", "在线", ContactKind.Friend, online = true, avatar = WqAvatar("妈", 2, "avatars/mom.png"), chatId = "c5"),
            WqContact("f3", "周小满", "昨天在线", ContactKind.Friend, online = false, avatar = WqAvatar("周", 0)),
            WqContact("f4", "顾北", "在线", ContactKind.Friend, online = true, avatar = WqAvatar("顾", 1, "avatars/gu.png")),
            WqContact("f5", "苏木", "刚刚在线", ContactKind.Friend, online = true, avatar = WqAvatar("苏", 3, "avatars/su.png")),
        ),
        posts = listOf(
            WqQzonePost(
                "p1", "林可", "20011", "傍晚的风很温柔，沿着江边走了四十分钟。城市的灯一点点亮起来。", "10 分钟前",
                2, 12, 3, false, WqAvatar("林", 1, "avatars/lin.png"),
                images = listOf("photos/river.jpg", "photos/sunset.jpg"),
            ),
            WqQzonePost(
                "p2", "陈屿", "20012", "新一期播客更新了：聊聊手表上的信息密度。", "1 小时前",
                1, 8, 2, false, WqAvatar("陈", 3, "avatars/chen.png"),
                images = listOf("photos/podcast.jpg"),
            ),
            WqQzonePost("p3", "苏木", "20013", "周末读书笔记——《设计中的设计》。设计不是一种技能，而是捕捉事物本质的感觉能力和洞察能力。", "昨天", 0, 21, 5, true, WqAvatar("苏", 3, "avatars/su.png")),
            WqQzonePost(
                "p4", "周小满", "20014", "今天的晚霞是橘子味的，分享给屏幕前的你。", "周二",
                1, 33, 7, false, WqAvatar("周", 0),
                images = listOf("photos/sunset.jpg"),
            ),
            WqQzonePost("p5", "青柠", "28601", "把每一天过成喜欢的样子。", "昨天", 0, 5, 0, false, WqAvatar("青", 2, "avatars/me.png")),
        ),
        qzoneNotices = listOf(
            WqQzoneNotice("q1", "20011", "林可", "赞了你的动态", "", "10 分钟前", unread = false, avatar = WqAvatar("林", 1, "avatars/lin.png")),
            WqQzoneNotice("q2", "20012", "陈屿", "评论了你的动态", "周末一起去看展吗？", "1 小时前", unread = false, avatar = WqAvatar("陈", 3, "avatars/chen.png")),
        ),
        messages = mapOf(
            "c0" to listOf(
                WqChatMessage("m-c0-0", false, "林可", "新的主界面稿子已经贴到仓库了", "10:20", senderAvatar = demoAvatar("林可")),
                WqChatMessage("m-c0-0b", false, "林可", "配色和圆角也按 Wear M3 调了一版", "10:20", senderAvatar = demoAvatar("林可")),
                WqChatMessage("m-c0-1", false, "陈屿", "收到，我下面把接口再对一遍", "10:21", senderAvatar = demoAvatar("陈屿")),
                WqChatMessage("m-c0-2", true, "我", "好，我这边先把四页的骨架搭起来", "10:24", senderAvatar = demoAvatar("我")),
                WqChatMessage("m-c0-2b", true, "我", "气泡和过渡也一起对一下", "10:24", senderAvatar = demoAvatar("我")),
                WqChatMessage("m-c0-s0", false, "林可", "", "10:25", sticker = demoStickers[0], senderAvatar = demoAvatar("林可")),
            ),
            "c1" to listOf(
                WqChatMessage("m-c1-0", false, "林可", "周末一起去看展吗？", "09:05", senderAvatar = demoAvatar("林可")),
                WqChatMessage("m-c1-1", true, "我", "好呀，几点？", "09:12", senderAvatar = demoAvatar("我")),
            ),
            "c2" to listOf(
                WqChatMessage("m-c2-0", false, "周小满", "周报记得在周五前提交~", "昨天 18:20", senderAvatar = demoAvatar("周小满")),
                WqChatMessage("m-c2-1", true, "我", "收到，我今晚写好", "昨天 18:32", senderAvatar = demoAvatar("我")),
            ),
            "c3" to listOf(
                WqChatMessage("m-c3-0", false, "陈屿", "新一期的封面做好了", "周三 21:10", image = "photos/cover.jpg", senderAvatar = demoAvatar("陈屿")),
            ),
            "c5" to listOf(
                WqChatMessage("m-c5-0", false, "妈妈", "天冷了记得加衣服", "周一 08:00", senderAvatar = demoAvatar("妈妈")),
                WqChatMessage("m-c5-1", true, "我", "知道啦，您也是", "周一 08:15", senderAvatar = demoAvatar("我")),
            ),
        ),
        notifications = listOf(
            WqNotice("n1", WqNoticeKind.FriendRequest, "好友通知", "周小满", "请求加为好友", "10:25", unread = true, avatar = WqAvatar("周", 0)),
            WqNotice("n2", WqNoticeKind.FriendRequest, "好友通知", "顾北", "请求加为好友", "09:40", unread = true, avatar = WqAvatar("顾", 1, "avatars/gu.png")),
            WqNotice("n3", WqNoticeKind.GroupInvite, "群通知", "摄影同好会", "邀请你加入群聊", "昨天", unread = true, avatar = WqAvatar("摄", 1, "avatars/group_photo.png")),
            WqNotice("n4", WqNoticeKind.FriendRequest, "好友通知", "苏木", "请求加为好友", "周二", unread = false, handled = true, accepted = true, avatar = WqAvatar("苏", 3, "avatars/su.png")),
        ),
        friendSuggestions = listOf(
            WqFriendCandidate("s1", "小满", "20021", "可能认识的人", WqAvatar("满", 0)),
            WqFriendCandidate("s2", "林深", "20022", "同校好友", WqAvatar("深", 1)),
            WqFriendCandidate("s3", "顾一", "20023", "同城", WqAvatar("一", 2)),
            WqFriendCandidate("s4", "Zoe", "20024", "兴趣群友", WqAvatar("Z", 3)),
        ),
        // 发消息页「图片」选择页的内置示例图片（与 QQ空间/聊天图片共用 assets/photos）。
        galleryImages = listOf("photos/cover.jpg", "photos/river.jpg", "photos/sunset.jpg", "photos/podcast.jpg"),
        // 「插入语音文件」页的内置示例音频（原创合成 WAV，由 scripts/gen-voice-assets.py 生成并给出波形元数据）。
        audioSamples = listOf(
            WqAudioSample(
                "a1", "晨间备忘", "audio/memo_3s.wav", 3000, 48044,
                listOf(
                    0.81f, 0.57f, 0.61f, 0.66f, 0.63f, 0.95f, 0.59f, 0.61f, 0.57f,
                    0.54f, 1.00f, 0.71f, 0.94f, 0.86f, 0.94f, 0.93f, 0.94f,
                ),
            ),
            WqAudioSample(
                "a2", "会议纪要", "audio/memo_6s.wav", 6000, 96044,
                listOf(
                    0.90f, 0.96f, 0.85f, 0.85f, 0.81f, 1.00f, 0.81f, 0.90f, 0.83f,
                    0.81f, 0.96f, 0.56f, 0.83f, 1.00f, 0.68f, 0.80f, 0.97f,
                ),
            ),
            WqAudioSample(
                "a3", "灵感记录", "audio/memo_10s.wav", 10000, 160044,
                listOf(
                    0.93f, 0.77f, 0.95f, 1.00f, 0.77f, 0.70f, 0.85f, 0.95f, 0.93f,
                    0.99f, 0.71f, 0.91f, 0.65f, 0.99f, 0.72f, 1.00f, 0.72f,
                ),
            ),
        ),
        favorites = listOf(
            WqFavorite(
                id = "fav1",
                type = WqFavoriteType.Gallery,
                title = "江边的傍晚",
                summary = "傍晚的风很温柔，沿着江边走了四十分钟。城市的灯一点点亮起来。",
                source = "QQ空间",
                collectedAtMillis = 1_798_636_200_000L,
                images = listOf("photos/river.jpg", "photos/sunset.jpg"),
                starred = true,
            ),
            WqFavorite(
                id = "fav2",
                type = WqFavoriteType.Link,
                title = "Wear Material 3 设计指南",
                summary = "",
                source = "浏览器",
                collectedAtMillis = 1_798_540_320_000L,
                linkUrl = "https://m3.material.io/",
            ),
            WqFavorite(
                id = "fav3",
                type = WqFavoriteType.Text,
                title = "把每一天过成喜欢的样子。",
                summary = "",
                source = "聊天",
                collectedAtMillis = 1_798_420_320_000L,
            ),
            WqFavorite(
                id = "fav4",
                type = WqFavoriteType.Gallery,
                title = "播客封面",
                summary = "新一期播客更新了：聊聊手表上的信息密度。",
                source = "聊天",
                collectedAtMillis = 1_798_382_400_000L,
                images = listOf("photos/podcast.jpg"),
            ),
            WqFavorite(
                id = "fav5",
                type = WqFavoriteType.Gallery,
                title = "晚霞",
                summary = "",
                source = "QQ空间",
                collectedAtMillis = 1_798_272_300_000L,
                images = listOf("photos/sunset.jpg", "photos/cover.jpg"),
            ),
        ),
    )
}
