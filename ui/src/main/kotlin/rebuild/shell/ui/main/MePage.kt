package rebuild.shell.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqAvatar
import rebuild.shell.ui.main.components.WqOptionRow
import rebuild.shell.ui.main.components.WqPageHeader
import rebuild.shell.ui.main.components.WqRoundBottomPadding
import rebuild.shell.ui.main.components.WqRoundTopHeaderFirst
import rebuild.shell.ui.main.components.rememberWqRoundScalingListState
import rebuild.shell.ui.main.components.wqScreenHorizontalPadding
import rebuild.shell.ui.main.model.ContactKind
import rebuild.shell.ui.main.model.WqMainData
import rebuild.shell.ui.main.model.WqMe
import rebuild.shell.ui.main.components.WqListScaffold

/**
 * ④ 我的：个人资料 + 统计 + 底部动作行（对齐原版 zb5.m 行样式：纯图标胶囊行、无箭头）：
 * 我的收藏 / 账号管理 / 设置 / 关于 / 退出登录（errorContainer 红色提醒）。
 */
@Composable
fun MePage(
    data: WqMainData,
    onOpenFavorites: () -> Unit,
    onOpenAccountManagement: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onLogout: () -> Unit,
) {
    val me = data.me
    val friendCount = data.contacts.count { it.kind == ContactKind.Friend }
    val groupCount = data.contacts.count { it.kind == ContactKind.Group }
    // 「动态」只统计本人的动态（示例数据里只有青柠的 1 条，其余为好友的）。
    val postCount = data.posts.count { it.authorUin == me.uin }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    val listState = rememberWqRoundScalingListState()
    val horizontalPadding = wqScreenHorizontalPadding()
    WqListScaffold(listState) { _ ->
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                end = horizontalPadding,
                top = WqRoundTopHeaderFirst,
                bottom = WqRoundBottomPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            autoCentering = null, // 同原版：顶部对齐滚动，不把页头滚到中心
        ) {
            item { WqPageHeader("我的") }
            item { ProfileCard(me) }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatCell("好友", friendCount, Modifier.weight(1f))
                    StatCell("群聊", groupCount, Modifier.weight(1f))
                    StatCell("动态", postCount, Modifier.weight(1f))
                }
            }
            item { Spacer(Modifier.height(2.dp)) }
            // 原版 zb5.m：icon 24dp + labelMedium 文案；正常 surfaceContainer/onSurface，退出登录 errorContainer。
            item {
                WqOptionRow(
                    title = "我的收藏",
                    icon = WqIcons.Bookmarks,
                    titleStyle = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.clickable(onClick = onOpenFavorites),
                )
            }
            item {
                WqOptionRow(
                    title = "账号管理",
                    icon = WqIcons.PersonAdd,
                    titleStyle = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.clickable(onClick = onOpenAccountManagement),
                )
            }
            item {
                WqOptionRow(
                    title = "设置",
                    icon = WqIcons.Settings,
                    titleStyle = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.clickable(onClick = onOpenSettings),
                )
            }
            item {
                WqOptionRow(
                    title = "关于",
                    icon = WqIcons.Info,
                    titleStyle = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.clickable(onClick = onOpenAbout),
                )
            }
            item {
                WqOptionRow(
                    title = "退出登录",
                    icon = WqIcons.Logout,
                    titleStyle = MaterialTheme.typography.labelMedium,
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.clickable { showLogoutConfirm = true },
                )
            }
        }
    }
    // 退出登录二次确认（防误触；退出后回到登录前引导流程）。
    if (showLogoutConfirm) {
        AlertDialog(
            visible = true,
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("退出登录？") },
            text = { Text("退出后回到登录前引导流程，本地设置与聊天记录会保留。") },
            confirmButton = {
                AlertDialogDefaults.ConfirmButton(onClick = {
                    showLogoutConfirm = false
                    onLogout()
                })
            },
            dismissButton = {
                AlertDialogDefaults.DismissButton(onClick = { showLogoutConfirm = false })
            },
        )
    }
}

@Composable
private fun ProfileCard(me: WqMe) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
            .background(cs.surfaceContainerLow).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WqAvatar(me.avatar, 50.dp)
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(me.nickname, color = cs.onSurface, style = MaterialTheme.typography.titleLarge, maxLines = 1)
            Text("QQ ${me.uin}", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall, maxLines = 1)
            Spacer(Modifier.height(2.dp))
            Text(me.signature, color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun StatCell(label: String, value: Int, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier.clip(MaterialTheme.shapes.large).background(cs.surfaceContainerLow).padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value.toString(), color = cs.primary, style = MaterialTheme.typography.titleMedium)
        Text(label, color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall)
    }
}
