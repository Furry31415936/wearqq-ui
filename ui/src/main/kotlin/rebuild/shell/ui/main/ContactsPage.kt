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
import androidx.wear.compose.material3.Icon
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
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqAvatar
import rebuild.shell.ui.main.components.WqEmptyState
import rebuild.shell.ui.main.components.WqPageHeader
import rebuild.shell.ui.main.components.WqPillTabs
import rebuild.shell.ui.main.components.WqTopCapsule
import rebuild.shell.ui.main.model.ContactKind
import rebuild.shell.ui.main.model.WqContact
import rebuild.shell.ui.main.model.WqMainData
import rebuild.shell.ui.main.components.WqListScaffold

enum class ContactFilter(val label: String) { All("全部"), Friends("好友"), Groups("群聊") }

/** ② 好友群聊：好友 + 群聊 的合并列表（全部 / 好友 / 群聊 筛选）。 */
@Composable
fun ContactsPage(
    data: WqMainData,
    filter: ContactFilter = ContactFilter.All,
    onFilterChange: (ContactFilter) -> Unit = {},
    onOpenContact: (String) -> Unit,
    onOpenAddFriend: () -> Unit = {},
) {
    val all = data.contacts
    val visible = all.filter {
        when (filter) {
            ContactFilter.All -> true
            ContactFilter.Friends -> it.kind == ContactKind.Friend
            ContactFilter.Groups -> it.kind == ContactKind.Group
        }
    }
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    WqListScaffold(listState) { _ ->
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 30.dp, bottom = 22.dp), // 顶部留圆屏安全区（胶囊是列表首项，随列表滚动）
            verticalArrangement = Arrangement.spacedBy(4.dp),
            autoCentering = null, // 同原版：顶部对齐滚动，不把页头滚到中心
        ) {
            // 顶部小胶囊（M2-4，仿原版）：添加好友（人像+号）；作为列表首项，随列表滚动/缩放。
            item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    WqTopCapsule(
                        icon = WqIcons.PersonAdd,
                        contentDescription = "添加好友",
                        onClick = onOpenAddFriend,
                    )
                }
            }
            item { WqPageHeader("好友群聊") }
            item {
                WqPillTabs(
                    options = ContactFilter.entries.map { it to it.label },
                    selected = filter,
                    onSelect = onFilterChange,
                )
            }
            if (visible.isEmpty()) {
                item { WqEmptyState("这里还没有人", WqIcons.Group) }
            }
            items(visible, key = { it.id }) { c ->
                ContactRow(c, onClick = { onOpenContact(c.id) })
            }
        }

    }
}

@Composable
private fun ContactRow(c: WqContact, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
            .background(cs.surfaceContainerLow).clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WqAvatar(c.avatar, 36.dp)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    c.name,
                    color = cs.onSurface,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (c.kind == ContactKind.Friend && c.online) {
                    Spacer(Modifier.width(4.dp))
                    androidx.compose.foundation.layout.Box(
                        Modifier.size(6.dp).clip(CircleShape).background(cs.primary),
                    )
                }
            }
            Text(
                c.subtitle,
                color = cs.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        when (c.kind) {
            ContactKind.Group -> Icon(WqIcons.Group, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
            ContactKind.Friend -> Icon(WqIcons.Person, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
        }
    }
}
