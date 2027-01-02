package rebuild.shell.ui.main.settings

import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.MaterialTheme
import rebuild.shell.ui.icons.WqIcons
import kotlin.math.roundToInt

private val EmotionPageOptions = listOf("超级表情", "QQ 黄脸", "热门表情", "收藏表情")
private val ScreenModeOptions = listOf("自动", "圆屏", "方屏")
private val LiftOptions = listOf("自动") + (30..80 step 10).map { "距底部 $it dp" }
private val ImageHeightOptions = (30..80 step 10).map { "$it% 屏高" }.toList()

/** 聊天设置（原版 s5b.h）：26 项；其中「调换输入和语音按钮」「隐藏聊天页语音按钮」真实生效，其余外壳。 */
@Composable
fun ChatSettingsPage(onBack: () -> Unit) {
    val state = LocalWqSettings.current
    val overlay = LocalWqSettingsOverlay.current
    val s = state.settings
    SettingsScaffold("聊天设置", onBack) {
        item(key = "page_note") {
            SettingPageNote("生效：调换输入和语音按钮、隐藏聊天页语音按钮；其余为演示（仅保存）")
        }
        item(key = "back_bottom") {
            SettingSwitchRow(WqIcons.VerticalAlignBottom, "回到底部按钮", "快速返回最新消息", s.showBackToBottom) { v ->
                state.update { it.copy(showBackToBottom = v) }
            }
        }
        item(key = "back_unread") {
            SettingSwitchRow(WqIcons.MarkChatUnread, "回到未读按钮", "显示未读定位按钮", s.showBackToUnread) { v ->
                state.update { it.copy(showBackToUnread = v) }
            }
        }
        item(key = "important_jump") {
            SettingSwitchRow(WqIcons.FormatListNumbered, "逐个跳转重要消息", "依次跳到 @我、回复、新文件和新公告", s.importantMessageJump) { v ->
                state.update { it.copy(importantMessageJump = v) }
            }
        }
        item(key = "single_send") {
            SettingSwitchRow(
                WqIcons.Send,
                "使用唯一按钮作为发送",
                "聊天页只显示原来的输入 EdgeButton",
                s.useSingleSendButton,
            ) { v -> state.update { it.copy(useSingleSendButton = v) } }
        }
        item(key = "quick_send") {
            SettingSwitchRow(
                WqIcons.Quickreply,
                "启用快速发送按钮",
                "在消息输入框右下角显示发送按钮",
                s.quickSendButtonEnabled,
            ) { v -> state.update { it.copy(quickSendButtonEnabled = v) } }
        }
        item(key = "sec_emotion") { SettingsSectionHeader("超级表情") }
        item(key = "emotion_page") {
            SettingActionRow(
                WqIcons.Mood,
                "表情选择默认页",
                EmotionPageOptions.getOrElse(s.emotionPickerDefaultPage) { EmotionPageOptions[0] },
            ) {
                overlay.showChoice("表情选择默认页", EmotionPageOptions, s.emotionPickerDefaultPage) { i ->
                    state.update { it.copy(emotionPickerDefaultPage = i) }
                }
            }
        }
        item(key = "avatar_bg") {
            SettingSwitchRow(
                WqIcons.BlurOn,
                "头像背景模糊",
                "在资料、好友空间及无对方画面的通话页显示模糊头像背景",
                s.profileAvatarBackground,
            ) { v -> state.update { it.copy(profileAvatarBackground = v) } }
        }
        item(key = "profile_tlc") {
            SettingSwitchRow(
                WqIcons.Animation,
                "资料页 TLC 形变",
                "圆屏滚动时缩放资料页列表项",
                s.profileTlcTransformation,
            ) { v -> state.update { it.copy(profileTlcTransformation = v) } }
        }
        item(key = "swap_buttons") {
            SettingSwitchRow(
                WqIcons.SwapHoriz,
                "调换输入和语音按钮",
                "将语音按钮放到最右侧",
                s.swapInputVoiceButtons,
            ) { v -> state.update { it.copy(swapInputVoiceButtons = v) } }
        }
        item(key = "hide_chat_voice") {
            SettingSwitchRow(
                WqIcons.MicOff,
                "隐藏聊天页语音按钮",
                "聊天页底部不显示按住录音按钮",
                s.hideChatVoiceButton,
            ) { v -> state.update { it.copy(hideChatVoiceButton = v) } }
        }
        item(key = "hide_input_voice") {
            SettingSwitchRow(
                WqIcons.Keyboard,
                "隐藏输入工具语音入口",
                "输入页面的工具栏不显示语音按钮",
                s.hideVoiceButton,
            ) { v -> state.update { it.copy(hideVoiceButton = v) } }
        }
        item(key = "mute_hide_input") {
            SettingSwitchRow(
                WqIcons.VolumeOff,
                "全员禁言隐藏输入栏",
                "无发言权限时改为显示“全员禁言中”",
                s.muteHideInputBar,
            ) { v -> state.update { it.copy(muteHideInputBar = v) } }
        }
        item(key = "swipe_reply") {
            SettingSwitchRow(
                WqIcons.Reply,
                "左滑回复",
                "左滑消息来回复，会与部分功能冲突",
                s.swipeReply,
            ) { v -> state.update { it.copy(swipeReply = v) } }
        }
        item(key = "double_reply") {
            SettingSwitchRow(
                WqIcons.AdsClick,
                "双击回复",
                "与双击朗读互斥",
                s.doubleTapReply,
            ) { v ->
                // 原版副标题：与双击朗读互斥 → 开一个自动关另一个。
                state.update {
                    it.copy(doubleTapReply = v, doubleTapSpeak = if (v) false else it.doubleTapSpeak)
                }
            }
        }
        item(key = "double_speak") {
            SettingSwitchRow(
                WqIcons.RecordVoiceOver,
                "双击朗读",
                "调用系统文字转语音朗读消息",
                s.doubleTapSpeak,
            ) { v ->
                state.update {
                    it.copy(doubleTapSpeak = v, doubleTapReply = if (v) false else it.doubleTapReply)
                }
            }
        }
        item(key = "wide_url") {
            SettingSwitchRow(
                WqIcons.Link,
                "识别无前缀链接",
                "识别 example.com 形式的链接",
                s.wideUrlMatch,
            ) { v -> state.update { it.copy(wideUrlMatch = v) } }
        }
        item(key = "highlight_at") {
            SettingSwitchRow(
                WqIcons.AlternateEmail,
                "高亮@我",
                "群聊中 @我自己 的提及使用错误色高亮",
                s.highlightSelfMention,
            ) { v -> state.update { it.copy(highlightSelfMention = v) } }
        }
        item(key = "parse_at") {
            SettingSwitchRow(
                WqIcons.PersonSearch,
                "识别@成员",
                "群聊中 @成员 和灰色提示条中的成员名可点击打开主页",
                s.parseAtMember,
            ) { v -> state.update { it.copy(parseAtMember = v) } }
        }
        item(key = "mixed_lottie") {
            SettingSwitchRow(
                WqIcons.GifBox,
                "混排 Lottie 表情动画",
                "混排消息中的 Lottie 表情始终显示动画",
                s.animateMixedLottie,
            ) { v -> state.update { it.copy(animateMixedLottie = v) } }
        }
        item(key = "emoji_reactions") {
            SettingSwitchRow(
                WqIcons.AddReaction,
                "显示表情回应",
                "在消息气泡下方显示回应表情和数量",
                s.showEmojiReactions,
            ) { v -> state.update { it.copy(showEmojiReactions = v) } }
        }
        item(key = "reply_with_at") {
            SettingSwitchRow(
                WqIcons.ReplyAll,
                "回复时自动 @",
                "群聊回复时同时提醒原发送者",
                s.replyWithAt,
            ) { v -> state.update { it.copy(replyWithAt = v) } }
        }
        item(key = "multi_select") {
            SettingSwitchRow(
                WqIcons.PhotoLibrary,
                "相册多选",
                "单次最多选择 9 张图片",
                s.multiSelectAlbum,
            ) { v -> state.update { it.copy(multiSelectAlbum = v) } }
        }
        item(key = "send_original") {
            SettingSwitchRow(
                WqIcons.Hd,
                "发送原图",
                "发送相册图片时保留原始画质",
                s.sendOriginalImages,
            ) { v -> state.update { it.copy(sendOriginalImages = v) } }
        }
        item(key = "menu_order") {
            SettingActionRow(WqIcons.Reorder, "长按菜单排序与隐藏", null) {
                // 外壳：我方消息暂无长按菜单，入口保留。
            }
        }
    }
}

/** 显示与缩放（原版 s5b.j）：UI 大小缩放、聊天底栏上移、聊天文字大小真实生效，其余外壳。 */
@Composable
fun DisplaySettingsPage(onBack: () -> Unit) {
    val state = LocalWqSettings.current
    val overlay = LocalWqSettingsOverlay.current
    val s = state.settings
    SettingsScaffold("显示与缩放", onBack) {
        item(key = "page_note") {
            SettingPageNote("生效：UI 大小缩放、聊天底栏上移、聊天文字大小、信息页副标题换行；其余为演示（仅保存）")
        }
        item(key = "screen_mode") {
            SettingActionRow(
                WqIcons.AspectRatio,
                "屏幕形状",
                ScreenModeOptions.getOrElse(s.screenMode) { ScreenModeOptions[0] },
            ) {
                overlay.showChoice("屏幕形状", ScreenModeOptions, s.screenMode) { i ->
                    state.update { it.copy(screenMode = i) }
                }
            }
        }
        item(key = "ui_scale") {
            SettingSliderRow(
                icon = WqIcons.ZoomIn,
                title = "UI 大小缩放",
                valueLabel = String.format("×%.1f", s.uiScale),
                value = s.uiScale,
                valueRange = 0.5f..2.0f,
                steps = 14,
            ) { v ->
                state.update { it.copy(uiScale = (v * 10f).roundToInt() / 10f) }
            }
        }
        item(key = "bar_lift") {
            SettingActionRow(
                WqIcons.VerticalAlignTop,
                "聊天底栏上移",
                s.chatBottomBarLiftDp?.let { "距底部 $it dp" } ?: "自动",
            ) {
                val selected = s.chatBottomBarLiftDp?.let { ((it - 30) / 10) + 1 } ?: 0
                overlay.showChoice("聊天底栏上移", LiftOptions, selected) { i ->
                    val lift = if (i == 0) null else 30 + (i - 1) * 10
                    state.update { it.copy(chatBottomBarLiftDp = lift) }
                }
            }
        }
        item(key = "chat_text_size") {
            SettingSliderRow(
                icon = WqIcons.FormatSize,
                title = "聊天文字大小",
                valueLabel = "${s.chatTextSizeSp.roundToInt()}sp",
                value = s.chatTextSizeSp,
                valueRange = 10f..18f,
                steps = 7,
            ) { v ->
                state.update { it.copy(chatTextSizeSp = v.roundToInt().toFloat()) }
            }
        }
        item(key = "info_subtitle_wrap") {
            SettingSwitchRow(
                WqIcons.Subtitles,
                "副标题换行",
                "关闭为原版滚动；开启后换行（最多 2 行）",
                s.infoSubtitleWrap,
            ) { v -> state.update { it.copy(infoSubtitleWrap = v) } }
        }
        item(key = "image_height") {
            val ratio = s.imageMaxHeightRatio
            val selected = ((ratio * 100f).roundToInt() - 30) / 10
            SettingActionRow(
                WqIcons.Image,
                "图片最大高度",
                "${(ratio * 100f).roundToInt()}% 屏高",
            ) {
                overlay.showChoice("图片最大高度", ImageHeightOptions, selected) { i ->
                    state.update { it.copy(imageMaxHeightRatio = (30 + i * 10) / 100f) }
                }
            }
        }
        item(key = "mini_app") {
            SettingSwitchRow(
                WqIcons.Widgets,
                "小程序卡片渲染",
                "动态中解析小程序名称、图标和简介",
                s.qzoneMiniAppCard,
            ) { v -> state.update { it.copy(qzoneMiniAppCard = v) } }
        }
        item(key = "profile_fallback") {
            SettingSwitchRow(
                WqIcons.AccountCircle,
                "透明资料兜底",
                "透明头像显示底色与文字，空昵称显示 QQ 号",
                s.profileFallbacksEnabled,
            ) { v -> state.update { it.copy(profileFallbacksEnabled = v) } }
        }
        item(key = "online_status") {
            SettingSwitchRow(
                WqIcons.Sensors,
                "显示在线状态",
                "在会话、联系人和资料页显示真实在线状态",
                s.showOnlineStatus,
            ) { v -> state.update { it.copy(showOnlineStatus = v) } }
        }
        item(key = "friend_group_manual") {
            SettingSwitchRow(
                WqIcons.Contacts,
                "好友分组手动进入",
                "点击分组后查看好友列表",
                s.friendGroupManualEntry,
            ) { v -> state.update { it.copy(friendGroupManualEntry = v) } }
        }
    }
}

/** 群聊设置（原版 s5b.l）：群聊显示头像 / 合并连续消息头真实生效；昵称称号双行外壳。 */
@Composable
fun GroupSettingsPage(onBack: () -> Unit) {
    val state = LocalWqSettings.current
    val s = state.settings
    SettingsScaffold("群聊设置", onBack) {
        item(key = "page_note") {
            SettingPageNote("生效：群聊显示头像、合并连续消息头；演示（仅保存）：昵称称号双行")
        }
        item(key = "group_avatar") {
            SettingSwitchRow(
                WqIcons.AccountBox,
                "群聊显示头像",
                "在昵称左侧显示发送者头像",
                s.showGroupAvatar,
            ) { v -> state.update { it.copy(showGroupAvatar = v) } }
        }
        item(key = "nick_two_line") {
            SettingSwitchRow(
                WqIcons.Subtitles,
                "昵称称号双行",
                "开启后群聊昵称与称号分两行显示",
                s.nickTitleTwoLine,
            ) { v -> state.update { it.copy(nickTitleTwoLine = v) } }
        }
        item(key = "hide_repeated") {
            SettingSwitchRow(
                WqIcons.Merge,
                "合并连续消息头",
                "同一人连续发言仅显示一次头像和昵称",
                s.hideRepeatedSender,
            ) { v -> state.update { it.copy(hideRepeatedSender = v) } }
        }
    }
}
