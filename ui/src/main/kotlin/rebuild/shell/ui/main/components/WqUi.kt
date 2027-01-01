package rebuild.shell.ui.main.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.model.WqAvatar
import rebuild.shell.ui.main.settings.LocalWqSettings

/**
 * 主界面自研组件（原创设计，Material You token；不照搬原版布局/代码）。
 */

/**
 * 圆形头像：有 [WqAvatar.image] 时用 Coil 3 从 APK assets 加载本地原创图片；
 * 没有图片（或模型为 null）时回退自研首字占位（seed 轮换 tonal 容器色）。
 */
@Composable
fun WqAvatar(avatar: WqAvatar, size: Dp = 40.dp) {
    val cs = MaterialTheme.colorScheme
    val pairs = listOf(
        cs.primaryContainer to cs.onPrimaryContainer,
        cs.secondaryContainer to cs.onSecondaryContainer,
        cs.tertiaryContainer to cs.onTertiaryContainer,
        cs.surfaceContainerHigh to cs.onSurfaceVariant,
    )
    val n = pairs.size
    val (bg, fg) = pairs[((avatar.seed % n) + n) % n]
    Box(
        modifier = Modifier.size(size).clip(CircleShape).background(bg),
        contentAlignment = Alignment.Center,
    ) {
        if (avatar.image != null || avatar.uri != null) {
            AsyncImage(
                model = avatar.image?.let { "file:///android_asset/$it" } ?: avatar.uri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                avatar.text.take(1).ifEmpty { "?" },
                color = fg,
                style = if (size >= 48.dp) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall,
            )
        }
    }
}

/** 未读数胶囊（primary 底 / onPrimary 字）。 */
@Composable
fun WqUnreadBadge(count: Int) {
    if (count <= 0) return
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.clip(RoundedCornerShape(50)).background(cs.primary)
            .padding(horizontal = 6.dp, vertical = 1.dp),
    ) {
        Text(
            if (count > 99) "99+" else count.toString(),
            color = cs.onPrimary,
            style = MaterialTheme.typography.bodyExtraSmall,
        )
    }
}

/** 每页的标题头（左边标题 + 右侧动作）。 */
@Composable
fun WqPageHeader(title: String, trailing: @Composable RowScope.() -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
        )
        trailing()
    }
}

/** 自研胶囊筛选（相当于 tab chips；选中 primaryContainer）。 */
@Composable
fun <T> WqPillTabs(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { (value, label) ->
            val sel = value == selected
            Box(
                modifier = Modifier.clip(RoundedCornerShape(50))
                    .background(if (sel) cs.primaryContainer else cs.surfaceContainerLow)
                    // 筛选胶囊的读屏语义：单选按钮 + 选中状态（TalkBack 可播报「已选中」）。
                    .selectable(selected = sel, role = Role.RadioButton) { onSelect(value) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    label,
                    color = if (sel) cs.onPrimaryContainer else cs.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

/** 空态：图标 + 文案（列表空 / 未命中时）。 */
@Composable
fun WqEmptyState(text: String, icon: ImageVector = WqIcons.Info, subtitle: String? = null) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(6.dp))
        Text(text, color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        if (!subtitle.isNullOrEmpty()) {
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall)
        }
    }
}

/**
 * 我的页 / 列表用的操作行：icon + 标题 + 可选右侧文字 + chevron。
 * 图标带 36dp 圆形底（primaryContainer / onPrimaryContainer，图标 24dp）——
 * 规格对齐原版共享菜单行组件（yf5.a → 36dp Circle + x12.c/e = primaryContainer / onPrimaryContainer）。
 */
@Composable
fun WqActionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    trailingText: String? = null,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
            .background(cs.surfaceContainerLow).clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).background(cs.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = cs.onPrimaryContainer, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(6.dp))
        Text(title, color = cs.onSurface, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f), maxLines = 1)
        if (trailingText != null) {
            Text(trailingText, color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall)
            Spacer(Modifier.width(2.dp))
        }
        Icon(WqIcons.ChevronRight, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
    }
}

/** 自研胶囊主按钮（主要操作用；M3 primary/onPrimary token）。 */
@Composable
fun WqPillButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = modifier.clip(RoundedCornerShape(50))
            .background(if (enabled) cs.primary else cs.surfaceContainerHigh)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = if (enabled) cs.onPrimary else cs.outline,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

/**
 * 「屏蔽返回键」的退出退路：只在「通用设置 → 屏蔽返回键」开启时显示的小胶囊。
 * 系统返回被 App 根部 BackHandler 拦截后，用它逐级返回（设置子页 → 设置首页 → 我的；详情 → 上一级），
 * 保证用户仍能回到设置关闭该开关。未开启时不显示、不占位（手表不需要返回按钮，靠系统返回手势/按键）。
 */
@Composable
fun WqBackEscapeChip(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val blocked = LocalWqSettings.current.settings.blockBackButton
    if (!blocked) return
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier.clip(RoundedCornerShape(50)).background(cs.surfaceContainerHigh)
            .clickable(role = Role.Button, onClick = onBack)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            WqIcons.ArrowBack,
            contentDescription = "返回",
            tint = cs.onSurface,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(2.dp))
        Text("返回", color = cs.onSurface, style = MaterialTheme.typography.labelSmall)
    }
}

/** 页头迷你胶囊按钮（如「全部已读」）。 */
@Composable
fun WqMiniButton(text: String, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.clip(RoundedCornerShape(50)).background(cs.primaryContainer)
            .clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(text, color = cs.onPrimaryContainer, style = MaterialTheme.typography.bodyExtraSmall)
    }
}

/**
 * 顶部小胶囊（M2-4，仿原版顶部带图标的药丸按钮）：48×30dp、半圆、secondaryContainer 底。
 * 作为页面的列表首项（包裹在居中的 item 里）随列表滚动/缩放；有未读时右上角显示 6dp 小点。
 */
@Composable
fun WqTopCapsule(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    unread: Boolean = false,
) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = modifier.size(width = 48.dp, height = 30.dp).clip(RoundedCornerShape(50))
            .background(cs.secondaryContainer)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = cs.onSecondaryContainer,
            modifier = Modifier.size(20.dp),
        )
        if (unread) {
            Box(
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 5.dp, end = 7.dp)
                    .size(6.dp).clip(CircleShape).background(cs.primary),
            )
        }
    }
}

/**
 * 页头小胶囊（带图标 + 文案）：高 30dp、全圆、secondaryContainer / onSecondaryContainer。
 * 用于好友群聊页头右侧「多选」以及选择模式下的「全选 / 取消全选」。
 */
@Composable
fun WqLabelCapsule(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier.height(30.dp).clip(RoundedCornerShape(50))
            .background(cs.secondaryContainer)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = cs.onSecondaryContainer, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            label,
            color = cs.onSecondaryContainer,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
        )
    }
}
