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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.wear.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import coil3.compose.AsyncImage
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqAvatar
import rebuild.shell.ui.main.components.WqEmptyState
import rebuild.shell.ui.main.components.WqOptionRow
import rebuild.shell.ui.main.components.WqPageHeader
import rebuild.shell.ui.main.model.WqMainData
import rebuild.shell.ui.main.model.WqQzonePost
import rebuild.shell.ui.main.components.WqListScaffold
import rebuild.shell.ui.main.components.WqRoundBottomPadding
import rebuild.shell.ui.main.components.WqRoundTopHeaderFirst
import rebuild.shell.ui.main.components.rememberWqRoundScalingListState
import rebuild.shell.ui.main.components.wqScreenHorizontalPadding

/**
 * ③ QQ空间：页头「空间动态」+ 三选项（发布动态 / 我的动态 / 动态消息）+ 动态 feed。
 * 对齐原版 WearQQ 1.8.7 `zb5.r`（qzone_header / qzone_publish / qzone_my_posts / qzone_notification）。
 * 有意差异：页头改用与其他主页面一致的左对齐 `WqPageHeader`（titleLarge / onSurface），
 * 不复刻原版的居中主色（titleSmall / primary）；其余三选项与 feed 仍对齐原版。
 */
@Composable
fun QzonePage(
    data: WqMainData,
    onOpen: (MainDetail) -> Unit,
    onToggleLike: (String) -> Unit,
) {
    val listState = rememberWqRoundScalingListState()
    val horizontalPadding = wqScreenHorizontalPadding()
    val qzoneUnread = data.qzoneNotices.count { it.unread }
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
            autoCentering = null, // 同原版：顶部对齐滚动，不把页头滚到中心
        ) {
            item(key = "qzone_header") {
                WqPageHeader("空间动态")
            }
            item(key = "qzone_publish") {
                QzoneOptionRow(WqIcons.Edit, "发布动态", highlighted = true) {
                    onOpen(MainDetail.QzonePublish)
                }
            }
            // 原版仅当前账号资料（zz8）存在时显示「我的动态」。
            if (data.me.uin.isNotBlank()) {
                item(key = "qzone_my_posts") {
                    QzoneOptionRow(WqIcons.Person, "我的动态") {
                        onOpen(
                            MainDetail.QzoneUserSpace(
                                uin = data.me.uin,
                                name = data.me.nickname,
                                avatar = data.me.avatar,
                            )
                        )
                    }
                }
            }
            item(key = "qzone_notification") {
                QzoneOptionRow(WqIcons.Notifications, "动态消息", badgeCount = qzoneUnread) {
                    onOpen(MainDetail.QzoneNotifications)
                }
            }
            if (data.posts.isEmpty()) {
                item { WqEmptyState("暂无动态", WqIcons.Public) }
            }
            items(data.posts, key = { it.id }) { p ->
                QzonePostCard(
                    post = p,
                    onClick = { onOpen(MainDetail.QzonePost(p.id)) },
                    onToggleLike = { onToggleLike(p.id) },
                )
            }
        }
    }
}

/**
 * 空间页顶部选项行（原版 p11.b 在 Qzone 的用法，度量统一走 [WqOptionRow]：
 * 52dp 最小高 / 26dp 全胶囊 / 14-6dp 内边距 / 24dp 图标 + 6dp / titleMedium 16sp）：
 * - 发布动态：container=primary / content=onPrimary（截图里的高亮主色行）；
 * - 我的动态 / 动态消息：container=surfaceContainer / content=onSurface；
 * - 动态消息 unread>0 时尾部 error/onError 胶囊角标（>99 显示 99+，原版 start=24dp/end=2dp）。
 */
@Composable
private fun QzoneOptionRow(
    icon: ImageVector,
    title: String,
    highlighted: Boolean = false,
    badgeCount: Int = 0,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val container = if (highlighted) cs.primary else cs.surfaceContainer
    val content = if (highlighted) cs.onPrimary else cs.onSurface
    WqOptionRow(
        title = title,
        modifier = Modifier.clickable(onClick = onClick),
        icon = icon,
        containerColor = container,
        contentColor = content,
        trailing = if (badgeCount > 0) {
            {
                // WqOptionRow 已在 trailing 前加 6dp；此处 18dp + 6dp = 原版 start=24dp。
                Box(
                    modifier = Modifier.padding(start = 18.dp, end = 2.dp)
                        .clip(RoundedCornerShape(50)).background(cs.error)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (badgeCount > 99) "99+" else badgeCount.toString(),
                        color = cs.onError,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        } else null,
    )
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
        if (post.imageCount > 0 || post.images.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            val count = maxOf(post.imageCount, post.images.size)
            val tones = listOf(cs.secondaryContainer, cs.tertiaryContainer, cs.surfaceContainerHigh)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(minOf(count, 4)) { i ->
                    val img = post.images.getOrNull(i)
                    Box(
                        Modifier.size(38.dp).clip(MaterialTheme.shapes.small).background(tones[i % tones.size]),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (img != null) {
                            AsyncImage(
                                model = "file:///android_asset/$img",
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Icon(WqIcons.Public, contentDescription = null, tint = cs.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
                        }
                    }
                }
                if (count > 4) {
                    Box(Modifier.size(38.dp).clip(MaterialTheme.shapes.small).background(cs.surfaceContainerHigh), contentAlignment = Alignment.Center) {
                        Text("+${count - 4}", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall)
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                // 点赞可点区域 ≥48dp（原 4dp 内边距 ≈ 24dp 高，偏小）。
                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(50)).clickable(onClick = onToggleLike).padding(horizontal = 8.dp, vertical = 6.dp),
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
