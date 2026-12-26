package rebuild.shell.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.model.WqChatSummary
import rebuild.shell.ui.main.model.WqContact
import rebuild.shell.ui.main.settings.AiAstraPage
import rebuild.shell.ui.main.settings.AiMenuPage
import rebuild.shell.ui.main.settings.AiReplyPage
import rebuild.shell.ui.main.settings.AiServiceEditorPage
import rebuild.shell.ui.main.settings.AiServicesPage
import rebuild.shell.ui.main.settings.AiSummaryPage
import rebuild.shell.ui.main.settings.AppearanceSettingsPage
import rebuild.shell.ui.main.settings.ChatSettingsPage
import rebuild.shell.ui.main.settings.DeveloperSettingsPage
import rebuild.shell.ui.main.settings.DisplaySettingsPage
import rebuild.shell.ui.main.settings.GeneralSettingsPage
import rebuild.shell.ui.main.settings.GroupSettingsPage
import rebuild.shell.ui.main.settings.KeepAliveSettingsPage
import rebuild.shell.ui.main.settings.LocalWqSettings
import rebuild.shell.ui.main.settings.LocalWqSettingsOverlay
import rebuild.shell.ui.main.settings.MiaoAssistantPage
import rebuild.shell.ui.main.settings.MiaoScopePage
import rebuild.shell.ui.main.settings.NotificationSettingsPage
import rebuild.shell.ui.main.settings.SettingActionRow
import rebuild.shell.ui.main.settings.SettingChoiceSheet
import rebuild.shell.ui.main.settings.SettingConfirmDialog
import rebuild.shell.ui.main.settings.SettingsScaffold
import rebuild.shell.ui.main.settings.StorageSettingsPage
import rebuild.shell.ui.main.settings.WqSettingsOverlayController

/** 设置子页面（对齐原版设置子图 18 条路由；chatBackgroundPicker 为系统选图，我方以外壳行代替）。 */
sealed interface WqSettingsPage {
    data object Main : WqSettingsPage
    data object General : WqSettingsPage
    data object Appearance : WqSettingsPage
    data object KeepAlive : WqSettingsPage
    data object Notifications : WqSettingsPage
    data object Chat : WqSettingsPage
    data object Display : WqSettingsPage
    data object AiMenu : WqSettingsPage
    data object AiAstra : WqSettingsPage
    data object AiServices : WqSettingsPage
    data object AiServiceEditor : WqSettingsPage
    data object AiSummary : WqSettingsPage
    data object AiReply : WqSettingsPage
    data object Group : WqSettingsPage
    data object MiaoAssistant : WqSettingsPage
    data object MiaoScope : WqSettingsPage
    data object Storage : WqSettingsPage
    data object Developer : WqSettingsPage
}

/**
 * 设置（仿原版 1.8.7 设置子图）：
 * 首页 10 行 → 各子页；页内返回逐级回首页，首页返回回「我的」。
 * 所有页面共享 [LocalWqSettings] 状态（SharedPreferences 持久化）与页内 overlay（选择 sheet / 确认框）。
 */
@Composable
fun SettingsScreen(
    contacts: List<WqContact> = emptyList(),
    chats: List<WqChatSummary> = emptyList(),
    onBack: () -> Unit,
) {
    val overlay = remember { WqSettingsOverlayController() }
    var page by remember { mutableStateOf<WqSettingsPage>(WqSettingsPage.Main) }
    val blockBack = LocalWqSettings.current.settings.blockBackButton
    BackHandler(enabled = page != WqSettingsPage.Main && !blockBack) { page = WqSettingsPage.Main }
    val toMain: () -> Unit = { page = WqSettingsPage.Main }

    CompositionLocalProvider(LocalWqSettingsOverlay provides overlay) {
        Box(Modifier.fillMaxSize()) {
            when (val p = page) {
                WqSettingsPage.Main -> SettingsMainPage(onOpen = { page = it }, onBack = onBack)
                WqSettingsPage.General -> GeneralSettingsPage(onBack = toMain)
                WqSettingsPage.Appearance -> AppearanceSettingsPage(onBack = toMain)
                WqSettingsPage.KeepAlive -> KeepAliveSettingsPage(onBack = toMain)
                WqSettingsPage.Notifications -> NotificationSettingsPage(onBack = toMain)
                WqSettingsPage.Chat -> ChatSettingsPage(onBack = toMain)
                WqSettingsPage.Display -> DisplaySettingsPage(onBack = toMain)
                WqSettingsPage.AiMenu -> AiMenuPage(onBack = toMain, onOpen = { page = it })
                WqSettingsPage.AiAstra -> AiAstraPage(onBack = { page = WqSettingsPage.AiMenu })
                WqSettingsPage.AiServices -> AiServicesPage(
                    onBack = { page = WqSettingsPage.AiMenu },
                    onOpenEditor = { page = WqSettingsPage.AiServiceEditor },
                )
                WqSettingsPage.AiServiceEditor -> AiServiceEditorPage(onBack = { page = WqSettingsPage.AiServices })
                WqSettingsPage.AiSummary -> AiSummaryPage(onBack = { page = WqSettingsPage.AiMenu })
                WqSettingsPage.AiReply -> AiReplyPage(onBack = { page = WqSettingsPage.AiMenu })
                WqSettingsPage.Group -> GroupSettingsPage(onBack = toMain)
                WqSettingsPage.MiaoAssistant -> MiaoAssistantPage(
                    onBack = { page = WqSettingsPage.Developer },
                    onOpenScope = { page = WqSettingsPage.MiaoScope },
                )
                WqSettingsPage.MiaoScope -> MiaoScopePage(contacts = contacts) { page = WqSettingsPage.MiaoAssistant }
                WqSettingsPage.Storage -> StorageSettingsPage(chats = chats, onBack = toMain)
                WqSettingsPage.Developer -> DeveloperSettingsPage(
                    onBack = toMain,
                    onOpenMiao = { page = WqSettingsPage.MiaoAssistant },
                )
            }

            overlay.choice?.let { req ->
                SettingChoiceSheet(
                    title = req.title,
                    options = req.options,
                    selectedIndex = req.selectedIndex,
                    onSelect = { idx ->
                        overlay.choice = null
                        req.onSelect(idx)
                    },
                    onDismiss = { overlay.choice = null },
                )
            }
            overlay.confirm?.let { req ->
                SettingConfirmDialog(
                    title = req.title,
                    text = req.text,
                    onConfirm = {
                        overlay.confirm = null
                        req.onConfirm()
                    },
                    onDismiss = {
                        overlay.confirm = null
                        req.onDismiss()
                    },
                )
            }
        }
    }
}

/** 设置首页（原版 s5b.n）：10 行入口，顺序与原版一致（开发者选项默认可见）。 */
@Composable
private fun SettingsMainPage(onOpen: (WqSettingsPage) -> Unit, onBack: () -> Unit) {
    SettingsScaffold("设置", onBack) {
        item(key = "general") {
            SettingActionRow(WqIcons.Settings, "通用设置") { onOpen(WqSettingsPage.General) }
        }
        item(key = "appearance") {
            SettingActionRow(WqIcons.Palette, "外观主题") { onOpen(WqSettingsPage.Appearance) }
        }
        item(key = "keep_alive") {
            SettingActionRow(WqIcons.BatteryChargingFull, "保活设置") { onOpen(WqSettingsPage.KeepAlive) }
        }
        item(key = "notifications") {
            SettingActionRow(WqIcons.Notifications, "通知设置") { onOpen(WqSettingsPage.Notifications) }
        }
        item(key = "chat") {
            SettingActionRow(WqIcons.Chat, "聊天设置") { onOpen(WqSettingsPage.Chat) }
        }
        item(key = "display") {
            SettingActionRow(WqIcons.DisplaySettings, "显示与缩放") { onOpen(WqSettingsPage.Display) }
        }
        item(key = "ai") {
            SettingActionRow(WqIcons.AutoAwesome, "AI 功能设置") { onOpen(WqSettingsPage.AiMenu) }
        }
        item(key = "group") {
            SettingActionRow(WqIcons.Group, "群聊设置") { onOpen(WqSettingsPage.Group) }
        }
        item(key = "storage") {
            SettingActionRow(WqIcons.Storage, "存储空间") { onOpen(WqSettingsPage.Storage) }
        }
        item(key = "developer") {
            SettingActionRow(WqIcons.Build, "开发者选项") { onOpen(WqSettingsPage.Developer) }
        }
    }
}
