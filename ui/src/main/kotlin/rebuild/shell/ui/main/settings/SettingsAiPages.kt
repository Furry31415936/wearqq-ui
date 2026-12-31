package rebuild.shell.ui.main.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.WqSettingsPage
import rebuild.shell.ui.main.components.WqOptionRow
import rebuild.shell.ui.main.model.ContactKind
import rebuild.shell.ui.main.model.WqContact

private val SummaryStyleLabels = listOf("要点", "一句话", "详细")
private val SummaryPromptModeLabels = listOf("内置 Prompt", "自定义 Prompt")
private val SummaryLanguageCodes = listOf("auto", "zh", "en", "ja", "ko", "fr", "de", "es", "ru", "pt", "ar")
private val SummaryLanguageLabels = listOf(
    "自动", "中文", "English", "日本語", "한국어", "Français", "Deutsch", "Español", "Русский", "Português", "العربية",
)

private fun summaryLanguageLabel(code: String): String {
    val idx = SummaryLanguageCodes.indexOf(code)
    return if (idx >= 0) SummaryLanguageLabels[idx] else SummaryLanguageLabels[0]
}

/** AI 功能设置菜单（原版 s5b.e / 路由 summary）。整体只做框架：仅本地状态，不联网、不调用 AI。 */
@Composable
fun AiMenuPage(onBack: () -> Unit, onOpen: (WqSettingsPage) -> Unit) {
    val state = LocalWqSettings.current
    val s = state.settings
    val providerSubtitle =
        if (s.aiServiceProvider == "onyx") "当前：Onyx AI"
        else "当前：" + (s.aiServiceName.ifBlank { s.aiServiceModel }).ifBlank { "未配置模型" }
    SettingsScaffold("AI 功能设置", onBack) {
        item(key = "page_note") {
            SettingPageNote("AI 功能为演示框架：所有开关/配置仅保存，不联网、不调用模型")
        }
        item(key = "ai_enabled") {
            SettingSwitchRow(
                WqIcons.Build,
                "AI 服务",
                "关闭后停止所有 AI 请求，并隐藏 Astra 入口",
                s.aiEnabled,
            ) { v -> state.update { it.copy(aiEnabled = v) } }
        }
        item(key = "providers") {
            SettingActionRow(WqIcons.ModelTraining, "服务商与模型", providerSubtitle) {
                onOpen(WqSettingsPage.AiServices)
            }
        }
        // 「AI 服务」关闭时隐藏 Astra 入口（与开关副标题的说明一致）。
        if (s.aiEnabled) {
            item(key = "astra") {
                SettingActionRow(WqIcons.SmartToy, "Astra 助手", "功能权限、多模态和独立 Prompt") {
                    onOpen(WqSettingsPage.AiAstra)
                }
            }
        }
        item(key = "summary") {
            SettingActionRow(WqIcons.Summarize, "AI 总结", "总结风格、语言和独立 Prompt") {
                onOpen(WqSettingsPage.AiSummary)
            }
        }
        item(key = "reply") {
            SettingActionRow(WqIcons.Reply, "AI 回复", "智能回复开关和独立 Prompt") {
                onOpen(WqSettingsPage.AiReply)
            }
        }
    }
}

/** Astra 助手（原版 s5b.g）：开关 + 独立 Prompt 编辑（框架）。 */
@Composable
fun AiAstraPage(onBack: () -> Unit) {
    val state = LocalWqSettings.current
    val s = state.settings
    SettingsScaffold("Astra 助手", onBack) {
        item(key = "page_note") {
            SettingPageNote("演示框架：仅保存设置，不调用模型")
        }
        item(key = "enabled") {
            SettingSwitchRow(
                WqIcons.SmartToy,
                "启用 Astra",
                "在会话列表和好友列表中显示 Astra",
                s.astraEnabled,
            ) { v -> state.update { it.copy(astraEnabled = v) } }
        }
        item(key = "multimodal") {
            SettingSwitchRow(
                WqIcons.Image,
                "多模态输入",
                "允许向支持多模态的模型发送图片",
                s.astraMultimodal,
                enabled = s.astraEnabled,
            ) { v -> state.update { it.copy(astraMultimodal = v) } }
        }
        item(key = "auto_group") {
            SettingSwitchRow(
                WqIcons.Extension,
                "分析入群申请",
                "执行同意或拒绝操作前仍需审批",
                s.astraAutoGroupRequests,
                enabled = s.astraEnabled,
            ) { v -> state.update { it.copy(astraAutoGroupRequests = v) } }
        }
        item(key = "prompt") {
            SettingTextField(
                label = "Astra Prompt",
                value = s.astraPrompt,
                onValueChange = { v -> state.update { it.copy(astraPrompt = v) } },
                icon = WqIcons.Edit,
                maxLines = 4,
            )
        }
    }
}

/** AI 服务列表（原版 s5b.d）：当前 Onyx AI + 新增服务配置（框架）。 */
@Composable
fun AiServicesPage(onBack: () -> Unit, onOpenEditor: () -> Unit) {
    val state = LocalWqSettings.current
    val s = state.settings
    val hasCustom = s.aiServiceName.isNotBlank() || s.aiServiceBaseUrl.isNotBlank() ||
        s.aiServiceModel.isNotBlank() || s.aiServiceApiKey.isNotBlank()
    SettingsScaffold("服务商与模型", onBack) {
        item(key = "page_note") {
            SettingPageNote("演示框架：仅保存配置，不联网")
        }
        item(key = "onyx") {
            SettingActionRow(
                WqIcons.Hub,
                "Onyx AI",
                if (s.aiServiceProvider == "onyx") "已选择" else "",
                selected = s.aiServiceProvider == "onyx",
            ) {
                state.update { it.copy(aiServiceProvider = "onyx") }
            }
        }
        // 已保存的自定义服务：可设为当前服务（「服务商与模型」副标题同步显示）。
        if (hasCustom) {
            val label = s.aiServiceName.ifBlank { s.aiServiceModel.ifBlank { "自定义服务" } }
            item(key = "custom_service") {
                SettingActionRow(
                    WqIcons.Hub,
                    label,
                    if (s.aiServiceProvider == "custom") "已选择" else "点击设为当前服务",
                    selected = s.aiServiceProvider == "custom",
                ) {
                    state.update { it.copy(aiServiceProvider = "custom") }
                }
            }
        }
        item(key = "add_service") {
            SettingActionRow(
                WqIcons.Add,
                if (hasCustom) "编辑服务配置" else "新增服务配置",
                "保存独立的名称、地址、模型与 API Key",
            ) { onOpenEditor() }
        }
    }
}

/** AI 服务编辑（原版 s5b.b）：配置名称 / Base URL / 模型名称 / API Key / 启用模型思考（框架，本地保存）。 */
@Composable
fun AiServiceEditorPage(onBack: () -> Unit) {
    val state = LocalWqSettings.current
    val s = state.settings
    val isEditing = s.aiServiceName.isNotBlank() || s.aiServiceBaseUrl.isNotBlank() ||
        s.aiServiceModel.isNotBlank() || s.aiServiceApiKey.isNotBlank()
    SettingsScaffold(if (isEditing) "编辑服务" else "新增服务", onBack) {
        item(key = "page_note") {
            SettingPageNote("演示框架：配置仅保存在本机，不联网")
        }
        item(key = "name") {
            SettingTextField(
                label = "配置名称（留空则使用模型名-Key后四位）",
                value = s.aiServiceName,
                onValueChange = { v -> state.update { it.copy(aiServiceName = v) } },
                icon = WqIcons.Edit,
                singleLine = true,
            )
        }
        item(key = "base_url") {
            SettingTextField(
                label = "Base URL（支持完整地址）",
                value = s.aiServiceBaseUrl,
                onValueChange = { v -> state.update { it.copy(aiServiceBaseUrl = v) } },
                icon = WqIcons.Link,
                singleLine = true,
            )
        }
        item(key = "model") {
            SettingTextField(
                label = "模型名称",
                value = s.aiServiceModel,
                onValueChange = { v -> state.update { it.copy(aiServiceModel = v) } },
                icon = WqIcons.ModelTraining,
                singleLine = true,
            )
        }
        item(key = "api_key") {
            SettingTextField(
                label = if (s.aiServiceApiKey.isNotBlank()) "API Key 已配置，留空不修改" else "API Key",
                value = s.aiServiceApiKey,
                // 留空不覆盖：已有 Key 时把输入框清空不会抹掉已保存的 Key；输入的文本以「•」遮罩显示。
                onValueChange = { v ->
                    if (v.isNotEmpty() || s.aiServiceApiKey.isEmpty()) {
                        state.update { it.copy(aiServiceApiKey = v) }
                    }
                },
                icon = WqIcons.Edit,
                singleLine = true,
                obscure = true,
            )
        }
        item(key = "thinking") {
            SettingSwitchRow(
                WqIcons.Tune,
                "启用模型思考",
                "仅对该服务配置生效",
                s.aiServiceThinking,
            ) { v -> state.update { it.copy(aiServiceThinking = v) } }
        }
    }
}

/** AI 总结（原版 s5b.f）：开关 + 风格/语言/Prompt 模式选择 + Prompt 编辑（框架）。 */
@Composable
fun AiSummaryPage(onBack: () -> Unit) {
    val state = LocalWqSettings.current
    val overlay = LocalWqSettingsOverlay.current
    val s = state.settings
    SettingsScaffold("AI 总结", onBack) {
        item(key = "page_note") {
            SettingPageNote("演示框架：仅保存设置，不调用模型")
        }
        item(key = "enabled") {
            SettingSwitchRow(
                WqIcons.Summarize,
                "启用 AI 总结",
                "允许总结聊天记录与未读消息",
                s.aiSummaryEnabled,
            ) { v -> state.update { it.copy(aiSummaryEnabled = v) } }
        }
        item(key = "unread") {
            SettingSwitchRow(
                WqIcons.MarkChatUnread,
                "总结未读消息",
                "未读超过 20 条时显示 AI 总结按钮",
                s.summarizeUnread,
            ) { v -> state.update { it.copy(summarizeUnread = v) } }
        }
        item(key = "style") {
            SettingActionRow(
                WqIcons.Tune,
                "总结风格",
                SummaryStyleLabels.getOrElse(s.summaryStyle) { SummaryStyleLabels[0] },
            ) {
                overlay.showChoice("总结风格", SummaryStyleLabels, s.summaryStyle) { i ->
                    state.update { it.copy(summaryStyle = i) }
                }
            }
        }
        item(key = "language") {
            SettingActionRow(
                WqIcons.Translate,
                "总结语言",
                summaryLanguageLabel(s.summaryLanguage),
            ) {
                val idx = SummaryLanguageCodes.indexOf(s.summaryLanguage).coerceAtLeast(0)
                overlay.showChoice("总结语言", SummaryLanguageLabels, idx) { i ->
                    state.update { it.copy(summaryLanguage = SummaryLanguageCodes[i]) }
                }
            }
        }
        item(key = "prompt_mode") {
            SettingActionRow(
                WqIcons.Description,
                "总结 Prompt",
                SummaryPromptModeLabels.getOrElse(s.summaryPromptMode) { SummaryPromptModeLabels[0] },
            ) {
                overlay.showChoice("总结 Prompt", SummaryPromptModeLabels, s.summaryPromptMode) { i ->
                    state.update { it.copy(summaryPromptMode = i) }
                }
            }
        }
        item(key = "prompt") {
            SettingTextField(
                label = "AI 总结 Prompt",
                value = s.summaryPrompt,
                onValueChange = { v -> state.update { it.copy(summaryPrompt = v) } },
                icon = WqIcons.Edit,
                maxLines = 4,
            )
        }
    }
}

/** AI 回复（原版 s5b.a）：开关 + Prompt 编辑 + 自训练语言风格入口（框架）。 */
@Composable
fun AiReplyPage(onBack: () -> Unit) {
    val state = LocalWqSettings.current
    val s = state.settings
    SettingsScaffold("AI 回复", onBack) {
        item(key = "page_note") {
            SettingPageNote("演示框架：仅保存设置，不调用模型")
        }
        item(key = "enabled") {
            SettingSwitchRow(
                WqIcons.Reply,
                "启用 AI 回复",
                "根据目标消息和附近上下文生成回复",
                s.aiReplyEnabled,
            ) { v -> state.update { it.copy(aiReplyEnabled = v) } }
        }
        item(key = "prompt") {
            SettingTextField(
                label = "AI 回复 Prompt",
                value = s.aiReplyPrompt,
                onValueChange = { v -> state.update { it.copy(aiReplyPrompt = v) } },
                icon = WqIcons.Edit,
                maxLines = 4,
            )
        }
        item(key = "style_training") {
            SettingActionRow(
                WqIcons.School,
                "自训练语言风格",
                "通过模拟群聊学习你的真实回复习惯",
            ) {
                // 外壳：原版进入 aiReplyStyleTraining 流程，我方暂未实现。
            }
        }
    }
}

/** 猫娘助手（原版 gb7.b）：全部为外壳（改写规则可编辑并持久化，但不改写消息）。 */
@Composable
fun MiaoAssistantPage(
    onBack: () -> Unit,
    onOpenScope: () -> Unit,
) {
    val state = LocalWqSettings.current
    val s = state.settings
    SettingsScaffold("猫娘助手", onBack) {
        item(key = "page_note") {
            SettingPageNote("演示设置：以下各项仅保存，不改变实际行为")
        }
        item(key = "enabled") {
            SettingSwitchRow(
                WqIcons.Pets,
                "启用猫娘助手",
                "发送文字消息时自动改写",
                s.miaoAssistantEnabled,
            ) { v -> state.update { it.copy(miaoAssistantEnabled = v) } }
        }
        item(key = "scope") {
            SettingActionRow(
                WqIcons.Group,
                "生效范围",
                if (s.miaoTargetChatIds.isEmpty()) "所有好友和群聊" else "仅已选择的 ${s.miaoTargetChatIds.size} 个会话",
            ) { onOpenScope() }
        }
        item(key = "append") {
            SettingSwitchRow(
                WqIcons.Segment,
                "断句追加",
                "在每个断句后追加指定文本",
                s.miaoAppendEnabled,
            ) { v -> state.update { it.copy(miaoAppendEnabled = v) } }
        }
        item(key = "append_text") {
            SettingTextField(
                label = "追加内容（默认：喵）",
                value = s.miaoAppendText,
                onValueChange = { v -> state.update { it.copy(miaoAppendText = v) } },
                icon = WqIcons.Edit,
                singleLine = true,
            )
        }
        item(key = "emoticon") {
            SettingSwitchRow(
                WqIcons.Mood,
                "句末颜文字",
                "在整条消息末尾附加随机颜文字",
                s.miaoEmoticonEnabled,
            ) { v -> state.update { it.copy(miaoEmoticonEnabled = v) } }
        }
        item(key = "rules") {
            SettingTextField(
                label = "每行：原词=替换词，支持＝和→",
                value = s.miaoReplacementRules,
                onValueChange = { v -> state.update { it.copy(miaoReplacementRules = v) } },
                icon = WqIcons.FindReplace,
                maxLines = 4,
            )
        }
        item(key = "custom_emoticons") {
            SettingTextField(
                label = "自定义颜文字，每行一个；留空使用内置",
                value = s.miaoCustomEmoticons,
                onValueChange = { v -> state.update { it.copy(miaoCustomEmoticons = v) } },
                icon = WqIcons.SentimentVerySatisfied,
                maxLines = 4,
            )
        }
    }
}

/** 生效范围（原版 gb7.a）：多选好友/群聊；空集 = 所有好友和群聊。 */
@Composable
fun MiaoScopePage(
    contacts: List<WqContact>,
    onBack: () -> Unit,
) {
    val state = LocalWqSettings.current
    val s = state.settings
    val cs = MaterialTheme.colorScheme
    SettingsScaffold("生效范围", onBack) {
        item(key = "page_note") {
            SettingPageNote("演示设置：仅保存生效范围的勾选")
        }
        item(key = "hint") {
            Text(
                "未选择时对所有好友和群聊生效",
                color = cs.onSurfaceVariant,
                style = MaterialTheme.typography.bodyExtraSmall,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 2.dp),
            )
        }
        if (contacts.isEmpty()) {
            item(key = "empty") {
                Text(
                    "暂无可选会话",
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp),
                )
            }
        }
        contacts.forEach { c ->
            val key = c.chatId ?: c.id
            item(key = "scope_${c.id}") {
                val selected = key in s.miaoTargetChatIds
                val content = if (selected) cs.onPrimaryContainer else cs.onSurface
                WqOptionRow(
                    title = c.name,
                    modifier = Modifier.clickable {
                        state.update { cur ->
                            val next = if (selected) cur.miaoTargetChatIds - key else cur.miaoTargetChatIds + key
                            cur.copy(miaoTargetChatIds = next)
                        }
                    },
                    icon = if (c.kind == ContactKind.Group) WqIcons.Group else WqIcons.Person,
                    containerColor = if (selected) cs.primaryContainer else cs.surfaceContainer,
                    contentColor = content,
                    trailing = if (selected) {
                        {
                            Icon(
                                WqIcons.Check,
                                contentDescription = "已选择",
                                tint = content,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else null,
                )
            }
        }
    }
}
