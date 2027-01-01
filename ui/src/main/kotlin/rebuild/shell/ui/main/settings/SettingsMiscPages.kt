package rebuild.shell.ui.main.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import kotlinx.coroutines.launch
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.LocalWqToast
import rebuild.shell.ui.main.components.WqMiniButton
import rebuild.shell.ui.main.components.WqOptionRow
import rebuild.shell.ui.main.components.WqPillButton
import rebuild.shell.ui.main.model.WqChatMessage
import rebuild.shell.ui.main.model.WqChatSummary
import rebuild.shell.ui.main.storage.WqStorageCategory
import rebuild.shell.ui.main.storage.WqStorageUsage
import rebuild.shell.ui.main.storage.wqChatLocalBytes
import rebuild.shell.ui.main.storage.wqClearChatMediaCache
import rebuild.shell.ui.main.storage.wqClearCache
import rebuild.shell.ui.main.storage.wqFormatBytes
import rebuild.shell.ui.main.storage.wqScanStorage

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
 * 存储空间（原版 enb.c）：真实统计应用 cacheDir / filesDir 的占用；
 * 分类行可多选，「清理所选内容」清理缓存目录中对应类型的文件（保留聊天文字）；
 * 会话行可多选，「全部清除，包含聊天文字」经 WqBackend.clearChatLocalData 清聊天记录，
 * 并删除每个会话独立的 chat_media 媒体缓存；共享缓存仍由上方按类型清理。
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
    var selected by remember { mutableStateOf(setOf<String>()) }
    var selectedTypes by remember { mutableStateOf(setOf<WqStorageCategory>()) }
    var usage by remember { mutableStateOf(WqStorageUsage()) }
    var refreshTick by remember { mutableStateOf(0) }
    // 进入页面 / 清理后重新扫描真实占用（IO 线程，不阻塞 UI）。
    LaunchedEffect(refreshTick) { usage = wqScanStorage(context) }
    SettingsScaffold("存储空间", onBack) {
        item(key = "page_note") {
            SettingPageNote("真实统计应用内部缓存与本地文件；按类型清理真实删除缓存文件，「全部清除」删除所选会话的聊天记录与该会话的媒体缓存")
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
                StorageCategoryRow(
                    icon = when (cat) {
                        WqStorageCategory.Image -> WqIcons.Image
                        WqStorageCategory.Video -> WqIcons.VideoLibrary
                        WqStorageCategory.Voice -> WqIcons.Mic
                        WqStorageCategory.Other -> WqIcons.Folder
                    },
                    category = cat,
                    sizeBytes = usage.cacheByCategory[cat] ?: 0L,
                    checked = cat in selectedTypes,
                    onToggle = {
                        selectedTypes = if (cat in selectedTypes) selectedTypes - cat else selectedTypes + cat
                    },
                )
            }
        }
        item(key = "session_hint") {
            Text(
                "按类型清理时无需选择会话",
                color = cs.onSurfaceVariant,
                style = MaterialTheme.typography.bodyExtraSmall,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            )
        }
        item(key = "session_tools") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                WqMiniButton("选择全部会话") { selected = chats.map { it.id }.toSet() }
                WqMiniButton("取消全选") { selected = emptySet() }
                Spacer(Modifier.weight(1f))
                Text("${selected.size} 个会话", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall)
            }
        }
        chats.forEach { chat ->
            item(key = "storage_chat_${chat.id}") {
                val checked = chat.id in selected
                val chatBytes = wqChatLocalBytes(messages[chat.id].orEmpty())
                WqOptionRow(
                    title = chat.title,
                    modifier = Modifier.clickable {
                        selected = if (checked) selected - chat.id else selected + chat.id
                    },
                    containerColor = if (checked) cs.primaryContainer else cs.surfaceContainer,
                    contentColor = if (checked) cs.onPrimaryContainer else cs.onSurface,
                    leading = {
                        StorageCheckBox(checked, cs)
                    },
                    trailing = {
                        Text(
                            wqFormatBytes(chatBytes),
                            color = cs.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyExtraSmall,
                        )
                    },
                )
            }
        }
        item(key = "clear_selected") {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                WqPillButton(
                    label = "清理所选内容",
                    enabled = selectedTypes.isNotEmpty(),
                    onClick = {
                        overlay.showConfirm(
                            title = "确认清理缓存",
                            text = "将清理全部会话中所选类型的缓存文件，聊天文字会保留。请等待 3 秒后再次确认。\n清理后已下载的图片、视频等媒体缓存可能无法恢复，确定继续吗？",
                            onConfirm = {
                                val types = selectedTypes
                                scope.launch {
                                    val freed = wqClearCache(context, types)
                                    refreshTick++
                                    toast.show(
                                        if (freed > 0) "已清理 ${wqFormatBytes(freed)} 缓存" else "没有可清理的缓存"
                                    )
                                }
                            },
                        )
                    },
                )
                Spacer(Modifier.size(2.dp))
                Text(
                    "仅清理全部会话中所选类型的缓存，保留聊天文字",
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyExtraSmall,
                )
            }
        }
        item(key = "clear_all") {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                WqPillButton(
                    label = "全部清除，包含聊天文字",
                    enabled = selected.isNotEmpty(),
                    onClick = {
                        overlay.showConfirm(
                            title = "确认清理聊天记录",
                            text = "将清理 ${selected.size} 个会话的聊天文字及该会话的本地媒体缓存。请等待 3 秒后再次确认。\n清理后所选会话的本地聊天记录与该会话的媒体缓存无法恢复；其他会话及共享缓存不受影响，确定继续吗？",
                            onConfirm = {
                                val ids = selected
                                onClearChatLocalData(ids)
                                selected = emptySet()
                                scope.launch {
                                    val freed = wqClearChatMediaCache(context, ids)
                                    refreshTick++
                                    toast.show(
                                        if (freed > 0) "已清理 ${ids.size} 个会话的聊天记录与 ${wqFormatBytes(freed)} 媒体缓存"
                                        else "已清理 ${ids.size} 个会话的聊天记录与媒体缓存",
                                    )
                                }
                            },
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun StorageCategoryRow(
    icon: ImageVector,
    category: WqStorageCategory,
    sizeBytes: Long,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    WqOptionRow(
        title = category.label,
        modifier = Modifier.clickable(onClick = onToggle),
        leading = { StorageCheckBox(checked, cs) },
        icon = icon,
        containerColor = if (checked) cs.primaryContainer else cs.surfaceContainer,
        contentColor = if (checked) cs.onPrimaryContainer else cs.onSurface,
        trailing = {
            Text(wqFormatBytes(sizeBytes), color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall)
        },
    )
}

/** 存储页多选勾选框（18dp 圆角方块 + 选中对勾）。 */
@Composable
private fun StorageCheckBox(checked: Boolean, cs: androidx.wear.compose.material3.ColorScheme) {
    Box(
        modifier = Modifier.size(18.dp).clip(RoundedCornerShape(4.dp))
            .then(
                if (checked) Modifier.background(cs.primaryContainer)
                else Modifier.border(2.dp, cs.outline, RoundedCornerShape(4.dp))
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(
                WqIcons.Check,
                contentDescription = "已选择",
                tint = cs.onPrimaryContainer,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}
