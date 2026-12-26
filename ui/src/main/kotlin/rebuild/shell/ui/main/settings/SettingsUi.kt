package rebuild.shell.ui.main.settings

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.ScalingLazyListScope
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Slider
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqBackButton

/** 选项选择请求（tpa.a 的等价物：标题 + 选项 + 当前选中）。 */
data class WqChoiceRequest(
    val title: String,
    val options: List<String>,
    val selectedIndex: Int,
    val onSelect: (Int) -> Unit,
)

/** 确认对话框请求（rkd.a 的等价物：标题 + 可选正文 + 确认/取消）。 */
data class WqConfirmRequest(
    val title: String,
    val text: String? = null,
    val onConfirm: () -> Unit,
    val onDismiss: () -> Unit = {},
)

@Stable
class WqSettingsOverlayController {
    var choice by mutableStateOf<WqChoiceRequest?>(null)
    var confirm by mutableStateOf<WqConfirmRequest?>(null)

    fun showChoice(title: String, options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
        choice = WqChoiceRequest(title, options, selectedIndex.coerceIn(0, (options.size - 1).coerceAtLeast(0)), onSelect)
    }

    fun showConfirm(title: String, text: String? = null, onDismiss: () -> Unit = {}, onConfirm: () -> Unit) {
        confirm = WqConfirmRequest(title, text, onConfirm, onDismiss)
    }
}

val LocalWqSettingsOverlay = staticCompositionLocalOf { WqSettingsOverlayController() }

/** 设置页骨架：ScalingLazyColumn（顶部对齐）+ 返回按钮 + 页面标题（原版 s5b.s/t 的列表头）。 */
@Composable
fun SettingsScaffold(
    title: String,
    onBack: () -> Unit,
    content: ScalingLazyListScope.() -> Unit,
) {
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    ScalingLazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 30.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        autoCentering = null,
    ) {
        item(key = "settings_header") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                WqBackButton(onBack)
                Spacer(Modifier.width(8.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        content()
    }
}

/** 分组标题（原版 s5b.s：primary 色 titleSmall）。 */
@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        title,
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 1.dp),
    )
}

/**
 * 设置行卡片底：与 s5b.p 一致 —— 圆角卡片、24dp 图标、标题 + 可选副标题，无 chevron。
 * selected=true 时用 primaryContainer / onPrimaryContainer（原版 z2 高亮态）。
 */
@Composable
private fun SettingRowBase(
    icon: ImageVector?,
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    trailing: @Composable (() -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    val container = if (selected) cs.primaryContainer else cs.surfaceContainer
    val content = if (selected) cs.onPrimaryContainer else cs.onSurface
    val subColor = if (selected) cs.onPrimaryContainer.copy(alpha = 0.8f) else cs.onSurfaceVariant
    Row(
        modifier = modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.45f)
            .clip(MaterialTheme.shapes.large)
            .background(container)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(8.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = content,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrEmpty()) {
                Text(
                    subtitle,
                    color = subColor,
                    style = MaterialTheme.typography.bodyExtraSmall,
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

/** 动作/入口行（原版 s5b.p）：整行可点。 */
@Composable
fun SettingActionRow(
    icon: ImageVector?,
    title: String,
    subtitle: String? = null,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    SettingRowBase(
        icon = icon,
        title = title,
        subtitle = subtitle,
        selected = selected,
        enabled = enabled,
        modifier = Modifier.clickable(enabled = enabled, onClick = onClick),
    )
}

/** 开关行（原版 s5b.r / ywb.b）：整行 toggleable + 尾部紧凑 M3 开关。 */
@Composable
fun SettingSwitchRow(
    icon: ImageVector?,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    SettingRowBase(
        icon = icon,
        title = title,
        subtitle = subtitle,
        enabled = enabled,
        modifier = Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Switch,
            onValueChange = onCheckedChange,
        ),
        trailing = { WqSwitchVisual(checked = checked, enabled = enabled) },
    )
}

/** 紧凑 M3 开关（36×20dp 轨道 + 14dp 拇指），适配圆屏设置行高。 */
@Composable
private fun WqSwitchVisual(checked: Boolean, enabled: Boolean) {
    val cs = MaterialTheme.colorScheme
    val thumbOffset by animateDpAsState(if (checked) 20.dp else 2.dp, label = "wq_switch_thumb")
    val trackColor = if (checked) cs.primary else Color.Transparent
    val thumbColor = if (checked) cs.onPrimary else cs.outline
    Box(
        modifier = Modifier.size(width = 36.dp, height = 20.dp)
            .clip(RoundedCornerShape(50))
            .then(
                if (checked) Modifier.background(trackColor)
                else Modifier.border(2.dp, cs.outline, RoundedCornerShape(50))
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier.padding(start = thumbOffset)
                .size(14.dp).clip(RoundedCornerShape(50))
                .background(thumbColor),
        )
    }
}

/** 滑块行（原版 s5b.q）：图标 + 标题 + 当前值 + Wear M3 Slider。 */
@Composable
fun SettingSliderRow(
    icon: ImageVector?,
    title: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    enabled: Boolean = true,
    onValueChange: (Float) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.45f)
            .clip(MaterialTheme.shapes.large)
            .background(cs.surfaceContainer)
            .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 2.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = cs.onSurface, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                title,
                color = cs.onSurface,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
            )
            Text(valueLabel, color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall)
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
        )
    }
}

/** 文本输入卡（原版 mo0.a）：标签 + BasicTextField（可单行/多行）。 */
@Composable
fun SettingTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    placeholder: String? = null,
    singleLine: Boolean = false,
    maxLines: Int = 4,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(cs.surfaceContainer)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(label, color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall)
        }
        Spacer(Modifier.height(2.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = singleLine,
            maxLines = if (singleLine) 1 else maxLines,
            textStyle = MaterialTheme.typography.bodySmall.copy(color = cs.onSurface),
            cursorBrush = SolidColor(cs.primary),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty() && placeholder != null) {
                        Text(placeholder, color = cs.outline, style = MaterialTheme.typography.bodySmall)
                    }
                    inner()
                }
            },
        )
    }
}

/** 选项选择（原版 tpa.a）：页内全屏 overlay，点选项即选中并关闭。 */
@Composable
fun SettingChoiceSheet(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    val blockBack = LocalWqSettings.current.settings.blockBackButton
    androidx.activity.compose.BackHandler(enabled = !blockBack) { onDismiss() }
    Box(Modifier.fillMaxSize().background(cs.background)) {
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 30.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            autoCentering = null,
        ) {
            item(key = "choice_header") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WqBackButton(onDismiss)
                    Spacer(Modifier.width(8.dp))
                    Text(title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface, maxLines = 2)
                }
            }
            options.forEachIndexed { index, option ->
                item(key = "choice_$index") {
                    val selected = index == selectedIndex
                    val container = if (selected) cs.primaryContainer else cs.surfaceContainer
                    val content = if (selected) cs.onPrimaryContainer else cs.onSurface
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clip(MaterialTheme.shapes.large)
                            .background(container)
                            .clickable { onSelect(index) }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            option,
                            color = content,
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f),
                        )
                        if (selected) {
                            Icon(WqIcons.Check, contentDescription = "已选择", tint = content, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

/** 确认对话框（原版 rkd.a）：Wear M3 AlertDialog + 默认 Confirm/Dismiss 图标按钮。 */
@Composable
fun SettingConfirmDialog(
    title: String,
    text: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = text?.let { { Text(it) } },
        confirmButton = { AlertDialogDefaults.ConfirmButton(onClick = onConfirm) },
        dismissButton = { AlertDialogDefaults.DismissButton(onClick = onDismiss) },
    )
}
