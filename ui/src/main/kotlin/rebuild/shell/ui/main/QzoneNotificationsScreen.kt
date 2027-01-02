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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import rebuild.shell.ui.main.model.WqQzoneNotice
import rebuild.shell.ui.main.components.WqListScaffold
import rebuild.shell.ui.main.components.wqScreenHorizontalPadding

/**
 * 动态消息（原版 qzoneNotifications / fa9）：
 * 空态「暂无动态消息 / 空间互动会显示在这里」；项点击进入对方空间（原版行为）；
 * 「回复」为外壳 → RoundToast「该消息暂不支持回复」（原版 fa9 文案）。
 */
@Composable
fun QzoneNotificationsScreen(
    notices: List<WqQzoneNotice>,
    onOpenActor: (WqQzoneNotice) -> Unit,
    onReplyUnsupported: () -> Unit,
    onBack: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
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
            verticalArrangement = Arrangement.spacedBy(6.dp),
            autoCentering = null,
        ) {
            item(key = "qzone_notif_header") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WqBackEscapeChip(onBack)
                    Spacer(Modifier.width(8.dp))
                    Text("动态消息", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                }
            }
            if (notices.isEmpty()) {
                item(key = "qzone_notif_empty") {
                    WqEmptyState("暂无动态消息", WqIcons.Notifications, subtitle = "空间互动会显示在这里")
                }
            }
            items(notices, key = { it.id }) { n ->
                QzoneNoticeCard(
                    notice = n,
                    onClick = { onOpenActor(n) },
                    onReply = onReplyUnsupported,
                )
            }
        }
    }
}

@Composable
private fun QzoneNoticeCard(
    notice: WqQzoneNotice,
    onClick: () -> Unit,
    onReply: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
            .background(cs.surfaceContainerLow).clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        WqAvatar(notice.avatar, 28.dp)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (notice.unread) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(cs.primary))
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    "${notice.actorName} ${notice.action}",
                    color = cs.onSurface,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                )
            }
            if (notice.text.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    notice.text,
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 3,
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    notice.timeLabel,
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyExtraSmall,
                    modifier = Modifier.weight(1f),
                )
                WqMiniButton("回复") { onReply() }
            }
        }
    }
}
