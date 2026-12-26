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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.wear.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import rebuild.shell.ui.main.model.WqMainData
import rebuild.shell.ui.main.model.WqQzonePost

/** ③ QQ空间：动态 feed（点赞本地模拟；点卡片 → 详情）。 */
@Composable
fun QzonePage(
    data: WqMainData,
    onOpenPost: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onRefresh: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    ScalingLazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 58.dp, bottom = 22.dp), // 顶部留出圆屏安全区（同原版顶部内容区）
        verticalArrangement = Arrangement.spacedBy(6.dp),
        autoCentering = null, // 同原版：顶部对齐滚动，不把页头滚到中心
    ) {
        item {
            WqPageHeader("QQ空间") {
                Box(
                    modifier = Modifier.size(30.dp).clip(CircleShape).clickable(onClick = onRefresh),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(WqIcons.Refresh, contentDescription = "刷新", tint = cs.primary, modifier = Modifier.size(18.dp))
                }
            }
        }
        if (data.posts.isEmpty()) {
            item { WqEmptyState("暂无动态", WqIcons.Public) }
        }
        items(data.posts, key = { it.id }) { p ->
            QzonePostCard(
                post = p,
                onClick = { onOpenPost(p.id) },
                onToggleLike = { onToggleLike(p.id) },
            )
        }
    }
}

/** 动态卡片（feed 与详情共用；expanded=true 时正文不截断）。 */
@Composable
fun QzonePostCard(
    post: WqQzonePost,
    onToggleLike: () -> Unit,
    onClick: (() -> Unit)? = null,
    expanded: Boolean = false,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
            .background(cs.surfaceContainerLow)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(11.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            WqAvatar(post.avatar, 28.dp)
            Spacer(Modifier.width(7.dp))
            Column(Modifier.weight(1f)) {
                Text(post.author, color = cs.onSurface, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                Text("${post.timeLabel} · QQ ${post.authorUin}", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall, maxLines = 1)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            post.content,
            color = cs.onSurface,
            style = MaterialTheme.typography.bodySmall,
            maxLines = if (expanded) Int.MAX_VALUE else 4,
            overflow = if (expanded) TextOverflow.Clip else TextOverflow.Ellipsis,
        )
        if (post.imageCount > 0) {
            Spacer(Modifier.height(6.dp))
            val tones = listOf(cs.secondaryContainer, cs.tertiaryContainer, cs.surfaceContainerHigh)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(minOf(post.imageCount, 4)) { i ->
                    Box(
                        Modifier.size(38.dp).clip(MaterialTheme.shapes.small).background(tones[i % tones.size]),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(WqIcons.Public, contentDescription = null, tint = cs.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
                    }
                }
                if (post.imageCount > 4) {
                    Box(Modifier.size(38.dp).clip(MaterialTheme.shapes.small).background(cs.surfaceContainerHigh), contentAlignment = Alignment.Center) {
                        Text("+${post.imageCount - 4}", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall)
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onToggleLike).padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    WqIcons.Favorite,
                    contentDescription = if (post.likedByMe) "取消点赞" else "点赞",
                    tint = if (post.likedByMe) cs.primary else cs.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    post.likes.toString(),
                    color = if (post.likedByMe) cs.primary else cs.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyExtraSmall,
                )
            }
            Spacer(Modifier.width(10.dp))
            Icon(WqIcons.Comment, contentDescription = "评论", tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(2.dp))
            Text(post.comments.toString(), color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall)
        }
    }
}
