package rebuild.shell.ui.main.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqOptionRow
import kotlin.math.roundToInt

private val MicGainOptions = listOf("关闭", "轻度 ×1.5", "中度 ×2.0", "强力 ×3.0")
internal val AccentPresetColors = listOf(
    "#9ECAFF", "#BBC3FF", "#D0BCFF",
    "#E8B9C8", "#FFB0CE", "#FFB4AB",
    "#FFB77D", "#E9C349", "#C0CC7A",
    "#9CD67D", "#7ED8C6", "#4FD8EB",
)

private fun micGainLabel(level: Int): String = MicGainOptions.getOrElse(level) { MicGainOptions[0] }

/** 深色模式三项（跟随系统开关 / 深色模式 / 浅色模式）的纯状态推导，便于单测。 */
internal data class WqDarkModeUiState(
    val followSystem: Boolean,
    val selectedDark: Boolean,
    val selectedLight: Boolean,
    val canChooseMode: Boolean,
)

internal fun wqDarkModeUiState(override: Boolean?): WqDarkModeUiState = WqDarkModeUiState(
    followSystem = override == null,
    selectedDark = override == true,
    selectedLight = override == false,
    canChooseMode = override != null,
)

/** 关闭「跟随系统」时要写入的显式模式：沿用当前系统深浅，避免界面跳变。 */
internal fun wqDarkModeInitialOverride(systemDark: Boolean): Boolean = systemDark

/** 通用设置（原版 s5b.k）。 */
@Composable
fun GeneralSettingsPage(onBack: () -> Unit) {
    val state = LocalWqSettings.current
    val overlay = LocalWqSettingsOverlay.current
    val s = state.settings
    SettingsScaffold("通用设置", onBack) {
        item(key = "page_note") {
            SettingPageNote("生效：长按触感反馈、保持屏幕常亮、屏蔽返回键、返回时先回消息；演示（仅保存）：麦克风增强、关闭右滑返回")
        }
        item(key = "haptic") {
            SettingSwitchRow(WqIcons.TouchApp, "长按触感反馈", null, s.hapticFeedback) { v ->
                state.update { it.copy(hapticFeedback = v) }
            }
        }
        item(key = "awake") {
            SettingSwitchRow(WqIcons.LightMode, "保持屏幕常亮", null, s.keepScreenAwake) { v ->
                state.update { it.copy(keepScreenAwake = v) }
            }
        }
        item(key = "mic_gain") {
            SettingActionRow(WqIcons.Mic, "麦克风增强", micGainLabel(s.micGainLevel)) {
                overlay.showChoice("麦克风增强", MicGainOptions, s.micGainLevel) { i ->
                    state.update { it.copy(micGainLevel = i) }
                }
            }
        }
        item(key = "block_back") {
            SettingSwitchRow(
                WqIcons.Block,
                "屏蔽返回键",
                "用于会将右滑识别为返回键的手表",
                s.blockBackButton,
            ) { v ->
                if (v) {
                    overlay.showConfirm("屏蔽返回键？") {
                        state.update { it.copy(blockBackButton = true) }
                    }
                } else {
                    state.update { it.copy(blockBackButton = false) }
                }
            }
        }
        item(key = "disable_swipe") {
            SettingSwitchRow(
                WqIcons.Swipe,
                "关闭右滑返回",
                "开启后使用系统返回操作",
                s.disableSwipeToDismiss,
            ) { v ->
                if (v) {
                    overlay.showConfirm("关闭右滑返回？") {
                        state.update { it.copy(disableSwipeToDismiss = true) }
                    }
                } else {
                    state.update { it.copy(disableSwipeToDismiss = false) }
                }
            }
        }
        item(key = "return_chats") {
            SettingSwitchRow(
                WqIcons.ChatBubble,
                "返回时先回消息",
                "在联系人、空间或我的页面使用系统返回时，先回到消息页面",
                s.returnToChatsOnBack,
            ) { v ->
                state.update { it.copy(returnToChatsOnBack = v) }
            }
        }
    }
}

/**
 * 外观主题（原版 o50.a）：强调色分组（跟随系统单选行 + 12 色预设网格 + 自定义颜色输入/应用）
 * + 聊天背景分组（选择/清除背景 + 变暗滑块）。背景选择仍为外壳 no-op。
 */
@Composable
fun AppearanceSettingsPage(onBack: () -> Unit) {
    val state = LocalWqSettings.current
    val s = state.settings
    val cs = MaterialTheme.colorScheme
    val overlay = LocalWqSettingsOverlay.current
    val systemDark = isSystemInDarkTheme()
    val darkUi = wqDarkModeUiState(s.darkModeOverride)
    val isSystemAccent = s.themeColorHex.isNullOrBlank()
    // 原版：输入框状态以当前强调色为 key（选择系统/预设/应用后重置为当前色）；输入本身不实时生效。
    var colorInput by remember(s.themeColorHex) { mutableStateOf(s.themeColorHex ?: "") }
    val normalizedInput = normalizeWqHexColor(colorInput)
    val inputBlank = colorInput.trim().isEmpty()
    val hint = if (inputBlank || normalizedInput != null) "例如 #4FC3F7" else "请输入 6 位十六进制颜色"

    SettingsScaffold("外观主题", onBack) {
        item(key = "page_note") {
            SettingPageNote("生效：深色模式、强调色（预设/自定义）；演示（仅保存）：聊天背景选择与变暗")
        }
        // 新增（原版没有）：深色模式三项——跟随系统用 M3 开关；深色/浅色用与「跟随系统强调色」相同的虚/实小圆圈。
        item(key = "follow_system") {
            SettingSwitchRow(
                icon = WqIcons.Autorenew,
                title = "跟随系统",
                subtitle = "自动跟随系统当前深色/浅色",
                checked = darkUi.followSystem,
            ) { checked ->
                state.update {
                    it.copy(
                        darkModeOverride = if (checked) null else wqDarkModeInitialOverride(systemDark),
                    )
                }
            }
        }
        item(key = "dark_mode") {
            DarkModeOptionRow(
                icon = WqIcons.DarkMode,
                title = "深色模式",
                selected = darkUi.selectedDark,
                enabled = darkUi.canChooseMode,
            ) {
                state.update { it.copy(darkModeOverride = true) }
            }
        }
        item(key = "light_mode") {
            DarkModeOptionRow(
                icon = WqIcons.LightMode,
                title = "浅色模式",
                selected = darkUi.selectedLight,
                enabled = darkUi.canChooseMode,
            ) {
                state.update { it.copy(darkModeOverride = false) }
            }
        }
        item(key = "accent_header") { SettingsSectionHeader("强调色") }
        item(key = "system_accent") {
            val container = if (isSystemAccent) cs.primaryContainer else cs.surfaceContainer
            val content = if (isSystemAccent) cs.onPrimaryContainer else cs.onSurface
            WqOptionRow(
                title = "跟随系统强调色",
                modifier = Modifier.selectable(
                    selected = isSystemAccent,
                    role = Role.RadioButton,
                    onClick = { state.update { it.copy(themeColorHex = null) } },
                ),
                icon = WqIcons.PaletteFilled,
                subtitle = if (isSystemAccent) "当前使用" else "已启用自定义主题色",
                trailing = {
                    Box(
                        modifier = Modifier.size(width = 32.dp, height = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        WqRadioMark(selected = isSystemAccent, color = if (isSystemAccent) content else cs.outline)
                    }
                },
                containerColor = container,
                contentColor = content,
                subtitleColor = content,
                titleStyle = MaterialTheme.typography.labelMedium.copy(lineHeight = 22.sp),
                subtitleStyle = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, lineHeight = 20.sp),
                verticalPadding = 8.dp,
            )
        }
        // 原版 qbc.f8237a：12 个预设强调色，按 3 列分块（每块一个列表项，配合 4dp 项间距）。
        AccentPresetColors.chunked(3).forEachIndexed { rowIndex, rowColors ->
            item(key = "accent_presets_$rowIndex") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    rowColors.forEach { color ->
                        AccentSwatch(
                            color = color,
                            selected = s.themeColorHex?.trim()?.equals(color, ignoreCase = true) == true,
                            modifier = Modifier.weight(1f),
                            onClick = { state.update { it.copy(themeColorHex = color) } },
                        )
                    }
                }
            }
        }
        item(key = "custom_accent_input") {
            SettingTextField(
                label = "输入自定义颜色",
                value = colorInput,
                onValueChange = { colorInput = it },
                singleLine = true,
                maxLength = 7,
            )
        }
        item(key = "apply_custom_accent") {
            SettingActionRow(
                icon = WqIcons.PaletteFilled,
                title = "应用自定义颜色",
                subtitle = hint,
                selected = normalizedInput != null,
            ) {
                normalizedInput?.let { hex -> state.update { it.copy(themeColorHex = hex) } }
            }
        }
        item(key = "background_header") { SettingsSectionHeader("聊天背景") }
        item(key = "pick_chat_background") {
            SettingActionRow(
                icon = WqIcons.ImageFilled,
                title = "选择背景图片",
                subtitle = if (s.chatBackgroundSet) "已设置，重新选择将替换当前图片" else "未设置，使用默认背景",
            ) {
                // 外壳：我方聊天页暂不支持背景图片，不触发系统选图。
            }
        }
        if (s.chatBackgroundSet) {
            item(key = "clear_chat_background") {
                SettingActionRow(
                    icon = WqIcons.DeleteFilled,
                    title = "清除背景图片",
                    subtitle = "恢复默认聊天背景",
                ) {
                    state.update { it.copy(chatBackgroundSet = false) }
                }
            }
        }
        item(key = "chat_background_darken") {
            SettingSliderRow(
                icon = WqIcons.ImageFilled,
                title = "背景变暗程度",
                valueLabel = "${(s.chatBackgroundDarken * 100).roundToInt()}%",
                value = s.chatBackgroundDarken,
                valueRange = 0f..0.9f,
                steps = 8,
            ) { v ->
                state.update { it.copy(chatBackgroundDarken = v) }
            }
        }
        item(key = "bottom_spacing") { Spacer(Modifier.height(20.dp)) }
    }
}

/**
 * 深色/浅色模式选项行：行样式与「跟随系统强调色」一致，尾部是官方 RadioButton 的
 * 空心环（未选）/实心点（已选）。跟随系统开启时整行灰显（enabled=false）且不挂
 * selectable、带 disabled 语义，不可点击且不显示选中。
 */
@Composable
private fun DarkModeOptionRow(
    icon: ImageVector,
    title: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val container = if (selected) cs.primaryContainer else cs.surfaceContainer
    val content = if (selected) cs.onPrimaryContainer else cs.onSurface
    WqOptionRow(
        title = title,
        modifier = if (enabled) {
            Modifier.selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            )
        } else {
            Modifier.semantics { disabled() }
        },
        icon = icon,
        trailing = {
            Box(
                modifier = Modifier.size(width = 32.dp, height = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                WqRadioMark(
                    selected = selected,
                    color = if (selected) content else if (enabled) cs.outline else cs.onSurface.copy(alpha = 0.38f),
                )
            }
        },
        containerColor = container,
        contentColor = content,
        subtitleColor = content,
        titleStyle = MaterialTheme.typography.labelMedium.copy(lineHeight = 22.sp),
        verticalPadding = 8.dp,
        enabled = enabled,
    )
}

/**
 * 单选指示（原版 uh9.c / Wear 单选 20dp）：外环 20dp、环宽 2dp、选中内点 10dp。
 * 放在原版 32×24dp 尾部盒内；行本身 selectable 负责交互与语义。
 */
@Composable
private fun WqRadioMark(selected: Boolean, color: Color) {
    RadioButton(
        selected = selected,
        onClick = null,
        modifier = Modifier.size(20.dp).clearAndSetSemantics {},
        colors = RadioButtonDefaults.colors(
            selectedColor = color,
            unselectedColor = color,
        ),
    )
}

/**
 * 预设强调色块（原版 o50.a 色块）：52dp 高；未选中 50% 胶囊；
 * 选中 18dp 圆角 + 2dp OnSurface 描边 + 对比色 Check（24dp）。
 */
@Composable
private fun AccentSwatch(
    color: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val argb = parseWqHexColor(color)
    val fill = argb?.let { Color(it) } ?: Color.Transparent
    val shape = if (selected) RoundedCornerShape(18.dp) else RoundedCornerShape(50)
    Surface(
        modifier = modifier.height(52.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = "主题色 $color" },
        shape = shape,
        color = fill,
        contentColor = cs.onSurface,
        border = if (selected) BorderStroke(2.dp, cs.onSurface) else null,
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (selected) {
                val tint = when {
                    argb == null -> Color.White
                    accentLuminance(argb) > 0.5f -> Color.Black
                    else -> Color.White
                }
                Icon(WqIcons.Check, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
            }
        }
    }
}

/** 原版色块对勾对比色算法：sRGB 分量加权（0.2126R + 0.7152G + 0.0722B）> 0.5 → 黑，否则白。 */
private fun accentLuminance(argb: Int): Float {
    val r = ((argb shr 16) and 0xFF) / 255f
    val g = ((argb shr 8) and 0xFF) / 255f
    val b = (argb and 0xFF) / 255f
    return 0.2126f * r + 0.7152f * g + 0.0722f * b
}

/** 保活设置（原版 s5b.m）：三项外壳；无障碍行尝试跳系统无障碍设置。 */
@Composable
fun KeepAliveSettingsPage(onBack: () -> Unit) {
    val state = LocalWqSettings.current
    val overlay = LocalWqSettingsOverlay.current
    val s = state.settings
    val context = LocalContext.current
    SettingsScaffold("保活设置", onBack) {
        item(key = "page_note") {
            SettingPageNote("演示设置：以下各项仅保存，不改变实际行为（无障碍行会尝试打开系统设置页）")
        }
        item(key = "bg_service") {
            SettingSwitchRow(
                WqIcons.NotificationsActive,
                "后台常驻运行",
                "通过常驻通知在后台接收消息和语音/视频来电",
                s.backgroundMessageServiceEnabled,
            ) { v -> state.update { it.copy(backgroundMessageServiceEnabled = v) } }
        }
        item(key = "a11y") {
            SettingActionRow(
                WqIcons.AccessibilityNew,
                "无障碍保活",
                "点击前往系统无障碍设置启用",
            ) {
                val ok = runCatching {
                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }.isSuccess
                if (!ok) {
                    overlay.showConfirm(
                        title = "无法打开无障碍设置",
                        text = "当前系统未提供可打开的无障碍设置页面，无法在应用内启用无障碍保活。可使用“后台常驻运行”等其他保活方式。",
                        onConfirm = {},
                    )
                }
            }
        }
        item(key = "heartbeat") {
            SettingSwitchRow(
                WqIcons.MonitorHeart,
                "系统心跳保活",
                "通过系统 Job 唤醒进程以恢复消息接收与来电",
                s.systemHeartbeatKeepAliveEnabled,
            ) { v -> state.update { it.copy(systemHeartbeatKeepAliveEnabled = v) } }
        }
    }
}

private val NotificationLevelOptions = listOf("静默", "普通", "强提醒")
private val IncomingCallOptions = listOf("全屏", "通知")

/** 通知设置（原版 s5b.o）：通知等级 / 后台来电显示（外壳，仅保存选择）。 */
@Composable
fun NotificationSettingsPage(onBack: () -> Unit) {
    val state = LocalWqSettings.current
    val overlay = LocalWqSettingsOverlay.current
    val s = state.settings
    SettingsScaffold("通知设置", onBack) {
        item(key = "page_note") {
            SettingPageNote("演示设置：以下各项仅保存，不改变实际行为")
        }
        item(key = "level") {
            SettingActionRow(
                WqIcons.NotificationsActive,
                "通知等级",
                NotificationLevelOptions.getOrElse(s.notificationLevel) { NotificationLevelOptions[0] },
            ) {
                overlay.showChoice("通知等级", NotificationLevelOptions, s.notificationLevel) { i ->
                    state.update { it.copy(notificationLevel = i) }
                }
            }
        }
        item(key = "call_presentation") {
            SettingActionRow(
                WqIcons.Call,
                "后台来电显示",
                IncomingCallOptions.getOrElse(s.incomingCallPresentation) { IncomingCallOptions[0] },
            ) {
                overlay.showChoice("后台来电显示", IncomingCallOptions, s.incomingCallPresentation) { i ->
                    state.update { it.copy(incomingCallPresentation = i) }
                }
            }
        }
    }
}
