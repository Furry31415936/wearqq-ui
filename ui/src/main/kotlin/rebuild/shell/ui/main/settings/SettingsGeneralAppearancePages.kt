package rebuild.shell.ui.main.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.icons.WqIcons
import kotlin.math.roundToInt

private val MicGainOptions = listOf("关闭", "轻度 ×1.5", "中度 ×2.0", "强力 ×3.0")

private fun micGainLabel(level: Int): String = MicGainOptions.getOrElse(level) { MicGainOptions[0] }

/** 通用设置（原版 s5b.k）。 */
@Composable
fun GeneralSettingsPage(onBack: () -> Unit) {
    val state = LocalWqSettings.current
    val overlay = LocalWqSettingsOverlay.current
    val s = state.settings
    SettingsScaffold("通用设置", onBack) {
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

/** 外观主题（原版 o50.a）：主题色预览 + 自定义颜色 + 聊天背景三项（背景为外壳）。 */
@Composable
fun AppearanceSettingsPage(onBack: () -> Unit) {
    val state = LocalWqSettings.current
    val s = state.settings
    val cs = MaterialTheme.colorScheme
    val customArgb = s.themeColorHex?.let { parseWqHexColor(it) }
    var editingColor by remember { mutableStateOf(false) }
    var colorInput by remember { mutableStateOf(s.themeColorHex ?: "") }
    val inputArgb = parseWqHexColor(colorInput)
    val inputBlank = colorInput.trim().isEmpty()
    val hint = if (!inputBlank && inputArgb == null) "请输入 6 位十六进制颜色" else "例如 #4FC3F7"

    SettingsScaffold("外观主题", onBack) {
        item(key = "theme_preview") {
            SettingRowBasePublic(
                icon = WqIcons.Palette,
                title = if (customArgb != null) "已启用自定义主题色" else "当前使用",
                subtitle = if (customArgb != null) "主题色 ${s.themeColorHex}" else "主题色 跟随系统动态取色 / 默认",
                leading = {
                    Box(
                        Modifier.padding(end = 2.dp).size(28.dp).clip(RoundedCornerShape(50))
                            .background(if (customArgb != null) Color(customArgb) else cs.primary),
                    )
                },
            )
        }
        item(key = "apply_color") {
            SettingActionRow(
                icon = WqIcons.Colorize,
                title = "应用自定义颜色",
                subtitle = hint,
                selected = customArgb != null,
            ) { editingColor = !editingColor }
        }
        if (editingColor) {
            item(key = "color_editor") {
                Column(Modifier.fillMaxWidth()) {
                    SettingTextField(
                        label = "输入自定义颜色",
                        value = colorInput,
                        onValueChange = { raw ->
                            colorInput = raw
                            val parsed = parseWqHexColor(raw)
                            when {
                                parsed != null -> {
                                    val hex = String.format("#%06X", parsed and 0xFFFFFF)
                                    state.update { it.copy(themeColorHex = hex) }
                                }
                                raw.trim().isEmpty() -> state.update { it.copy(themeColorHex = null) }
                            }
                        },
                        icon = WqIcons.Edit,
                        placeholder = "例如 #4FC3F7",
                        singleLine = true,
                    )
                    if (!inputBlank && inputArgb == null) {
                        Text(
                            "请输入 6 位十六进制颜色",
                            color = cs.error,
                            style = MaterialTheme.typography.bodyExtraSmall,
                            modifier = Modifier.padding(start = 4.dp, top = 2.dp),
                        )
                    }
                }
            }
        }
        item(key = "bg_pick") {
            SettingActionRow(
                icon = WqIcons.Wallpaper,
                title = "选择背景图片",
                subtitle = if (s.chatBackgroundSet) "已设置，重新选择将替换当前图片" else "未设置，使用默认背景",
            ) {
                // 外壳：我方聊天页暂不支持背景图片，不触发系统选图。
            }
        }
        item(key = "bg_clear") {
            SettingActionRow(
                icon = WqIcons.Delete,
                title = "清除背景图片",
                subtitle = "恢复默认聊天背景",
            ) {
                state.update { it.copy(chatBackgroundSet = false) }
            }
        }
        item(key = "bg_darken") {
            SettingSliderRow(
                icon = WqIcons.BrightnessMedium,
                title = "背景变暗程度",
                valueLabel = "${(s.chatBackgroundDarken * 100).roundToInt()}%",
                value = s.chatBackgroundDarken,
                valueRange = 0f..0.9f,
                steps = 8,
            ) { v ->
                state.update { it.copy(chatBackgroundDarken = v) }
            }
        }
    }
}

/** 外观预览卡（原版 b9c/yma 预览块）：与设置行同卡片风格，左侧可插入色板圆点。 */
@Composable
private fun SettingRowBasePublic(
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    title: String,
    subtitle: String?,
    leading: @Composable (() -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
            .background(cs.surfaceContainer).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) leading()
        if (icon != null) {
            androidx.wear.compose.material3.Icon(
                icon,
                contentDescription = null,
                tint = cs.onSurface,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(8.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = cs.onSurface, style = MaterialTheme.typography.titleSmall)
            if (!subtitle.isNullOrEmpty()) {
                Text(subtitle, color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall)
            }
        }
    }
}

/** 保活设置（原版 s5b.m）：三项外壳；无障碍行尝试跳系统无障碍设置。 */
@Composable
fun KeepAliveSettingsPage(onBack: () -> Unit) {
    val state = LocalWqSettings.current
    val overlay = LocalWqSettingsOverlay.current
    val s = state.settings
    val context = LocalContext.current
    SettingsScaffold("保活设置", onBack) {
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
