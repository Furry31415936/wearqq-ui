package rebuild.shell.ui.main.components

import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.CompactButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TextToggleButton
import androidx.wear.compose.material3.TextToggleButtonDefaults
import coil3.compose.AsyncImage
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.model.WqAvatar
import rebuild.shell.ui.main.settings.LocalWqSettings
import kotlin.math.roundToInt

/**
 * 主界面通用组件：视觉组件均改用 Wear Material 3 / Material 3 官方组件，
 * 仅保留命名薄封装以兼容调用点（参数与既有页面行为不变）。
 */

/** 头像文字回退：与原版 `jp0.a` 一致取前 2 字符，空白时 "Q"。 */
fun wqAvatarLabel(text: String): String = text.take(2).ifEmpty { "Q" }

/**
 * 圆形头像：有 [WqAvatar.image] 时用 Coil 3 从 APK assets 加载；否则回退首字占位。
 * 占位文字始终画在底层，图片缺失/加载失败时自动显示文字（原版开发者头像随 demo 提供）。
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
    Surface(
        modifier = Modifier.size(size),
        shape = CircleShape,
        color = bg,
        contentColor = fg,
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                wqAvatarLabel(avatar.text),
                color = fg,
                style = if (size >= 48.dp) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall,
                maxLines = 1,
            )
            if (avatar.image != null || avatar.uri != null) {
                AsyncImage(
                    model = avatar.image?.let { "file:///android_asset/$it" } ?: avatar.uri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

/** 未读数胶囊（官方 Surface；Wear M3 无官方 Badge）。 */
@Composable
fun WqUnreadBadge(count: Int) {
    if (count <= 0) return
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(50),
        color = cs.primary,
        contentColor = cs.onPrimary,
    ) {
        Box(Modifier.padding(horizontal = 6.dp, vertical = 1.dp), contentAlignment = Alignment.Center) {
            Text(
                if (count > 99) "99+" else count.toString(),
                color = cs.onPrimary,
                style = MaterialTheme.typography.bodyExtraSmall,
            )
        }
    }
}

/** 每页的标题头（左边标题 + 右侧动作）；纯布局，文字用官方 Text。 */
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

/** 胶囊筛选（官方 TextToggleButton 单选组）。 */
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
            TextToggleButton(
                checked = sel,
                onCheckedChange = { onSelect(value) },
                colors = TextToggleButtonDefaults.colors(
                    checkedContainerColor = cs.primaryContainer,
                    checkedContentColor = cs.onPrimaryContainer,
                    uncheckedContainerColor = cs.surfaceContainerLow,
                    uncheckedContentColor = cs.onSurfaceVariant,
                ),
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                )
            }
        }
    }
}

/** 空态：图标 + 文案（列表空 / 未命中时）；纯布局，图标/文字用官方组件。 */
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

/** 原版信息页副标题 marquee 的 spacing：内容宽度 × 0.33333334（原版 `tr0.a(63)` / `zq6`）。 */
private val WqMarqueeSpacing: MarqueeSpacing = object : MarqueeSpacing {
    override fun Density.calculateSpacing(contentWidth: Int, containerWidth: Int): Int =
        (contentWidth * 0.33333334f).roundToInt()
}

/**
 * 我的页 / 列表用的操作行：icon + 标题 + 可选右侧文字 + chevron。
 * 表面用官方可点击 `Card`；图标底用官方 `Surface`（36dp 圆、primaryContainer/onPrimaryContainer，
 * 规格对齐原版共享菜单行组件 yf5.a → 36dp Circle + x12.c/e）。
 */
@Composable
fun WqActionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    trailingText: String? = null,
    subtitle: String? = null,
    /** 原版副标题样式：单行横向滚动（`basicMarquee`，参数对齐原版 `tr0.a(63)`）。 */
    subtitleMarquee: Boolean = false,
    /** 可选换行样式：最多 2 行自动换行 + 省略号；与 [subtitleMarquee] 同时为 true 时以滚动为准。 */
    subtitleWrap: Boolean = false,
    titleStyle: TextStyle = MaterialTheme.typography.titleSmall,
    subtitleStyle: TextStyle = MaterialTheme.typography.bodySmall,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    iconContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    iconContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    val cs = MaterialTheme.colorScheme
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = cs.surfaceContainerLow,
            contentColor = cs.onSurface,
        ),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = CircleShape,
                color = iconContainerColor,
                contentColor = iconContentColor,
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = iconContentColor, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.width(6.dp))
            if (subtitle != null) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        title,
                        color = cs.onSurface,
                        style = titleStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (subtitleMarquee) {
                        Text(
                            subtitle,
                            modifier = Modifier.basicMarquee(
                                iterations = 3,
                                animationMode = MarqueeAnimationMode.Immediately,
                                repeatDelayMillis = 1200,
                                initialDelayMillis = 1200,
                                spacing = WqMarqueeSpacing,
                                velocity = 30.dp,
                            ),
                            color = subtitleColor,
                            style = subtitleStyle,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip,
                        )
                    } else if (subtitleWrap) {
                        Text(
                            subtitle,
                            color = subtitleColor,
                            style = subtitleStyle,
                            maxLines = 2,
                            softWrap = true,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else {
                        Text(
                            subtitle,
                            color = subtitleColor,
                            style = subtitleStyle,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                        )
                    }
                }
            } else {
                Text(
                    title,
                    color = cs.onSurface,
                    style = titleStyle,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                )
            }
            if (trailingText != null) {
                Text(trailingText, color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall)
                Spacer(Modifier.width(2.dp))
            }
            Icon(WqIcons.ChevronRight, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
        }
    }
}

/** 胶囊主按钮（官方 Wear M3 Button；M3 primary/onPrimary token）。 */
@Composable
fun WqPillButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val cs = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = cs.primary,
            contentColor = cs.onPrimary,
            disabledContainerColor = cs.surfaceContainerHigh,
            disabledContentColor = cs.outline,
        ),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
        )
    }
}

/**
 * 「屏蔽返回键」的退出退路：只在「通用设置 → 屏蔽返回键」开启时显示的小胶囊。
 * 系统返回被 App 根部 BackHandler 拦截后，用它逐级返回（设置子页 → 设置首页 → 我的；详情 → 上一级），
 * 保证用户仍能回到设置关闭该开关。未开启时不显示、不占位（手表不需要返回按钮，靠系统返回手势/按键）。
 * 使用官方 `CompactButton`（图标 + 文案）。
 */
@Composable
fun WqBackEscapeChip(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val blocked = LocalWqSettings.current.settings.blockBackButton
    if (!blocked) return
    val cs = MaterialTheme.colorScheme
    CompactButton(
        onClick = onBack,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = cs.surfaceContainerHigh,
            contentColor = cs.onSurface,
        ),
        icon = {
            Icon(
                WqIcons.ArrowBack,
                contentDescription = "返回",
                tint = cs.onSurface,
                modifier = Modifier.size(16.dp),
            )
        },
        label = { Text("返回", color = cs.onSurface, style = MaterialTheme.typography.labelSmall) },
    )
}

/** 页头迷你胶囊按钮（如「全部已读」）；官方 `CompactButton` + primaryContainer 色。 */
@Composable
fun WqMiniButton(text: String, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    CompactButton(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = cs.primaryContainer,
            contentColor = cs.onPrimaryContainer,
        ),
        label = { Text(text, style = MaterialTheme.typography.bodyExtraSmall, maxLines = 1) },
    )
}

/**
 * 顶部小胶囊（仿原版顶部带图标的药丸按钮）：官方 `CompactButton` 图标形态，
 * 未读时右上角用官方 `Surface` 显示 6dp 小点（Wear M3 无 Badge）。
 * 作为页面的列表首项（包裹在居中的 item 里）随列表滚动/缩放。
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
    CompactButton(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = cs.secondaryContainer,
            contentColor = cs.onSecondaryContainer,
        ),
        icon = {
            Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                Icon(
                    icon,
                    contentDescription = contentDescription,
                    tint = cs.onSecondaryContainer,
                    modifier = Modifier.size(20.dp),
                )
                if (unread) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopEnd).size(6.dp),
                        shape = CircleShape,
                        color = cs.primary,
                    ) {}
                }
            }
        },
    )
}

/**
 * 页头小胶囊（带图标 + 文案）：官方 `CompactButton` + secondaryContainer / onSecondaryContainer。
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
    CompactButton(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = cs.secondaryContainer,
            contentColor = cs.onSecondaryContainer,
        ),
        icon = {
            Icon(
                icon,
                contentDescription = null,
                tint = cs.onSecondaryContainer,
                modifier = Modifier.size(16.dp),
            )
        },
        label = {
            Text(
                label,
                color = cs.onSecondaryContainer,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}
