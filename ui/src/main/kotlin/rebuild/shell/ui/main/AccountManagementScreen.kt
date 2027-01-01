package rebuild.shell.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.foundation.rememberSwipeToDismissBoxState
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SwipeToDismissBox
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.LocalWqToast
import rebuild.shell.ui.main.components.WqAvatar
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.components.WqEdgeScaffold
import rebuild.shell.ui.main.model.WqAccount
import rebuild.shell.ui.main.settings.LocalWqSettings

/**
 * 账号管理（原版 `accountManagement` → `o6`）：
 * - 顶部「账号管理」标题；账号行 = 头像 32dp + 昵称（labelMedium）+ uin（labelSmall）；
 *   当前账号 primaryContainer / onPrimaryContainer（不可点切换），其他 surfaceContainer / onSurface（点击切换）；
 * - 左滑显示 errorContainer「删除」背景（Delete 图标 desc「删除账号」+「删除」）→ 确认弹窗；
 *   仅剩 1 个账号时禁止滑动删除；
 * - 底部 EdgeButton「添加账号」（PersonAdd 32dp + 文案，primaryContainer / onPrimaryContainer）；
 *   UI 演示不接登录，点击弹 RoundToast。
 */
@Composable
fun AccountManagementScreen(
    accounts: List<WqAccount>,
    currentUin: String,
    onSwitch: (String) -> Unit,
    onDelete: (String) -> Unit,
    onAdd: () -> Unit,
    onBack: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val toast = LocalWqToast.current
    val blockBack = LocalWqSettings.current.settings.blockBackButton
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    var deleteTarget by remember { mutableStateOf<WqAccount?>(null) }
    val canDelete = accounts.size > 1

    Box(Modifier.fillMaxSize()) {
        WqEdgeScaffold(
            listState = listState,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            edgeButtonSpacing = 8.dp,
            edge = {
                EdgeButton(
                    onClick = onAdd,
                    modifier = Modifier.fillMaxWidth(),
                    buttonSize = EdgeButtonSize.Medium,
                    enabled = true,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.primaryContainer,
                        contentColor = cs.onPrimaryContainer,
                    ),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(WqIcons.PersonAdd, contentDescription = null, modifier = Modifier.size(32.dp))
                        Text("添加账号", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            },
        ) {
            item(key = "accounts_title") {
                Text(
                    "账号管理",
                    color = cs.primary,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            items(accounts, key = { it.uin }) { account ->
                val state = rememberSwipeToDismissBoxState()
                SwipeToDismissBox(
                    onDismissed = {
                        if (canDelete) deleteTarget = account
                    },
                    state = state,
                    userSwipeEnabled = canDelete,
                    modifier = Modifier.fillMaxWidth(),
                ) { isBackground ->
                    if (isBackground) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(84.dp)
                                .clip(RoundedCornerShape(26.dp)).background(cs.errorContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    WqIcons.DeleteFilled,
                                    contentDescription = "删除账号",
                                    tint = cs.onErrorContainer,
                                    modifier = Modifier.size(24.dp),
                                )
                                Text("删除", color = cs.onErrorContainer, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    } else {
                        Box(Modifier.fillMaxWidth().height(84.dp), contentAlignment = Alignment.TopStart) {
                            AccountRow(
                                account = account,
                                current = account.uin == currentUin,
                                onClick = { onSwitch(account.uin) },
                            )
                        }
                    }
                }
            }
        }
        Box(Modifier.align(Alignment.TopStart).padding(start = 8.dp, top = 8.dp)) {
            WqBackEscapeChip(onBack)
        }
    }

    deleteTarget?.let { acc ->
        val isCurrent = acc.uin == currentUin
        AlertDialog(
            visible = true,
            onDismissRequest = { deleteTarget = null },
            title = { Text("删除 ${acc.nickname}？") },
            text = {
                Text(
                    if (isCurrent) {
                        "删除当前账号后将自动切换到其他账号，本地消息缓存仍将保留。"
                    } else {
                        "将移除该账号的登录信息，本地消息缓存仍将保留。"
                    },
                )
            },
            confirmButton = {
                AlertDialogDefaults.ConfirmButton(onClick = {
                    val uin = acc.uin
                    deleteTarget = null
                    onDelete(uin)
                    toast.show("已删除账号")
                })
            },
            dismissButton = { AlertDialogDefaults.DismissButton(onClick = { deleteTarget = null }) },
        )
    }
}

@Composable
private fun AccountRow(
    account: WqAccount,
    current: Boolean,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val container = if (current) cs.primaryContainer else cs.surfaceContainer
    val content = if (current) cs.onPrimaryContainer else cs.onSurface
    val uinColor = if (current) cs.onPrimaryContainer else cs.onSurfaceVariant
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
            .background(container)
            .clickable(enabled = !current, role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WqAvatar(account.avatar, 32.dp)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                account.nickname,
                color = content,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                account.uin,
                color = uinColor,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
