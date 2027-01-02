package rebuild.shell.ui.main.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import kotlinx.coroutines.launch
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.LocalWqToast
import rebuild.shell.ui.main.components.WqEdgeButton
import rebuild.shell.ui.main.components.WqOptionRow
import rebuild.shell.ui.main.model.WqChatMessage
import rebuild.shell.ui.main.model.WqChatSummary
import rebuild.shell.ui.main.storage.WqStorageCategory
import rebuild.shell.ui.main.storage.WqStorageUsage
import rebuild.shell.ui.main.storage.wqChatLocalBytes
import rebuild.shell.ui.main.storage.wqClearCache
import rebuild.shell.ui.main.storage.wqClearChatMediaCache
import rebuild.shell.ui.main.storage.wqFormatBytes
import rebuild.shell.ui.main.storage.wqScanStorage
import rebuild.shell.ui.main.storage.wqStorageAllTypesSelected
import rebuild.shell.ui.main.storage.wqStorageChatsSelectable
import rebuild.shell.ui.main.storage.wqStorageCleanEnabled
import rebuild.shell.ui.main.storage.wqStorageCleanSubtitle
import rebuild.shell.ui.main.storage.wqStorageCleanTitle
import rebuild.shell.ui.main.storage.wqStorageConfirmText
import rebuild.shell.ui.main.storage.wqStorageConfirmTitle
import rebuild.shell.ui.main.storage.wqStorageSelectAllEnabled
import rebuild.shell.ui.main.storage.wqStorageSelectAllSubtitle
import rebuild.shell.ui.main.storage.wqStorageSelectAllTitle

/** 开发者选项（原版 s5b.i）：显示原始消息体 / Astra 报告缺失工具 / 猫娘助手入口。 */
@Composable
fun DeveloperSettingsPage(
    onBack: () -> Unit,
    onOpenMiao: () -> Unit,
) {
    val state = LocalWqSettings.current
    val s = state.settings
    SettingsScaffold("开发者选项", onBack) {
        item(key = "page_note") {
            SettingPageNote("演示设置：以下各项仅保存，不产生实际效果")
        }
        item(key = "raw_body") {
            SettingSwitchRow(
                WqIcons.BugReport,
                "显示原始消息体",
                "以纯文本显示内核返回的 MsgRecord",
                s.showRawMessageBody,
            ) { v -> state.update { it.copy(showRawMessageBody = v) } }
        }
        item(key = "report_tools") {
            SettingSwitchRow(
                WqIcons.Extension,
                "Astra 报告缺失工具",
                "无法完成时向开发者说明需要新增的能力",
                s.astraReportMissingTools,
            ) { v -> state.update { it.copy(astraReportMissingTools = v) } }
        }
        item(key = "miao") {
            SettingActionRow(WqIcons.Pets, "猫娘助手", null) { onOpenMiao() }
        }
    }
}

/**
 * 存储空间（原版 `enb.c`）：真实统计应用 cacheDir / filesDir 的占用；
 * 分类行（系统 Checkbox，行尾）默认四类全选；「清理所选内容」一行随模式切换：
 * - 四类全选：「全部清除，包含聊天文字」，需先选会话；经 `WqBackend.clearChatLocalData`
 *   清所选会话聊天记录并删除该会话 `chat_media` 媒体缓存（不影响其他会话缓存）；
 * - 未全选类型：只清所选类型的缓存文件（保留聊天文字），会话行与全选行禁用。
 * 底部边缘按钮（上箭头）回到列表顶部。
 */
@Composable
fun StorageSettingsPage(
    chats: List<WqChatSummary>,
    messages: Map<String, List<WqChatMessage>> = emptyMap(),
    onClearChatLocalData: (Set<String>) -> Unit = {},
    onBack: () -> Unit,
) {
    val overlay = LocalWqSettingsOverlay.current
    val toast = LocalWqToast.current
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    var selectedChats by remember { mutableStateOf(setOf<String>()) }
    var selectedTypes by remember { mutableStateOf(WqStorageCategory.entries.toSet()) }
    var usage by remember { mutableStateOf(WqStorageUsage()) }
    var refreshTick by remember { mutableStateOf(0) }
    var cleaning by remember { mutableStateOf(false) }
    // 进入页面 / 清理后重新扫描真实占用（IO 线程，不阻塞 UI）。
    LaunchedEffect(refreshTick) { usage = wqScanStorage(context) }

    val chatIds = remember(chats) { chats.map { it.id }.toSet() }
    val selectedIds = remember(selectedChats, chatIds) { selectedChats intersect chatIds }
    val allTypes = wqStorageAllTypesSelected(selectedTypes)
    val cleanEnabled = wqStorageCleanEnabled(allTypes, selectedTypes, selectedIds, cleaning)
    val allChatsSelected = chats.isNotEmpty() && selectedIds.size == chats.size
    val selectAllEnabled = wqStorageSelectAllEnabled(allTypes, chats.size, cleaning)
    val chatsSelectable = wqStorageChatsSelectable(allTypes, cleaning)

    SettingsScaffold(
        title = "存储空间",
        onBack = onBack,
        listState = listState,
        edge = {
            WqEdgeButton(
                icon = WqIcons.KeyboardArrowUp,
                contentDescription = "回到顶部",
                onClick = { scope.launch { listState.scrollToItem(0) } },
            )
        },
    ) {
        item(key = "page_note") {
            SettingPageNote("真实统计应用内部缓存与本地文件；四类缓存全选并选会话时为「全部清除，包含聊天文字」（清所选会话的聊天记录与该会话的媒体缓存），只清所选类型缓存时保留聊天文字")
        }
        item(key = "usage") {
            Column(
                modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
                    .background(cs.surfaceContainer).padding(horizontal = 10.dp, vertical = 10.dp),
            ) {
                Text("WearQQ Nova 当前占用", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall)
                Spacer(Modifier.size(2.dp))
                Text(wqFormatBytes(usage.totalBytes), color = cs.onSurface, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.size(2.dp))
                Text(
                    "缓存 ${wqFormatBytes(usage.cacheBytes)} · 本地文件 ${wqFormatBytes(usage.filesBytes)}",
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyExtraSmall,
                )
            }
        }
        item(key = "type_hint") {
            Text(
                "选择要清理的缓存类型（可多选）",
                color = cs.onSurfaceVariant,
                style = MaterialTheme.typography.bodyExtraSmall,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            )
        }
        WqStorageCategory.entries.forEach { cat ->
            item(key = "cat_${cat.name}") {
                val checked = cat in selectedTypes
                WqOptionRow(
                    title = cat.label,
                    icon = when (cat) {
                        WqStorageCategory.Image -> WqIcons.Image
                        WqStorageCategory.Video -> WqIcons.VideoLibrary
                        WqStorageCategory.Voice -> WqIcons.Mic
                        WqStorageCategory.Other -> WqIcons.Folder
                    },
                    modifier = Modifier.toggleable(
                        value = checked,
                        enabled = !cleaning,
                        role = Role.Checkbox,
                    ) { on ->
                        selectedTypes = if (on) selectedTypes + cat else selectedTypes - cat
                    },
                    trailing = { StorageSystemCheckbox(checked) },
                    containerColor = if (checked) cs.primaryContainer else cs.surfaceContainer,
                    contentColor = if (checked) cs.onPrimaryContainer else cs.onSurface,
                )
            }
        }
        item(key = "clean") {
            WqOptionRow(
                title = wqStorageCleanTitle(cleaning),
                subtitle = wqStorageCleanSubtitle(allTypes),
                icon = WqIcons.DeleteSweep,
                iconTint = cs.primary,
                modifier = Modifier.clickable(enabled = cleanEnabled) {
                    if (allTypes) {
                        val ids = selectedIds
                        overlay.showConfirm(
                            title = wqStorageConfirmTitle(true),
                            text = wqStorageConfirmText(true, ids.size),
                            onConfirm = {
                                if (!cleaning) {
                                    cleaning = true
                                    onClearChatLocalData(ids)
                                    selectedChats = emptySet()
                                    scope.launch {
                                        try {
                                            val freed = wqClearChatMediaCache(context, ids)
                                            refreshTick++
                                            toast.show(
                                                if (freed > 0) {
                                                    "已清理 ${ids.size} 个会话的聊天记录与 ${wqFormatBytes(freed)} 媒体缓存"
                                                } else {
                                                    "已清理 ${ids.size} 个会话的聊天记录与媒体缓存"
                                                },
                                            )
                                        } finally {
                                            cleaning = false
                                        }
                                    }
                                }
                            },
                        )
                    } else {
                        val types = selectedTypes
                        overlay.showConfirm(
                            title = wqStorageConfirmTitle(false),
                            text = wqStorageConfirmText(false, 0),
                            onConfirm = {
                                if (!cleaning) {
                                    cleaning = true
                                    scope.launch {
                                        try {
                                            val freed = wqClearCache(context, types)
                                            refreshTick++
                                            toast.show(
                                                if (freed > 0) "已清理 ${wqFormatBytes(freed)} 缓存" else "没有可清理的缓存"
                                            )
                                        } finally {
                                            cleaning = false
                                        }
                                    }
                                }
                            },
                        )
                    }
                },
                enabled = cleanEnabled,
            )
        }
        item(key = "select_all") {
            WqOptionRow(
                title = wqStorageSelectAllTitle(allChatsSelected),
                subtitle = wqStorageSelectAllSubtitle(allTypes, selectedIds.size, chats.size),
                icon = WqIcons.SelectAll,
                iconTint = cs.primary,
                modifier = Modifier.clickable(enabled = selectAllEnabled) {
                    selectedChats = if (allChatsSelected) emptySet() else chatIds
                },
                enabled = selectAllEnabled,
            )
        }
        chats.forEach { chat ->
            item(key = "storage_chat_${chat.id}") {
                val checked = chat.id in selectedIds
                val chatBytes = wqChatLocalBytes(messages[chat.id].orEmpty())
                WqOptionRow(
                    title = chat.title,
                    subtitle = wqFormatBytes(chatBytes),
                    modifier = Modifier.toggleable(
                        value = checked,
                        enabled = chatsSelectable,
                        role = Role.Checkbox,
                    ) { on ->
                        selectedChats = if (on) selectedChats + chat.id else selectedChats - chat.id
                    },
                    trailing = { StorageSystemCheckbox(checked) },
                    containerColor = if (checked) cs.primaryContainer else cs.surfaceContainer,
                    contentColor = if (checked) cs.onPrimaryContainer else cs.onSurface,
                    enabled = chatsSelectable,
                )
            }
        }
    }
}

/** 存储页系统样式勾选框：标准 Material 3 Checkbox（18dp，行尾 24dp 槽居中；整行 toggleable 负责交互）。 */
@Composable
private fun StorageSystemCheckbox(checked: Boolean) {
    val cs = MaterialTheme.colorScheme
    Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            modifier = Modifier.size(18.dp),
            colors = CheckboxDefaults.colors(
                checkedColor = cs.primary,
                uncheckedColor = cs.outline,
                checkmarkColor = cs.onPrimary,
            ),
        )
    }
}
