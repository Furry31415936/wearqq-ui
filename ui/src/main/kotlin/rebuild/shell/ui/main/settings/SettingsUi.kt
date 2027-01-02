package rebuild.shell.ui.main.settings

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.ScalingLazyListScope
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Slider
import androidx.wear.compose.material3.SwitchButton
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.components.WqControlledTextField
import rebuild.shell.ui.main.components.WqEdgeScaffold
import rebuild.shell.ui.main.components.WqOptionRow
import rebuild.shell.ui.main.components.WqListScaffold
import rebuild.shell.ui.main.components.wqScreenHorizontalPadding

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
    listState: ScalingLazyListState = rememberScalingLazyListState(initialCenterItemIndex = 0),
    edge: (@Composable () -> Unit)? = null,
    content: ScalingLazyListScope.() -> Unit,
) {
    val header: ScalingLazyListScope.() -> Unit = {
        item(key = "settings_header") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                WqBackEscapeChip(onBack)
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
    if (edge != null) {
        WqEdgeScaffold(
            listState = listState,
            edge = edge,
            topPadding = 30.dp,
            bottomPadding = 22.dp,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            edgeButtonSpacing = 8.dp,
            content = header,
        )
    } else {
        val horizontalPadding = wqScreenHorizontalPadding()
        WqListScaffold(listState) { _ ->
            ScalingLazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = horizontalPadding, end = horizontalPadding, top = 30.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                autoCentering = null,
            ) {
                header()
            }
        }
    }
}

/**
 * 分组标题（原版 j66.b）：TitleSmall、OnSurface、最小高 48dp、内边距 14/16/14/8。
 * 用于外观主题「强调色 / 聊天背景」与聊天设置「超级表情」等分组。
 */
@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        title,
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 8.dp),
    )
}

/**
 * 设置页顶部说明：标注该页哪些设置「真实生效」、哪些只是「演示（仅保存设置值）」。
 * 依据：该字段是否在 UI/主题/后端行为中被实际读取（见 REBUILD.md 12.33）。
 */
@Composable
fun SettingPageNote(text: String) {
    Text(
        text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyExtraSmall,
        modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 2.dp),
    )
}

/**
 * 设置行卡片底：与 s5b.p 一致 —— 26dp 全胶囊、最小高 52dp（原版 p11.b 度量，
 * 见 [WqOptionRow]）、24dp 图标 + 6dp 间距、16sp 标题（titleMedium）+ 可选副标题，无 chevron。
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
) {
    val cs = MaterialTheme.colorScheme
    val container = if (selected) cs.primaryContainer else cs.surfaceContainer
    val content = if (selected) cs.onPrimaryContainer else cs.onSurface
    val subColor = if (selected) cs.onPrimaryContainer.copy(alpha = 0.8f) else cs.onSurfaceVariant
    WqOptionRow(
        title = title,
        modifier = modifier,
        icon = icon,
        subtitle = subtitle,
        containerColor = container,
        contentColor = content,
        subtitleColor = subColor,
        enabled = enabled,
    )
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

/**
 * 开关行：使用 Wear M3 官方 [SwitchButton]（M3 Expressive）——整行可切换（Role.Switch），
 * 选中态整行 primaryContainer 高亮，轨道 primary + 拇指内对勾，外观与系统设置开关一致。
 * 有意差异：不再复刻原版 s5b.r / ywb.b 的紧凑自绘开关（36×20dp、无对勾、行底色不变）。
 */
@Composable
fun SettingSwitchRow(
    icon: ImageVector?,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    SwitchButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        icon = if (icon != null) {
            { Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp)) }
        } else {
            null
        },
        secondaryLabel = if (!subtitle.isNullOrEmpty()) {
            { Text(subtitle, maxLines = 3, overflow = TextOverflow.Ellipsis) }
        } else {
            null
        },
        label = { Text(title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
    )
}

/**
 * 滑块行（原版 s5b.q / w71.f）：18dp 圆角卡片、12dp 内边距、10dp 行间距、
 * 22dp 图标、TitleSmall 标题、LabelSmall Primary 数值 + Wear M3 Slider。
 */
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
            .clip(RoundedCornerShape(18.dp))
            .background(cs.surfaceContainer)
            .padding(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(22.dp))
            }
            Text(
                title,
                color = cs.onSurface,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(valueLabel, color = cs.primary, style = MaterialTheme.typography.labelSmall)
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
    maxLength: Int? = null,
    obscure: Boolean = false,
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
        val placeholderContent: (@Composable () -> Unit)? = placeholder?.let { ph ->
            { Text(ph, color = cs.outline, style = MaterialTheme.typography.bodySmall) }
        }
        WqControlledTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = singleLine,
            maxLines = if (singleLine) 1 else maxLines,
            textStyle = MaterialTheme.typography.bodySmall.copy(color = cs.onSurface),
            cursorBrush = SolidColor(cs.primary),
            placeholder = placeholderContent,
            maxLength = maxLength,
            obscure = obscure,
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
    val horizontalPadding = wqScreenHorizontalPadding()
    WqListScaffold(listState, modifier = Modifier.background(cs.background)) { _ ->
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = horizontalPadding, end = horizontalPadding, top = 30.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            autoCentering = null,
        ) {
            item(key = "choice_header") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WqBackEscapeChip(onDismiss)
                    Spacer(Modifier.width(8.dp))
                    Text(title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface, maxLines = 2)
                }
            }
            options.forEachIndexed { index, option ->
                item(key = "choice_$index") {
                    val selected = index == selectedIndex
                    val container = if (selected) cs.primaryContainer else cs.surfaceContainer
                    val content = if (selected) cs.onPrimaryContainer else cs.onSurface
                    WqOptionRow(
                        title = option,
                        modifier = Modifier.clickable { onSelect(index) },
                        containerColor = container,
                        contentColor = content,
                        trailing = if (selected) {
                            {
                            Icon(WqIcons.Check, contentDescription = "已选择", tint = content, modifier = Modifier.size(18.dp))
                            }
                        } else null,
                    )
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
