package rebuild.shell.ui.main.settings

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * 设置页状态（仿原版 q40 / AppSettings 字段，精简为 UI 层用到的子集）。
 * 真实生效项在 App / MainScreen / ChatDetail / ChatComposer / Theme 中接线；
 * 我方 UI 暂无对应能力的项只做外壳：控件可操作、持久化，但不产生实际效果。
 * 键名沿用原版 fl6.P0 的 SharedPreferences key（setting_*）；UI 独有项用 wq_*。
 */
data class WqSettings(
    // ── 通用设置（原版 s5b.k）──
    val hapticFeedback: Boolean = true,
    val keepScreenAwake: Boolean = false,
    val micGainLevel: Int = 0, // 0=关闭 1=轻度 ×1.5 2=中度 ×2.0 3=强力 ×3.0
    val blockBackButton: Boolean = false,
    val disableSwipeToDismiss: Boolean = false,
    val returnToChatsOnBack: Boolean = false,
    // ── 外观主题（原版 o50）──
    val themeColorHex: String? = null,
    // 新增（原版没有）：深色模式开关。null=跟随系统，true=强制深色，false=强制浅色。
    val darkModeOverride: Boolean? = null,
    val chatBackgroundSet: Boolean = false,
    val chatBackgroundDarken: Float = 0f,
    // ── 保活设置（原版 s5b.m）──
    val backgroundMessageServiceEnabled: Boolean = false,
    val systemHeartbeatKeepAliveEnabled: Boolean = false,
    // ── 通知设置（原版 s5b.o）──
    val notificationLevel: Int = 1, // 0=静默 1=普通 2=强提醒
    val incomingCallPresentation: Int = 0, // 0=全屏 1=通知
    // ── 聊天设置（原版 s5b.h）──
    val showBackToBottom: Boolean = true,
    val showBackToUnread: Boolean = true,
    val importantMessageJump: Boolean = true,
    val useSingleSendButton: Boolean = false,
    val quickSendButtonEnabled: Boolean = false,
    val emotionPickerDefaultPage: Int = 0, // 0=超级表情 1=QQ 黄脸 2=热门表情 3=收藏表情
    val profileAvatarBackground: Boolean = false,
    val profileTlcTransformation: Boolean = false,
    val swapInputVoiceButtons: Boolean = false,
    val hideChatVoiceButton: Boolean = false,
    val hideVoiceButton: Boolean = false,
    val muteHideInputBar: Boolean = false,
    val swipeReply: Boolean = false,
    val doubleTapReply: Boolean = false,
    val doubleTapSpeak: Boolean = false,
    val wideUrlMatch: Boolean = true,
    val highlightSelfMention: Boolean = true,
    val parseAtMember: Boolean = true,
    val animateMixedLottie: Boolean = false,
    val showEmojiReactions: Boolean = true,
    val replyWithAt: Boolean = true,
    val multiSelectAlbum: Boolean = true,
    val sendOriginalImages: Boolean = false,
    // ── 显示与缩放（原版 s5b.j）──
    val uiScale: Float = 1.0f,
    val screenMode: Int = 0, // 0=自动 1=圆屏 2=方屏
    val chatBottomBarLiftDp: Int? = null,
    val chatTextSizeSp: Float = 12f,
    /** 全局副标题滚动（true = 所有行副标题单行横向滚动；false = 换行显示）。 */
    val subtitleScroll: Boolean = true,
    val imageMaxHeightRatio: Float = 0.6f,
    val qzoneMiniAppCard: Boolean = true,
    val profileFallbacksEnabled: Boolean = true,
    val showOnlineStatus: Boolean = true,
    val friendGroupManualEntry: Boolean = false,
    // ── 群聊设置（原版 s5b.l）──
    val showGroupAvatar: Boolean = false,
    val nickTitleTwoLine: Boolean = false,
    val hideRepeatedSender: Boolean = false,
    // ── 猫娘助手（原版 gb7）──
    val miaoAssistantEnabled: Boolean = false,
    val miaoAppendEnabled: Boolean = false,
    val miaoAppendText: String = "喵",
    val miaoEmoticonEnabled: Boolean = false,
    val miaoReplacementRules: String = "",
    val miaoCustomEmoticons: String = "",
    val miaoTargetChatIds: Set<String> = emptySet(),
    // ── 开发者选项（原版 s5b.i）──
    val showRawMessageBody: Boolean = false,
    val astraReportMissingTools: Boolean = false,
    // ── AI 功能设置（原版 s5b.a–g；仅框架，不联网/不调用 AI）──
    val aiEnabled: Boolean = false,
    val aiServiceProvider: String = "onyx", // onyx / openai
    val astraEnabled: Boolean = false,
    val astraMultimodal: Boolean = false,
    val astraAutoGroupRequests: Boolean = false,
    val astraPrompt: String =
        "以自然、简洁、可靠的方式协助我；需要操作 WearQQ Nova 时先说明计划，并严格遵守审批要求。",
    val aiSummaryEnabled: Boolean = false,
    val summarizeUnread: Boolean = false,
    val summaryStyle: Int = 0, // 0=要点 1=一句话 2=详细
    val summaryLanguage: String = "auto",
    val summaryPromptMode: Int = 0, // 0=内置 Prompt 1=自定义 Prompt
    val summaryPrompt: String = "",
    val aiReplyEnabled: Boolean = false,
    val aiReplyPrompt: String =
        "请根据聊天上下文，以我的口吻生成一条简短、自然、得体的回复。只输出可以直接发送给对方的回复内容，不要解释。",
    val aiServiceName: String = "",
    val aiServiceBaseUrl: String = "",
    val aiServiceModel: String = "",
    val aiServiceApiKey: String = "",
    val aiServiceThinking: Boolean = false,
)

private const val WQ_SETTINGS_PREFS = "wq_ui_settings"

/**
 * 原版 qbc.a 语义：trim、去前缀 #、移除全部空白、转大写；必须为 6 位 [0-9A-F]，
 * 返回规范化的 `#RRGGBB`，否则 null。
 */
fun normalizeWqHexColor(text: String): String? {
    val s = text.trim().removePrefix("#").filterNot { it.isWhitespace() }.uppercase()
    if (s.length != 6) return null
    if (!s.all { it in '0'..'9' || it in 'A'..'F' }) return null
    return "#$s"
}

/** 6 位十六进制颜色（可带 # / 空白）→ 解析为 0xFFRRGGBB；非法返回 null。 */
fun parseWqHexColor(text: String): Int? {
    val hex = normalizeWqHexColor(text) ?: return null
    return 0xFF000000.toInt() or hex.substring(1).toLong(16).toInt()
}

@Stable
class WqSettingsState internal constructor(
    initial: WqSettings,
    private val prefs: SharedPreferences?,
) {
    var settings by mutableStateOf(initial)
        private set

    // 写盘节流：文本域每输入一个字符都会 state.update（触发整棵 UI 重组），
    // 这里把 SharedPreferences 的整表重写合并为 300ms 内最多一次（update 仍即时生效）。
    private val mainHandler = Handler(Looper.getMainLooper())
    private val persistRunnable = Runnable { persist(settings) }

    fun update(transform: (WqSettings) -> WqSettings) {
        settings = transform(settings)
        mainHandler.removeCallbacks(persistRunnable)
        mainHandler.postDelayed(persistRunnable, PERSIST_DEBOUNCE_MS)
    }

    /** 立即落盘（必要时可调用；下次 update 会重新计时）。 */
    fun flush() {
        mainHandler.removeCallbacks(persistRunnable)
        persist(settings)
    }

    private fun persist(s: WqSettings) {
        val e = prefs?.edit() ?: return
        e.putBoolean("setting_haptic", s.hapticFeedback)
        e.putBoolean("setting_awake", s.keepScreenAwake)
        e.putInt("setting_call_mic_gain_level", s.micGainLevel)
        e.putBoolean("setting_block_back_button", s.blockBackButton)
        e.putBoolean("setting_swipe_to_dismiss", !s.disableSwipeToDismiss)
        e.putBoolean("setting_return_to_chats_on_back", s.returnToChatsOnBack)
        val hex = s.themeColorHex
        if (hex == null) e.remove("setting_theme_color") else e.putString("setting_theme_color", hex)
        if (s.darkModeOverride == null) e.remove("wq_dark_mode_override")
        else e.putBoolean("wq_dark_mode_override", s.darkModeOverride)
        e.putBoolean("wq_chat_background_set", s.chatBackgroundSet)
        e.putFloat("wq_chat_background_darken", s.chatBackgroundDarken)
        e.putBoolean("setting_background_message_service", s.backgroundMessageServiceEnabled)
        e.putBoolean("setting_system_heartbeat_keep_alive", s.systemHeartbeatKeepAliveEnabled)
        e.putInt("setting_message_notification_level", s.notificationLevel)
        e.putInt("setting_incoming_call_presentation", s.incomingCallPresentation)
        e.putBoolean("setting_show_back_to_bottom", s.showBackToBottom)
        e.putBoolean("setting_show_back_to_unread", s.showBackToUnread)
        e.putBoolean("setting_important_message_jump", s.importantMessageJump)
        e.putBoolean("setting_use_single_send_button", s.useSingleSendButton)
        e.putBoolean("setting_quick_send_button", s.quickSendButtonEnabled)
        e.putInt("setting_emotion_picker_default_page", s.emotionPickerDefaultPage)
        e.putBoolean("setting_profile_avatar_background", s.profileAvatarBackground)
        e.putBoolean("setting_profile_tlc_transformation", s.profileTlcTransformation)
        e.putBoolean("setting_swap_input_voice_buttons", s.swapInputVoiceButtons)
        e.putBoolean("setting_hide_chat_voice", s.hideChatVoiceButton)
        e.putBoolean("setting_hide_voice", s.hideVoiceButton)
        e.putBoolean("setting_mute_hide_input_bar", s.muteHideInputBar)
        e.putBoolean("setting_swipe_reply", s.swipeReply)
        e.putBoolean("setting_double_reply", s.doubleTapReply)
        e.putBoolean("setting_double_speak", s.doubleTapSpeak)
        e.putBoolean("setting_wide_url", s.wideUrlMatch)
        e.putBoolean("setting_highlight_self_mention", s.highlightSelfMention)
        e.putBoolean("setting_parse_at_member", s.parseAtMember)
        e.putBoolean("setting_animate_mixed_lottie", s.animateMixedLottie)
        e.putBoolean("setting_show_emoji_reactions", s.showEmojiReactions)
        e.putBoolean("setting_reply_with_at", s.replyWithAt)
        e.putBoolean("setting_multi_select_album", s.multiSelectAlbum)
        e.putBoolean("setting_send_original_images", s.sendOriginalImages)
        e.putFloat("setting_ui_scale", s.uiScale)
        e.putInt("setting_screen_mode", s.screenMode)
        val lift = s.chatBottomBarLiftDp
        if (lift == null) e.remove("setting_chat_bottom_bar_lift_dp") else e.putInt("setting_chat_bottom_bar_lift_dp", lift)
        e.putFloat("setting_chat_text_size_sp", s.chatTextSizeSp)
        e.putBoolean("wq_subtitle_scroll", s.subtitleScroll)
        e.remove("wq_info_subtitle_wrap")
        e.putFloat("setting_image_height_ratio", s.imageMaxHeightRatio)
        e.putBoolean("setting_qzone_mini_app_card", s.qzoneMiniAppCard)
        e.putBoolean("setting_profile_fallbacks", s.profileFallbacksEnabled)
        e.putBoolean("setting_online_status", s.showOnlineStatus)
        e.putBoolean("setting_friend_group_manual_entry", s.friendGroupManualEntry)
        e.putBoolean("setting_group_avatar", s.showGroupAvatar)
        e.putBoolean("setting_nick_title_two_line", s.nickTitleTwoLine)
        e.putBoolean("setting_hide_repeated_sender", s.hideRepeatedSender)
        e.putBoolean("setting_miao_assistant_enabled", s.miaoAssistantEnabled)
        e.putBoolean("setting_miao_append_enabled", s.miaoAppendEnabled)
        e.putString("setting_miao_append_text", s.miaoAppendText)
        e.putBoolean("setting_miao_emoticon_enabled", s.miaoEmoticonEnabled)
        e.putString("setting_miao_replacement_rules", s.miaoReplacementRules)
        e.putString("setting_miao_custom_emoticons", s.miaoCustomEmoticons)
        e.putStringSet("setting_miao_target_chat_ids", s.miaoTargetChatIds)
        e.putBoolean("wq_show_raw_message_body", s.showRawMessageBody)
        e.putBoolean("wq_astra_report_missing_tools", s.astraReportMissingTools)
        e.putBoolean("setting_ai_enabled", s.aiEnabled)
        e.putString("wq_ai_service_provider", s.aiServiceProvider)
        e.putBoolean("setting_astra_enabled", s.astraEnabled)
        e.putBoolean("setting_astra_multimodal_enabled", s.astraMultimodal)
        e.putBoolean("setting_astra_auto_group_requests", s.astraAutoGroupRequests)
        e.putString("setting_astra_prompt", s.astraPrompt)
        e.putBoolean("setting_ai_summary_enabled", s.aiSummaryEnabled)
        e.putBoolean("setting_summarize_unread", s.summarizeUnread)
        e.putInt("setting_summarize_style", s.summaryStyle)
        e.putString("setting_summarize_language", s.summaryLanguage)
        e.putInt("setting_summary_prompt_mode", s.summaryPromptMode)
        e.putString("setting_summary_custom_prompt", s.summaryPrompt)
        e.putBoolean("setting_ai_reply_enabled", s.aiReplyEnabled)
        e.putString("setting_ai_reply_prompt", s.aiReplyPrompt)
        e.putString("wq_ai_service_name", s.aiServiceName)
        e.putString("wq_ai_service_base_url", s.aiServiceBaseUrl)
        e.putString("wq_ai_service_model", s.aiServiceModel)
        e.putString("wq_ai_service_api_key", s.aiServiceApiKey)
        e.putBoolean("wq_ai_service_thinking", s.aiServiceThinking)
        e.apply()
    }

    private companion object {
        const val PERSIST_DEBOUNCE_MS = 300L
    }
}

private fun loadWqSettings(p: SharedPreferences): WqSettings {
    val d = WqSettings()
    return WqSettings(
        hapticFeedback = p.getBoolean("setting_haptic", d.hapticFeedback),
        keepScreenAwake = p.getBoolean("setting_awake", d.keepScreenAwake),
        micGainLevel = p.getInt("setting_call_mic_gain_level", d.micGainLevel),
        blockBackButton = p.getBoolean("setting_block_back_button", d.blockBackButton),
        disableSwipeToDismiss = !p.getBoolean("setting_swipe_to_dismiss", !d.disableSwipeToDismiss),
        returnToChatsOnBack = p.getBoolean("setting_return_to_chats_on_back", d.returnToChatsOnBack),
        themeColorHex = p.getString("setting_theme_color", d.themeColorHex),
        darkModeOverride = if (p.contains("wq_dark_mode_override")) p.getBoolean("wq_dark_mode_override", false) else null,
        chatBackgroundSet = p.getBoolean("wq_chat_background_set", d.chatBackgroundSet),
        chatBackgroundDarken = p.getFloat("wq_chat_background_darken", d.chatBackgroundDarken),
        backgroundMessageServiceEnabled = p.getBoolean("setting_background_message_service", d.backgroundMessageServiceEnabled),
        systemHeartbeatKeepAliveEnabled = p.getBoolean("setting_system_heartbeat_keep_alive", d.systemHeartbeatKeepAliveEnabled),
        notificationLevel = p.getInt("setting_message_notification_level", d.notificationLevel),
        incomingCallPresentation = p.getInt("setting_incoming_call_presentation", d.incomingCallPresentation),
        showBackToBottom = p.getBoolean("setting_show_back_to_bottom", d.showBackToBottom),
        showBackToUnread = p.getBoolean("setting_show_back_to_unread", d.showBackToUnread),
        importantMessageJump = p.getBoolean("setting_important_message_jump", d.importantMessageJump),
        useSingleSendButton = p.getBoolean("setting_use_single_send_button", d.useSingleSendButton),
        quickSendButtonEnabled = p.getBoolean("setting_quick_send_button", d.quickSendButtonEnabled),
        emotionPickerDefaultPage = p.getInt("setting_emotion_picker_default_page", d.emotionPickerDefaultPage),
        profileAvatarBackground = p.getBoolean("setting_profile_avatar_background", d.profileAvatarBackground),
        profileTlcTransformation = p.getBoolean("setting_profile_tlc_transformation", d.profileTlcTransformation),
        swapInputVoiceButtons = p.getBoolean("setting_swap_input_voice_buttons", d.swapInputVoiceButtons),
        hideChatVoiceButton = p.getBoolean("setting_hide_chat_voice", d.hideChatVoiceButton),
        hideVoiceButton = p.getBoolean("setting_hide_voice", d.hideVoiceButton),
        muteHideInputBar = p.getBoolean("setting_mute_hide_input_bar", d.muteHideInputBar),
        swipeReply = p.getBoolean("setting_swipe_reply", d.swipeReply),
        doubleTapReply = p.getBoolean("setting_double_reply", d.doubleTapReply),
        doubleTapSpeak = p.getBoolean("setting_double_speak", d.doubleTapSpeak),
        wideUrlMatch = p.getBoolean("setting_wide_url", d.wideUrlMatch),
        highlightSelfMention = p.getBoolean("setting_highlight_self_mention", d.highlightSelfMention),
        parseAtMember = p.getBoolean("setting_parse_at_member", d.parseAtMember),
        animateMixedLottie = p.getBoolean("setting_animate_mixed_lottie", d.animateMixedLottie),
        showEmojiReactions = p.getBoolean("setting_show_emoji_reactions", d.showEmojiReactions),
        replyWithAt = p.getBoolean("setting_reply_with_at", d.replyWithAt),
        multiSelectAlbum = p.getBoolean("setting_multi_select_album", d.multiSelectAlbum),
        sendOriginalImages = p.getBoolean("setting_send_original_images", d.sendOriginalImages),
        uiScale = p.getFloat("setting_ui_scale", d.uiScale),
        screenMode = p.getInt("setting_screen_mode", d.screenMode),
        chatBottomBarLiftDp = if (p.contains("setting_chat_bottom_bar_lift_dp")) p.getInt("setting_chat_bottom_bar_lift_dp", 0) else null,
        chatTextSizeSp = p.getFloat("setting_chat_text_size_sp", d.chatTextSizeSp),
        subtitleScroll = p.getBoolean(
            "wq_subtitle_scroll",
            if (p.contains("wq_info_subtitle_wrap")) !p.getBoolean("wq_info_subtitle_wrap", false) else d.subtitleScroll,
        ),
        imageMaxHeightRatio = p.getFloat("setting_image_height_ratio", d.imageMaxHeightRatio),
        qzoneMiniAppCard = p.getBoolean("setting_qzone_mini_app_card", d.qzoneMiniAppCard),
        profileFallbacksEnabled = p.getBoolean("setting_profile_fallbacks", d.profileFallbacksEnabled),
        showOnlineStatus = p.getBoolean("setting_online_status", d.showOnlineStatus),
        friendGroupManualEntry = p.getBoolean("setting_friend_group_manual_entry", d.friendGroupManualEntry),
        showGroupAvatar = p.getBoolean("setting_group_avatar", d.showGroupAvatar),
        nickTitleTwoLine = p.getBoolean("setting_nick_title_two_line", d.nickTitleTwoLine),
        hideRepeatedSender = p.getBoolean("setting_hide_repeated_sender", d.hideRepeatedSender),
        miaoAssistantEnabled = p.getBoolean("setting_miao_assistant_enabled", d.miaoAssistantEnabled),
        miaoAppendEnabled = p.getBoolean("setting_miao_append_enabled", d.miaoAppendEnabled),
        miaoAppendText = p.getString("setting_miao_append_text", d.miaoAppendText) ?: d.miaoAppendText,
        miaoEmoticonEnabled = p.getBoolean("setting_miao_emoticon_enabled", d.miaoEmoticonEnabled),
        miaoReplacementRules = p.getString("setting_miao_replacement_rules", d.miaoReplacementRules) ?: d.miaoReplacementRules,
        miaoCustomEmoticons = p.getString("setting_miao_custom_emoticons", d.miaoCustomEmoticons) ?: d.miaoCustomEmoticons,
        miaoTargetChatIds = p.getStringSet("setting_miao_target_chat_ids", d.miaoTargetChatIds) ?: emptySet(),
        showRawMessageBody = p.getBoolean("wq_show_raw_message_body", d.showRawMessageBody),
        astraReportMissingTools = p.getBoolean("wq_astra_report_missing_tools", d.astraReportMissingTools),
        aiEnabled = p.getBoolean("setting_ai_enabled", d.aiEnabled),
        aiServiceProvider = p.getString("wq_ai_service_provider", d.aiServiceProvider) ?: d.aiServiceProvider,
        astraEnabled = p.getBoolean("setting_astra_enabled", d.astraEnabled),
        astraMultimodal = p.getBoolean("setting_astra_multimodal_enabled", d.astraMultimodal),
        astraAutoGroupRequests = p.getBoolean("setting_astra_auto_group_requests", d.astraAutoGroupRequests),
        astraPrompt = p.getString("setting_astra_prompt", d.astraPrompt) ?: d.astraPrompt,
        aiSummaryEnabled = p.getBoolean("setting_ai_summary_enabled", d.aiSummaryEnabled),
        summarizeUnread = p.getBoolean("setting_summarize_unread", d.summarizeUnread),
        summaryStyle = p.getInt("setting_summarize_style", d.summaryStyle),
        summaryLanguage = p.getString("setting_summarize_language", d.summaryLanguage) ?: d.summaryLanguage,
        summaryPromptMode = p.getInt("setting_summary_prompt_mode", d.summaryPromptMode),
        summaryPrompt = p.getString("setting_summary_custom_prompt", d.summaryPrompt) ?: d.summaryPrompt,
        aiReplyEnabled = p.getBoolean("setting_ai_reply_enabled", d.aiReplyEnabled),
        aiReplyPrompt = p.getString("setting_ai_reply_prompt", d.aiReplyPrompt) ?: d.aiReplyPrompt,
        aiServiceName = p.getString("wq_ai_service_name", d.aiServiceName) ?: d.aiServiceName,
        aiServiceBaseUrl = p.getString("wq_ai_service_base_url", d.aiServiceBaseUrl) ?: d.aiServiceBaseUrl,
        aiServiceModel = p.getString("wq_ai_service_model", d.aiServiceModel) ?: d.aiServiceModel,
        aiServiceApiKey = p.getString("wq_ai_service_api_key", d.aiServiceApiKey) ?: d.aiServiceApiKey,
        aiServiceThinking = p.getBoolean("wq_ai_service_thinking", d.aiServiceThinking),
    )
}

@Composable
fun rememberWqSettingsState(): WqSettingsState {
    val app = LocalContext.current.applicationContext
    return remember(app) {
        val prefs = app.getSharedPreferences(WQ_SETTINGS_PREFS, Context.MODE_PRIVATE)
        WqSettingsState(loadWqSettings(prefs), prefs)
    }
}

/** 全局入口（未挂 Provider 时是默认空实例，安全可读）。 */
val LocalWqSettings = staticCompositionLocalOf { WqSettingsState(WqSettings(), null) }
