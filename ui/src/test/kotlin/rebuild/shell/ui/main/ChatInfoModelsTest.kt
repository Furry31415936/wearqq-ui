package rebuild.shell.ui.main

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import rebuild.shell.ui.main.model.ChatKind

/** 聊天信息页纯 Kotlin 模型：好友 8 行 / 群聊 7 行顺序、文案与号码行（对齐原版 us1.d / us1.b）。 */
class ChatInfoModelsTest {

    @Test
    fun friendRowsMatchOriginalOrderAndCopy() {
        val rows = chatInfoRows(ChatKind.Friend)
        assertEquals(
            listOf(
                "查找聊天记录",
                "总结历史",
                "个人资料",
                "TA 的空间",
                "语音通话",
                "视频通话",
                "删除好友",
                "清空聊天记录",
            ),
            rows.map { it.title },
        )
        assertEquals(
            listOf(
                ChatInfoAction.SearchMessages,
                ChatInfoAction.SummaryHistory,
                ChatInfoAction.ContactProfile,
                ChatInfoAction.QzoneSpace,
                ChatInfoAction.VoiceCall,
                ChatInfoAction.VideoCall,
                ChatInfoAction.DeleteFriend,
                ChatInfoAction.ClearHistory,
            ),
            rows.map { it.action },
        )
        assertEquals("按消息类别或关键词查找", rows[0].subtitle)
        assertEquals("查看该会话的 AI 总结记录", rows[1].subtitle)
        assertEquals("查看对方的详细资料", rows[2].subtitle)
        assertEquals("查看对方的 QQ 空间", rows[3].subtitle)
        assertEquals("使用 QQ 音视频服务呼叫", rows[4].subtitle)
        assertEquals("开启摄像头与对方通话", rows[5].subtitle)
        assertEquals("解除好友关系", rows[6].subtitle)
        assertEquals("删除该会话中的全部聊天记录", rows[7].subtitle)
    }

    @Test
    fun groupRowsMatchOriginalOrderAndCopy() {
        val rows = chatInfoRows(ChatKind.Group)
        assertEquals(
            listOf(
                "查找聊天记录",
                "AI总结",
                "群成员列表",
                "群公告",
                "精华消息",
                "群设置",
                "清空聊天记录",
            ),
            rows.map { it.title },
        )
        assertEquals(
            listOf(
                ChatInfoAction.SearchMessages,
                ChatInfoAction.SummaryHistory,
                ChatInfoAction.GroupMembers,
                ChatInfoAction.GroupAnnouncements,
                ChatInfoAction.Essences,
                ChatInfoAction.GroupSettings,
                ChatInfoAction.ClearHistory,
            ),
            rows.map { it.action },
        )
        assertEquals("新建总结或查看历史记录", rows[1].subtitle)
        assertEquals("查看成员与资料", rows[2].subtitle)
        assertEquals("查看群内公告", rows[3].subtitle)
        assertEquals("查看群内精选内容", rows[4].subtitle)
        assertEquals("置顶、免打扰与群聊管理", rows[5].subtitle)
    }

    @Test
    fun numberTextUsesKindPrefixAndBlankFallback() {
        assertEquals("QQ号 2781930932", chatInfoNumberText(ChatKind.Friend, "2781930932"))
        assertEquals("群号 10001", chatInfoNumberText(ChatKind.Group, "10001"))
        assertEquals("QQ号 暂未获取", chatInfoNumberText(ChatKind.Friend, ""))
        assertEquals("群号 暂未获取", chatInfoNumberText(ChatKind.Group, "  "))
    }

    @Test
    fun allRowsHaveNonBlankTitleAndSubtitle() {
        for (kind in ChatKind.entries) {
            val rows = chatInfoRows(kind)
            assertTrue(rows.isNotEmpty())
            assertTrue(rows.all { it.title.isNotBlank() && it.subtitle.isNotBlank() })
        }
    }

    @Test
    fun subtitleModeDefaultsToOriginalScrollAndWrapsWhenEnabled() {
        assertEquals(ChatInfoSubtitleMode.Scroll, chatInfoSubtitleMode(false))
        assertEquals(ChatInfoSubtitleMode.Wrap, chatInfoSubtitleMode(true))
    }
}
