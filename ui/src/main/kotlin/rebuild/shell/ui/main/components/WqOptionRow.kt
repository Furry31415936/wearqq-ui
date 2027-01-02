package rebuild.shell.ui.main.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text

/**
 * 通用选项行 —— 对齐原版 WearQQ 1.8.7 的共享行组件 `p11.b`
 * （被设置 `s5b.p`、QQ空间三选项 `zb5.r`、会话长按动作菜单 `jn6.a` 共用）：
 *
 * - 最小高度 52dp：原版对 modifier 追加 `sizeIn(minHeight = 52dp)`
 *   （`w01.f9660d = z34.b = 52.0f`）；
 * - 圆角 26dp：`b7b.f499d = tx9.b(26.0f)`（52dp 行上即全胶囊）；
 * - 内边距：水平 14dp / 垂直 6dp（`w01.f9659a = qc8(14, 6, 14, 6)`）；
 * - 图标 24dp，图标与标题间距 6dp（`w01.e = 6.0f`）；
 * - 标题 16sp/550（原版 `p11.c` 不覆盖 LocalTextStyle，取 Wear M3 默认 16sp；
 *   本主题最接近的粗体 token 为 `titleMedium`）。
 *
 * 调用方通过 [modifier] 传入 `clickable`/`toggleable`，它位于胶囊裁剪之内、
 * `heightIn`/`padding` 之外，因此整行可点且涟漪按胶囊裁剪。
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
    Row(
        modifier = Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.45f)
            .clip(RoundedCornerShape(26.dp))
            .background(containerColor)
            .then(modifier)
            .heightIn(min = 52.dp)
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
                Text(
                    subtitle,
                    color = subtitleColor,
                    style = subtitleStyle,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(6.dp))
            trailing()
        }
    }
}
