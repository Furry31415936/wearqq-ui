package rebuild.shell.ui.main.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text

/**
 * 通用选项行 —— 对齐原版 WearQQ 1.8.7 的共享行组件 `p11.b`
 * （被设置 `s5b.p`、QQ空间三选项 `zb5.r`、会话长按动作菜单 `jn6.a` 共用）：
 *
 * - 表面改用官方 Wear M3 非点击 `Card`（圆角/默认形状与颜色由官方组件绘制）；
 * - 最小高 52dp 必须同时放在两处：外层 Card 上（先于官方 `CardDefaults.height` 的
 *   64dp defaultMinSize，使卡片按 52dp 起算）和行内容 Row 上（让 Row 撑满卡片高度，
 *   再由 `CenterVertically` 把图标与文字整体居中）。原版 `p11.b` 的 52dp 是行最小高；
 *   只给外层 Card 时 Row 保持自然高被默认的顶部排列顶在上半部；只给 Row 时 Card 的
 *   64dp defaultMinSize 生效，Row 52dp 仍贴在 64dp 卡片顶部，整组偏上 6dp；
 * - 水平 14dp / 垂直 6dp 内边距（原版 `w01`/`z34.b` 度量）；
 * - 图标 24dp，图标与标题间距 6dp（原版 `w01.e`）；
 * - 标题 16sp/550（原版 `p11.c` 不覆盖 LocalTextStyle，取 Wear M3 默认 16sp；
 *   本主题最接近的粗体 token 为 `titleMedium`）。
 *
 * 调用方通过 [modifier] 传入 `clickable`/`toggleable`，保持调用点的存在性/开关语义不变：
 * 它作用在官方 Card 上，位于内部 Row 的 `heightIn`/`padding` 之外，因此整行可点。
 */
@Composable
fun WqOptionRow(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    iconTint: Color = contentColor,
    subtitleColor: Color = contentColor.copy(alpha = 0.8f),
    titleStyle: TextStyle = MaterialTheme.typography.titleMedium,
    subtitleStyle: TextStyle = MaterialTheme.typography.bodyExtraSmall,
    verticalPadding: Dp = 6.dp,
    enabled: Boolean = true,
) {
    Card(
        modifier = modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.45f).heightIn(min = 52.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                .padding(horizontal = 14.dp, vertical = verticalPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(6.dp))
            }
            if (icon != null) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(6.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    color = contentColor,
                    style = titleStyle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrEmpty()) {
                    WqSubtitleText(
                        subtitle,
                        color = subtitleColor,
                        style = subtitleStyle,
                        wrapMaxLines = 3,
                    )
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(6.dp))
                trailing()
            }
        }
    }
}
