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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqMiniButton
import rebuild.shell.ui.main.components.WqPillButton
import rebuild.shell.ui.main.model.WqChatSummary

/** 开发者选项（原版 s5b.i）：显示原始消息体 / Astra 报告缺失工具 / 猫娘助手入口。 */
@Composable
fun DeveloperSettingsPage(
    onBack: () -> Unit,
    onOpenMiao: () -> Unit,
) {
    val state = LocalWqSettings.current
    val s = state.settings
    SettingsScaffold("开发者选项", onBack) {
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

/** 存储空间（原版 enb.c）：只读外壳 —— 占用/分类均为 0 B，按钮保留原版文案并弹确认框，不删除任何数据。 */
@Composable
fun StorageSettingsPage(
    chats: List<WqChatSummary>,
    onBack: () -> Unit,
) {
    val overlay = LocalWqSettingsOverlay.current
    val cs = MaterialTheme.colorScheme
    var selected by remember { mutableStateOf(setOf<String>()) }
    SettingsScaffold("存储空间", onBack) {
        item(key = "usage") {
            Column(
                modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
                    .background(cs.surfaceContainer).padding(horizontal = 10.dp, vertical = 10.dp),
            ) {
                Text("WearQQ 当前占用", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall)
                Spacer(Modifier.size(2.dp))
                Text("0 B", color = cs.onSurface, style = MaterialTheme.typography.titleLarge)
            }
        }
        item(key = "cat_image") { StorageCategoryRow(WqIcons.Image, "图片") }
        item(key = "cat_video") { StorageCategoryRow(WqIcons.VideoLibrary, "视频") }
        item(key = "cat_voice") { StorageCategoryRow(WqIcons.Mic, "语音") }
        item(key = "cat_file") { StorageCategoryRow(WqIcons.Folder, "文件及其他") }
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
                Row(
                    modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
                        .background(if (checked) cs.primaryContainer else cs.surfaceContainer)
                        .clickable {
                            selected = if (checked) selected - chat.id else selected + chat.id
                        }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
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
                    Spacer(Modifier.width(8.dp))
                    Text(
                        chat.title,
                        color = if (checked) cs.onPrimaryContainer else cs.onSurface,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "0 B",
                        color = cs.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyExtraSmall,
                    )
                }
            }
        }
        item(key = "clear_selected") {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                WqPillButton(
                    label = "清理所选内容",
                    enabled = selected.isNotEmpty(),
                    onClick = {
                        overlay.showConfirm(
                            title = "确认清理聊天记录",
                            text = "将清理 ${selected.size} 个会话的全部内容，包含聊天文字。请等待 3 秒后再次确认。\n清理后本地聊天记录与媒体缓存无法恢复，确定继续吗？",
                            onConfirm = {},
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
                    onClick = {
                        overlay.showConfirm(
                            title = "确认清理缓存",
                            text = "将清理全部会话中所选类型的缓存文件，聊天文字会保留。请等待 3 秒后再次确认。\n清理后已下载的图片、视频等媒体缓存可能无法恢复，确定继续吗？",
                            onConfirm = {},
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun StorageCategoryRow(icon: ImageVector, title: String) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
            .background(cs.surfaceContainer).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = cs.onSurface, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(8.dp))
        Text(title, color = cs.onSurface, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        Text("0 B", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall)
    }
}
