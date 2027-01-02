package rebuild.shell.ui.main

import androidx.compose.foundation.background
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
import rebuild.shell.ui.main.model.WqAvatar as WqAvatarModel
import rebuild.shell.ui.main.model.WqQzonePost
import rebuild.shell.ui.main.components.WqListScaffold
import rebuild.shell.ui.main.components.WqRoundBottomPadding
import rebuild.shell.ui.main.components.WqRoundTopHeaderFirst
import rebuild.shell.ui.main.components.rememberWqRoundScalingListState
import rebuild.shell.ui.main.components.wqScreenHorizontalPadding

/**
 * 用户空间（原版 qzoneUserSpace / h49）：标题=昵称（空则「QQ空间」）+ 资料卡 + TA 的动态。
 * 我的动态入口与动态消息点击的对方空间共用此页；资料卡为精简版（无封面/背景图）。
 */
@Composable
fun QzoneUserSpaceScreen(
    uin: String,
    name: String,
    avatar: WqAvatarModel,
    signature: String,
    posts: List<WqQzonePost>,
    onOpenPost: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onBack: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberWqRoundScalingListState()
    val horizontalPadding = wqScreenHorizontalPadding()
    val title = name.ifBlank { "QQ空间" }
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
            verticalArrangement = Arrangement.spacedBy(6.dp),
            autoCentering = null,
        ) {
            item(key = "space_header") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WqBackEscapeChip(onBack)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            item(key = "space_profile") {
                Column(
                    modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
                        .background(cs.surfaceContainerLow).padding(11.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        WqAvatar(avatar, 40.dp)
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                name.ifBlank { "QQ空间" },
                                color = cs.onSurface,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (uin.isNotBlank()) {
                                Text(
                                    "QQ $uin",
                                    color = cs.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyExtraSmall,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    if (signature.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(signature, color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            if (posts.isEmpty()) {
                item(key = "space_empty") { WqEmptyState("该用户还没有发布动态", WqIcons.Public) }
            }
            items(posts, key = { it.id }) { p ->
                QzonePostCard(
                    post = p,
                    onClick = { onOpenPost(p.id) },
                    onToggleLike = { onToggleLike(p.id) },
                )
            }
        }
    }
}
