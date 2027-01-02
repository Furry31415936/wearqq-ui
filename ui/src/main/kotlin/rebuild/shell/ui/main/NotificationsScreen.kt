package rebuild.shell.ui.main

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqAvatar
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.components.WqEmptyState
import rebuild.shell.ui.main.components.WqMiniButton
import rebuild.shell.ui.main.model.WqNotice
import rebuild.shell.ui.main.components.WqListScaffold
import rebuild.shell.ui.main.components.wqScreenHorizontalPadding

/**
 * 通知中心（M2-4，仿原版 notificationMenu）：好友通知 / 群通知 列表。
 * - 点一条 → 标已读；「全部已读」→ 全部标已读；
 * - 待处理的好友/群通知可「同意」「拒绝」→ 显示「已同意」/「已拒绝」（Demo 本地状态）。
 */
@Composable
fun NotificationsScreen(
    notices: List<WqNotice>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onHandle: (String, Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    val hasUnread = notices.any { it.unread }
    WqListScaffold(listState) { _ ->
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = wqScreenHorizontalPadding(),
                end = wqScreenHorizontalPadding(),
                top = 30.dp,
                bottom = 22.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            autoCentering = null,
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WqBackEscapeChip(onBack)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "通知",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    if (hasUnread) WqMiniButton("全部已读") { onMarkAllRead() }
                }
            }
            if (notices.isEmpty()) {
                item { WqEmptyState("暂无通知", WqIcons.Notifications) }
            }
            items(notices, key = { it.id }) { n ->
                NoticeRow(n, onMarkRead = onMarkRead, onHandle = onHandle)
            }
        }
    }
}

@Composable
private fun NoticeRow(
    n: WqNotice,
    onMarkRead: (String) -> Unit,
    onHandle: (String, Boolean) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
            .background(cs.surfaceContainerLow)
            .clickable { onMarkRead(n.id) }
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (n.avatar != null) {
                WqAvatar(n.avatar, 30.dp)
                Spacer(Modifier.width(8.dp))
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        n.sender,
                        color = cs.onSurface,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (n.unread) {
                        Spacer(Modifier.width(4.dp))
                        Box(Modifier.size(6.dp).clip(CircleShape).background(cs.primary))
                    }
                }
                Text(
                    n.text,
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${n.title} · ${n.timeLabel}",
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyExtraSmall,
                    maxLines = 1,
                )
            }
        }
        if (n.handled) {
            Text(
                if (n.accepted == true) "已同意" else "已拒绝",
                color = cs.onSurfaceVariant,
                style = MaterialTheme.typography.bodyExtraSmall,
                modifier = Modifier.padding(top = 4.dp, start = 2.dp),
            )
        } else {
            Spacer(Modifier.padding(top = 4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                WqMiniButton("同意") { onHandle(n.id, true) }
                WqMiniButton("拒绝") { onHandle(n.id, false) }
            }
        }
    }
}
