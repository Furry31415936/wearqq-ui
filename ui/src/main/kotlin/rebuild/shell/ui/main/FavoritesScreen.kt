package rebuild.shell.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.components.WqEdgeScaffold
import rebuild.shell.ui.main.components.WqEmptyState
import rebuild.shell.ui.main.model.WqFavorite
import rebuild.shell.ui.main.settings.LocalWqSettings

/**
 * 我的收藏（原版 `myFavorites` → `fm7`）：
 * 列表（标题 我的收藏 + 共 N 条 / 当前账号；卡片 = 类型/时间 + 标题 + 摘要 + 16:9 首图(+N) + 来自）
 * → 详情（类型标题 + 卡片：标题/摘要/元信息/1:1 图片 + 原始链接卡）→ 图片查看（全屏 Fit）。
 * 数据仅本地示例（WqMainData.favorites），无网络加载 / 分页 / 失败重试。
 */
@Composable
fun MyFavoritesScreen(
    favorites: List<WqFavorite>,
    onBack: () -> Unit,
) {
    val blockBack = LocalWqSettings.current.settings.blockBackButton
    var selectedId by rememberSaveable { mutableStateOf("") }
    var viewerItemId by rememberSaveable { mutableStateOf("") }
    var viewerIndex by rememberSaveable { mutableStateOf(0) }

    val selected = favorites.firstOrNull { it.id == selectedId }
    val viewerItem = favorites.firstOrNull { it.id == viewerItemId }?.takeIf { it.images.isNotEmpty() }
    val viewing = viewerItem != null

    fun closeViewer() {
        viewerItemId = ""
        viewerIndex = 0
    }

    BackHandler(enabled = !blockBack && (viewing || selected != null)) {
        when {
            viewing -> closeViewer()
            else -> selectedId = ""
        }
    }

    val chipBack: () -> Unit = {
        when {
            viewing -> closeViewer()
            selected != null -> selectedId = ""
            else -> onBack()
        }
    }

    Box(Modifier.fillMaxSize()) {
        when {
            viewerItem != null -> FavoriteImageViewer(
                favorite = viewerItem,
                index = viewerIndex.coerceIn(0, viewerItem.images.lastIndex),
            )
            selected != null -> FavoriteDetail(
                favorite = selected,
                onOpenImage = { idx ->
                    viewerItemId = selected.id
                    viewerIndex = idx
                },
            )
            else -> FavoriteList(
                favorites = favorites,
                onOpenItem = { selectedId = it.id },
                onOpenImage = { fav, idx ->
                    selectedId = fav.id
                    viewerItemId = fav.id
                    viewerIndex = idx
                },
            )
        }
        Box(Modifier.align(Alignment.TopStart).padding(start = 8.dp, top = 8.dp)) {
            WqBackEscapeChip(chipBack)
        }
    }
}

@Composable
private fun FavoriteList(
    favorites: List<WqFavorite>,
    onOpenItem: (WqFavorite) -> Unit,
    onOpenImage: (WqFavorite, Int) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    WqEdgeScaffold(listState = listState, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        item(key = "favorites_header") {
            Column(Modifier.fillMaxWidth()) {
                Text(
                    "我的收藏",
                    color = cs.onSurface,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    if (favorites.isNotEmpty()) "共 ${favorites.size} 条" else "当前账号",
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        if (favorites.isEmpty()) {
            item(key = "favorites_empty") {
                WqEmptyState("暂无收藏", WqIcons.Bookmarks)
            }
        }
        items(favorites, key = { it.id }) { fav ->
            FavoriteCard(
                favorite = fav,
                onClick = { onOpenItem(fav) },
                onImageClick = { onOpenImage(fav, 0) },
            )
        }
    }
}

@Composable
private fun FavoriteCard(
    favorite: WqFavorite,
    onClick: () -> Unit,
    onImageClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
            .background(cs.surfaceContainerLow).clickable(onClick = onClick).padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                favoriteCardTitleLine(favorite),
                color = cs.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                formatFavoriteTime(favorite.collectedAtMillis),
                color = cs.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            favorite.title,
            color = cs.onSurface,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        if (favorite.summary.isNotBlank() && favorite.summary != favorite.title) {
            Spacer(Modifier.height(2.dp))
            Text(
                favorite.summary,
                color = cs.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val first = favorite.images.firstOrNull()
        if (first != null) {
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(onClick = onImageClick),
            ) {
                AsyncImage(
                    model = "file:///android_asset/$first",
                    contentDescription = "收藏图片",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                if (favorite.images.size > 1) {
                    Box(
                        modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp)
                            .clip(RoundedCornerShape(8.dp)).background(cs.surfaceContainerHigh)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            "+${favorite.images.size - 1}",
                            color = cs.onSurface,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }
        if (favorite.source.isNotBlank()) {
            Text(
                "来自 ${favorite.source}",
                color = cs.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

@Composable
private fun FavoriteDetail(
    favorite: WqFavorite,
    onOpenImage: (Int) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    WqEdgeScaffold(listState = listState, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        item(key = "favorite_detail_header") {
            Text(
                favoriteTypeLabel(favorite),
                color = cs.primary,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item(key = "favorite_detail_content") {
            Column(
                modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
                    .background(cs.surfaceContainerLow).padding(12.dp),
            ) {
                Text(
                    favorite.title,
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.titleMedium,
                )
                if (favorite.summary.isNotBlank() && favorite.summary != favorite.title) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        favorite.summary,
                        color = cs.onSurface,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                val meta = favoriteMetaLine(favorite)
                if (meta.isNotBlank()) {
                    Text(
                        meta,
                        color = cs.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                favorite.images.forEachIndexed { idx, asset ->
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                            .clip(MaterialTheme.shapes.large)
                            .clickable { onOpenImage(idx) },
                    ) {
                        AsyncImage(
                            model = "file:///android_asset/$asset",
                            contentDescription = "收藏图片 ${idx + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
        val link = favorite.linkUrl
        if (!link.isNullOrBlank()) {
            item(key = "favorite_link") {
                Column(
                    modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
                        .background(cs.surfaceContainerLow).padding(12.dp),
                ) {
                    Text("原始链接", color = cs.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(link, color = cs.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        item(key = "favorite_detail_tail") { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun FavoriteImageViewer(
    favorite: WqFavorite,
    index: Int,
) {
    val cs = MaterialTheme.colorScheme
    val asset = favorite.images.getOrNull(index) ?: return
    var failed by remember(asset) { mutableStateOf(false) }
    Box(
        modifier = Modifier.fillMaxSize().background(cs.background),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = "file:///android_asset/$asset",
            contentDescription = "收藏图片大图",
            contentScale = ContentScale.Fit,
            onState = { state -> if (state is AsyncImagePainter.State.Error) failed = true },
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 52.dp),
        )
        if (failed) {
            Text(
                "收藏图片加载失败",
                color = cs.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Column(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                favorite.title,
                color = cs.primary,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${index + 1}/${favorite.images.size}",
                color = cs.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}
