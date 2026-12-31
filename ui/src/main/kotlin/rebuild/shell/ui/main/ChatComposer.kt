package rebuild.shell.ui.main

import android.os.SystemClock
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.delete
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import kotlinx.coroutines.delay
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqAnimatedSticker
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.components.WqBasicTextField
import rebuild.shell.ui.main.components.WqPillButton
import rebuild.shell.ui.main.model.WqSticker
import kotlin.random.Random

/** 聊天页底的二级面板（M2-5）。 */
enum class ChatPane { Emoji, Input }

/**
 * 聊天页底栏（M2-5，仿原版 pf1.h / pf1.i / pf1.j）：
 * 左 表情、中 麦克风（按住录音，演示框架）、右 打开输入页面。
 * 底栏「收起/展开」动画参数照原版：
 *  - 行高 48↔72dp、键高 40↔64dp、键宽 (W-8)/3↔整行 W：spring(0.5f, 400f)
 *  - 两侧按钮淡出/淡入：tween(160ms)（原版 util.S_GET_SMS=160）
 *  - 录音中：26 根音量条（宽 3dp、间距 3dp、高 6dp+level*26dp、圆角）
 *  - 收起：collapse 0..1（chat_bottom_bar_collapse）→ 下移自身高度 + 缩到 0.8 + 淡出到 0
 *  - 按住时长 < 800ms（原版 o8d「录音时间太短」）→ 不发送，原版同款 RoundToast（弧形底边吐司）提示
 */
@Composable
fun ChatComposerBar(
    onEmoji: () -> Unit,
    onInput: () -> Unit,
    onVoiceDemo: () -> Unit,
    swapInputVoiceButtons: Boolean = false,
    hideChatVoiceButton: Boolean = false,
    onTooShort: () -> Unit = {},
    onVoiceCancel: () -> Unit = {},
    onRecordingChange: (Boolean) -> Unit = {},
    collapse: Float = 0f,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    var recording by remember { mutableStateOf(false) }
    var levels by remember { mutableStateOf(listOf<Float>()) }
    var pressStart by remember { mutableStateOf(0L) }
    var barHeight by remember { mutableStateOf(0) }

    // 原版 o8d：按住 < 800ms → Error「录音时间太短」→ c8d 调 kx9.a（原版通用 RoundToast），不发送。
    // releasedInside=false 表示手势移出按钮被取消（滑走取消）：不发送、也不提示「太短」。
    fun releaseVoice(releasedInside: Boolean) {
        val held = SystemClock.elapsedRealtime() - pressStart
        recording = false
        onRecordingChange(false)
        when {
            !releasedInside -> onVoiceCancel()
            held < 800L -> onTooShort()
            else -> onVoiceDemo()
        }
    }

    // 录音（演示）时合成音量采样：每 ~80ms 追加 0.15..0.9，供波形条使用。
    LaunchedEffect(recording) {
        if (!recording) {
            levels = emptyList()
            return@LaunchedEffect
        }
        while (true) {
            delay(80)
            levels = (levels + (0.15f + Random.nextFloat() * 0.75f)).takeLast(26)
        }
    }

    val springSpec = spring<Dp>(dampingRatio = 0.5f, stiffness = 400f)
    val rowHeight by animateDpAsState(if (recording) 72.dp else 48.dp, springSpec, label = "chat_voice_row_height")
    val btnHeight by animateDpAsState(if (recording) 64.dp else 40.dp, springSpec, label = "chat_voice_button_height")
    val otherAlpha by animateFloatAsState(if (recording) 0f else 1f, tween(160), label = "chat_voice_other_buttons_alpha")
    val gap by animateDpAsState(if (recording) 0.dp else 4.dp, springSpec, label = "chat_voice_button_gap")
    val showVoice = !hideChatVoiceButton

    LaunchedEffect(showVoice) {
        if (!showVoice && recording) {
            recording = false
            onRecordingChange(false)
        }
    }

    BoxWithConstraints(
        modifier.fillMaxWidth()
            .onSizeChanged { barHeight = it.height }
            .offset { IntOffset(0, (barHeight * collapse).toInt()) }
            .graphicsLayer {
                val s = 1f - 0.2f * collapse
                scaleX = s
                scaleY = s
                alpha = (1f - collapse).coerceIn(0f, 1f)
            },
    ) {
        val fullWidth = maxWidth - 72.dp          // 原版：水平 padding 36dp × 2
        // 原版 fD = (W - 8dp) / 3；隐藏语音按钮时改为两键等宽。
        val pillWidth = if (showVoice) (fullWidth - 8.dp) / 3 else (fullWidth - 4.dp) / 2
        val sideWidth by animateDpAsState(if (recording) 0.dp else pillWidth, springSpec, label = "chat_voice_button_width")
        val micWidth by animateDpAsState(if (recording) fullWidth else pillWidth, springSpec, label = "chat_voice_button_width")

        Box(
            modifier = Modifier.fillMaxWidth().height(rowHeight).padding(horizontal = 36.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                val emojiPill: @Composable () -> Unit = {
                    ComposerPill(
                        icon = WqIcons.Mood,
                        contentDescription = "表情",
                        width = sideWidth,
                        height = btnHeight,
                        container = cs.surfaceContainerHigh,
                        contentColor = cs.onSurfaceVariant,
                        enabled = !recording,
                        onClick = onEmoji,
                        modifier = Modifier.alpha(otherAlpha),
                    )
                }
                val voicePill: @Composable () -> Unit = {
                    VoiceRecordButton(
                        width = micWidth,
                        height = btnHeight,
                        levels = levels,
                        recording = recording,
                        onPress = {
                            pressStart = SystemClock.elapsedRealtime()
                            recording = true
                            onRecordingChange(true)
                        },
                        onRelease = { inside -> releaseVoice(inside) },
                    )
                }
                val keyboardPill: @Composable () -> Unit = {
                    ComposerPill(
                        icon = WqIcons.KeyboardTab,
                        contentDescription = "打开输入页面",
                        width = sideWidth,
                        height = btnHeight,
                        container = cs.surfaceContainerHigh,
                        contentColor = cs.onSurfaceVariant,
                        enabled = !recording,
                        onClick = onInput,
                        modifier = Modifier.alpha(otherAlpha),
                    )
                }
                if (!showVoice) {
                    emojiPill()
                    keyboardPill()
                } else if (swapInputVoiceButtons) {
                    emojiPill()
                    keyboardPill()
                    voicePill()
                } else {
                    emojiPill()
                    voicePill()
                    keyboardPill()
                }
            }
        }
    }

}

@Composable
private fun ComposerPill(
    icon: ImageVector,
    contentDescription: String,
    width: Dp,
    height: Dp,
    container: Color,
    contentColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.size(width, height).clip(RoundedCornerShape(50))
            .background(container)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = contentColor,
            modifier = Modifier.size(24.dp),
        )
    }
}

/**
 * 录音按钮（原版 pf1.i）：待机 = 麦克风图标（desc「按住录音」）；按下进入 Recording，
 * 胶囊变宽显示音量波形；松开回 Idle 并发送演示语音消息。不录音、不申请权限。
 */
@Composable
private fun VoiceRecordButton(
    width: Dp,
    height: Dp,
    levels: List<Float>,
    recording: Boolean,
    onPress: () -> Unit,
    onRelease: (Boolean) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val curOnPress by rememberUpdatedState(onPress)
    val curOnRelease by rememberUpdatedState(onRelease)
    Box(
        modifier = Modifier.size(width, height).clip(RoundedCornerShape(50))
            .background(cs.primaryContainer)
            .semantics {
                contentDescription = "按住录音"
                role = Role.Button
                // 读屏/TalkBack：点击可切换开始/结束（按住手势对读屏用户不可用）。
                onClick(label = if (recording) "结束录音" else "开始录音") {
                    if (!recording) curOnPress() else curOnRelease(true)
                    true
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        curOnPress()
                        // tryAwaitRelease() 返回 false 表示手势被取消（移出按钮范围 / 被消费）。
                        val releasedInside = tryAwaitRelease()
                        curOnRelease(releasedInside)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        if (recording) {
            VoiceWaveform(levels = levels, color = cs.onPrimaryContainer)
        } else {
            Icon(
                WqIcons.Mic,
                contentDescription = null,
                tint = cs.onPrimaryContainer,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

/** 音量波形（原版 pf1.j）：最多 26 根竖条，不足前置补 0.08；高 6dp + level*26dp。 */
@Composable
private fun VoiceWaveform(levels: List<Float>, color: Color) {
    val bars = if (levels.size >= 26) {
        levels.takeLast(26)
    } else {
        List(26 - levels.size) { 0.08f } + levels
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        bars.forEach { lv ->
            val h = (6f + lv.coerceIn(0f, 1f) * 26f).dp
            Box(
                Modifier.width(3.dp).height(h).clip(RoundedCornerShape(50)).background(color),
            )
        }
    }
}

/** 表情面板（M2-5）：选一个表情/动态表情即发送并返回聊天页。 */
@Composable
fun ChatEmojiPane(
    onSend: (String) -> Unit,
    onBack: () -> Unit,
    stickers: List<WqSticker> = emptyList(),
    onSendSticker: (WqSticker) -> Unit = {},
) {
    val cs = MaterialTheme.colorScheme
    val emojis = remember {
        listOf(
            "😀", "😄", "😂", "😊",
            "😉", "😍", "🥰", "😘",
            "👍", "👏", "🎉", "❤️",
            "🔥", "🌹", "😭", "😅",
        )
    }
    val rows = remember(emojis) { emojis.chunked(4) }
    val stickerRows = remember(stickers) { stickers.chunked(3) }
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    ScalingLazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 30.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        autoCentering = null,
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                WqBackEscapeChip(onBack)
                Spacer(Modifier.width(8.dp))
                Text("表情", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
            }
        }
        items(rows) { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                row.forEach { e ->
                    Box(
                        modifier = Modifier.size(46.dp).clip(CircleShape)
                            .background(cs.surfaceContainerHigh)
                            .clickable {
                                onSend(e)
                                onBack()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(e, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
        if (stickerRows.isNotEmpty()) {
            item {
                Text(
                    "动态表情",
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onSurface,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            items(stickerRows) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEach { s ->
                        Box(
                            modifier = Modifier.size(46.dp).clip(CircleShape)
                                .background(cs.surfaceContainerHigh)
                                .clickable {
                                    onSendSticker(s)
                                    onBack()
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            WqAnimatedSticker(sticker = s, modifier = Modifier.size(40.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * 文字输入页（原版「打开输入页面」）：输入后 IME Send 或「发送」按钮 → 发送并返回聊天页。
 * 草稿由上层按 chatId 保存（[draft]/[onDraftChange]）：返回聊天/重开输入页后内容仍在，发送成功后清空。
 */
@Composable
fun ChatInputPane(
    onSend: (String) -> Unit,
    onBack: () -> Unit,
    draft: String = "",
    onDraftChange: (String) -> Unit = {},
) {
    val cs = MaterialTheme.colorScheme
    val focus = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    // Compose 1.14：改用 TextFieldState（旧 BasicTextField(value,onValueChange) 已弃用）。
    val textState = rememberTextFieldState(initialText = draft)
    val latestDraft by rememberUpdatedState(draft)
    val latestOnDraftChange by rememberUpdatedState(onDraftChange)
    var focused by remember { mutableStateOf(false) }

    // 编辑 → 回写草稿（上层保存，用于返回/切换会话后保留）。
    LaunchedEffect(textState) {
        snapshotFlow { textState.text.toString() }.collect { t ->
            if (t != latestDraft) latestOnDraftChange(t)
        }
    }
    // 注意：这里**不要**做「draft 变化 → 回写 textState」的反向同步。
    // draft 每次输入都会经 onDraftChange 回到上层再作为参数传回来，反向同步在重组时序上
    // 会把旧值写回输入框，快速输入时丢字（实测 "draft" 变成 "draf"）。
    // 输入框自身是编辑期间的唯一数据源；离开后重新进入由 rememberTextFieldState(initialText=draft) 播种，
    // 发送成功后的清空由 doSend 直接编辑 state + onDraftChange("") 完成。

    fun doSend() {
        // 必须在这里读最新 state 文本（IME 提交后立即触发 onSend 时，组合时捕获的旧值不可用）
        val t = textState.text.toString().trim()
        if (t.isNotEmpty()) {
            onSend(t)
            // 发送成功：清空输入框与草稿。
            onDraftChange("")
            textState.edit { delete(0, length) }
            focus.clearFocus()
            onBack()
        }
    }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    // imePadding：非全屏 IME 时输入区随键盘上移；Wear OS 7.1 的 Gboard 为全屏组合界面（系统行为，见文档）。
    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 10.dp, vertical = 24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            WqBackEscapeChip(onBack)
            Spacer(Modifier.width(8.dp))
            Text("发消息", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
        }
        Spacer(Modifier.height(8.dp))
        WqBasicTextField(
            state = textState,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurface),
            cursorBrush = SolidColor(cs.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            onImeAction = { doSend() },
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
                .clip(MaterialTheme.shapes.extraLarge)
                .background(cs.surfaceContainerHigh)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .onFocusChanged { focused = it.isFocused },
            placeholder = {
                Text("说点什么…", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            },
            showPlaceholder = textState.text.isEmpty() && !focused,
        )
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            WqPillButton(label = "发送", onClick = { doSend() }, enabled = textState.text.isNotBlank())
        }
    }
}
