package rebuild.shell.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.LocalWqToast
import rebuild.shell.ui.main.components.WqAvatar
import rebuild.shell.ui.main.components.WqEdgeButton
import rebuild.shell.ui.main.components.WqEdgeScaffold
import rebuild.shell.ui.main.components.WqEmptyState
import rebuild.shell.ui.main.components.WqLabelCapsule
import rebuild.shell.ui.main.components.WqListScaffold
import rebuild.shell.ui.main.components.WqOptionRow
import rebuild.shell.ui.main.components.WqPageHeader
import rebuild.shell.ui.main.components.WqPillTabs
import rebuild.shell.ui.main.components.WqRoundBottomPadding
import rebuild.shell.ui.main.components.WqRoundTopWithCapsule
import rebuild.shell.ui.main.components.WqTopCapsule
import rebuild.shell.ui.main.components.rememberWqRoundScalingListState
import rebuild.shell.ui.main.components.wqScreenHorizontalPadding
import rebuild.shell.ui.main.model.ContactKind
import rebuild.shell.ui.main.model.WqContact
import rebuild.shell.ui.main.model.WqMainData
import rebuild.shell.ui.main.settings.LocalWqSettings

enum class ContactFilter(val label: String) { All("全部"), Friends("好友"), Groups("群聊") }

/** 批量操作确认框的目标。 */
private enum class BatchConfirm { ExitGroups, DeleteFriends }

private val StringSetSaver = listSaver<Set<String>, String>(
    save = { it.toList() },
    restore = { it.toSet() },
)

/**
 * ② 好友群聊：好友 + 群聊 的合并列表（全部 / 好友 / 群聊 筛选）。
 *
 * 多选（新增，原版联系页无此功能）：页头右侧「多选」进入选择模式；选择模式右侧切换「全选/取消全选」，
 * 并附带 30dp 圆形「退出多选」键（主界面是横向翻页 Pager，左缘返回手势会被翻页消费，必须有显式退出入口）；
 * 行内显示选择圆，底部 EdgeButton「操作」进入全屏动作页：静音 / 取消静音 / 退出群聊 / 删除好友。
 */
@Composable
fun ContactsPage(
    data: WqMainData,
    filter: ContactFilter = ContactFilter.All,
    onFilterChange: (ContactFilter) -> Unit = {},
    onOpenContact: (String) -> Unit,
    onOpenAddFriend: () -> Unit = {},
    onMuteContacts: (Set<String>, Boolean) -> Unit = { _, _ -> },
    onRemoveContacts: (Set<String>) -> Unit = {},
) {
    val all = data.contacts
    val visible = contactsForFilter(all, filter)
    val cs = MaterialTheme.colorScheme
    val toast = LocalWqToast.current
    val blockBack = LocalWqSettings.current.settings.blockBackButton

    var selectionMode by rememberSaveable { mutableStateOf(false) }
    var selectedIds by rememberSaveable(stateSaver = StringSetSaver) { mutableStateOf(emptySet<String>()) }
    var actionMenuOpen by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf<BatchConfirm?>(null) }

    // 数据变化（如批量删除/刷新）后清理已不存在的选中项。
    LaunchedEffect(all) {
        if (selectedIds.any { id -> all.none { it.id == id } }) {
            val alive = all.map { it.id }.toSet()
            selectedIds = selectedIds.filter { it in alive }.toSet()
        }
    }

    fun exitSelection() {
        selectionMode = false
        selectedIds = emptySet()
        actionMenuOpen = false
        confirm = null
    }

    val selectedContacts = all.filter { it.id in selectedIds }
    val selectedGroups = selectedIdsOfKind(all, selectedIds, ContactKind.Group)
    val selectedFriends = selectedIdsOfKind(all, selectedIds, ContactKind.Friend)
    val hasUnmuted = selectedContacts.any { !it.muted }
    val hasMuted = selectedContacts.any { it.muted }
    val allVisibleSelected = allVisibleSelected(visible, selectedIds)

    BackHandler(enabled = !blockBack && (confirm != null || actionMenuOpen || selectionMode)) {
        when {
            confirm != null -> confirm = null
            actionMenuOpen -> actionMenuOpen = false
            else -> exitSelection()
        }
    }

    val listState = rememberWqRoundScalingListState()
    Box(Modifier.fillMaxSize()) {
        WqEdgeScaffold(
            listState = listState,
            topPadding = WqRoundTopWithCapsule,
            bottomPadding = WqRoundBottomPadding,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            edgeButtonSpacing = 8.dp,
            edge = if (selectionMode) {
                {
                    WqEdgeButton(
                        icon = WqIcons.Checklist,
                        contentDescription = "操作",
                        label = if (selectedIds.isEmpty()) "操作" else "操作 (${selectedIds.size})",
                        enabled = selectedIds.isNotEmpty(),
                        onClick = { actionMenuOpen = true },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                null
            },
        ) {
            // 顶部小胶囊（M2-4，仿原版）：添加好友（人像+号）；选择模式下隐藏，避免误触离开。
            if (!selectionMode) {
                item(key = "contacts_add_capsule") {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        WqTopCapsule(
                            icon = WqIcons.PersonAdd,
                            contentDescription = "添加好友",
                            onClick = onOpenAddFriend,
                        )
                    }
                }
            }
            item(key = "contacts_header") {
                WqPageHeader("好友群聊") {
                    if (selectionMode) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            WqLabelCapsule(
                                icon = WqIcons.Checklist,
                                label = if (allVisibleSelected) "取消全选" else "全选",
                                onClick = { selectedIds = toggleAllVisible(visible, selectedIds) },
                            )
                            SelectionExitChip(onClick = { exitSelection() })
                        }
                    } else {
                        WqLabelCapsule(
                            icon = WqIcons.Checklist,
                            label = "多选",
                            onClick = { selectionMode = true },
                        )
                    }
                }
            }
            item(key = "contacts_filter") {
                WqPillTabs(
                    options = ContactFilter.entries.map { it to it.label },
                    selected = filter,
                    onSelect = onFilterChange,
                )
            }
            if (visible.isEmpty()) {
                item(key = "contacts_empty") { WqEmptyState("这里还没有人", WqIcons.Group) }
            }
            items(visible, key = { it.id }) { c ->
                ContactRow(
                    c = c,
                    selectionMode = selectionMode,
                    selected = c.id in selectedIds,
                    onClick = {
                        if (selectionMode) {
                            selectedIds = toggleSelected(selectedIds, c.id)
                        } else {
                            onOpenContact(c.id)
                        }
                    },
                )
            }
        }

        if (actionMenuOpen) {
            SelectionActionMenu(
                selectedCount = selectedIds.size,
                groupCount = selectedGroups.size,
                friendCount = selectedFriends.size,
                hasUnmuted = hasUnmuted,
                hasMuted = hasMuted,
                onMute = { muted ->
                    val ids = selectedIds
                    onMuteContacts(ids, muted)
                    toast.show(if (muted) "已静音 ${ids.size} 项" else "已取消静音 ${ids.size} 项")
                    exitSelection()
                },
                onExitGroups = { confirm = BatchConfirm.ExitGroups },
                onDeleteFriends = { confirm = BatchConfirm.DeleteFriends },
                onDismiss = { actionMenuOpen = false },
            )
        }
    }

    when (confirm) {
        BatchConfirm.ExitGroups -> {
            val n = selectedGroups.size
            AlertDialog(
                visible = true,
                onDismissRequest = { confirm = null },
                title = { Text("退出群聊？") },
                text = { Text("将退出 $n 个群聊，并从会话列表移除，本地聊天记录会一并删除。") },
                confirmButton = {
                    AlertDialogDefaults.ConfirmButton(onClick = {
                        confirm = null
                        onRemoveContacts(selectedGroups)
                        toast.show("已退出 $n 个群聊")
                        exitSelection()
                    })
                },
                dismissButton = { AlertDialogDefaults.DismissButton(onClick = { confirm = null }) },
            )
        }
        BatchConfirm.DeleteFriends -> {
            val n = selectedFriends.size
            AlertDialog(
                visible = true,
                onDismissRequest = { confirm = null },
                title = { Text("删除好友？") },
                text = { Text("将删除 $n 位好友，并从会话列表移除，本地聊天记录会一并删除。") },
                confirmButton = {
                    AlertDialogDefaults.ConfirmButton(onClick = {
                        confirm = null
                        onRemoveContacts(selectedFriends)
                        toast.show("已删除 $n 位好友")
                        exitSelection()
                    })
                },
                dismissButton = { AlertDialogDefaults.DismissButton(onClick = { confirm = null }) },
            )
        }
        null -> Unit
    }
}

/**
 * 多选动作页：全屏列表（同会话长按动作页风格），标题「已选 N 项」。
 * 动作：静音 / 取消静音（按选中项状态出现）、退出群聊 (N)、删除好友 (N)、取消。
 */
@Composable
private fun SelectionActionMenu(
    selectedCount: Int,
    groupCount: Int,
    friendCount: Int,
    hasUnmuted: Boolean,
    hasMuted: Boolean,
    onMute: (Boolean) -> Unit,
    onExitGroups: () -> Unit,
    onDeleteFriends: () -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    WqListScaffold(listState, modifier = Modifier.background(cs.background)) { _ ->
        val horizontalPadding = wqScreenHorizontalPadding()
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = horizontalPadding, end = horizontalPadding, top = 30.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            autoCentering = null,
        ) {
            item(key = "batch_action_header") {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "已选 $selectedCount 项",
                        color = cs.primary,
                        style = MaterialTheme.typography.titleSmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            if (hasUnmuted) {
                item(key = "batch_action_mute") {
                    WqOptionRow(
                        title = "静音",
                        icon = WqIcons.NotificationsOff,
                        modifier = Modifier.clickable { onMute(true) },
                    )
                }
            }
            if (hasMuted) {
                item(key = "batch_action_unmute") {
                    WqOptionRow(
                        title = "取消静音",
                        icon = WqIcons.NotificationsActive,
                        modifier = Modifier.clickable { onMute(false) },
                    )
                }
            }
            if (groupCount > 0) {
                item(key = "batch_action_exit_groups") {
                    WqOptionRow(
                        title = "退出群聊 ($groupCount)",
                        icon = WqIcons.Logout,
                        modifier = Modifier.clickable(onClick = onExitGroups),
                    )
                }
            }
            if (friendCount > 0) {
                item(key = "batch_action_delete_friends") {
                    WqOptionRow(
                        title = "删除好友 ($friendCount)",
                        icon = WqIcons.DeleteFilled,
                        modifier = Modifier.clickable(onClick = onDeleteFriends),
                    )
                }
            }
            item(key = "batch_action_cancel") {
                WqOptionRow(
                    title = "取消",
                    icon = WqIcons.Close,
                    modifier = Modifier.clickable(onClick = onDismiss),
                )
            }
        }
    }
}

@Composable
private fun SelectionExitChip(onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.size(30.dp).clip(CircleShape).background(cs.secondaryContainer)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "退出多选" },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            WqIcons.Close,
            contentDescription = null,
            tint = cs.onSecondaryContainer,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun ContactRow(
    c: WqContact,
    selectionMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val highlight = selectionMode && selected
    val container = if (highlight) cs.primaryContainer else cs.surfaceContainerLow
    val titleColor = if (highlight) cs.onPrimaryContainer else cs.onSurface
    val subColor = if (highlight) cs.onPrimaryContainer.copy(alpha = 0.8f) else cs.onSurfaceVariant
    val iconTint = if (highlight) cs.onPrimaryContainer else cs.onSurfaceVariant
    val rowModifier = if (selectionMode) {
        Modifier.toggleable(value = selected, role = Role.Checkbox) { onClick() }
    } else {
        Modifier.clickable(onClick = onClick)
    }
    Row(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
            .background(container)
            .then(rowModifier)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WqAvatar(c.avatar, 36.dp)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    c.name,
                    color = titleColor,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (c.muted) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        WqIcons.NotificationsOff,
                        contentDescription = "已静音",
                        tint = iconTint,
                        modifier = Modifier.size(12.dp),
                    )
                }
                if (c.kind == ContactKind.Friend && c.online) {
                    Spacer(Modifier.width(4.dp))
                    Box(Modifier.size(6.dp).clip(CircleShape).background(if (highlight) cs.onPrimaryContainer else cs.primary))
                }
            }
            Text(
                c.subtitle,
                color = subColor,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (selectionMode) {
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier.size(22.dp).clip(CircleShape)
                    .background(if (selected) cs.primary else cs.surfaceContainerLow)
                    .then(
                        if (selected) Modifier else Modifier.border(BorderStroke(1.5.dp, cs.outline), CircleShape),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        WqIcons.Check,
                        contentDescription = null,
                        tint = cs.onPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        } else {
            when (c.kind) {
                ContactKind.Group -> Icon(WqIcons.Group, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
                ContactKind.Friend -> Icon(WqIcons.Person, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
            }
        }
    }
}
