package rebuild.shell.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.components.WqBasicTextField
import rebuild.shell.ui.main.components.WqScrollScaffold
import rebuild.shell.ui.main.components.wqScreenHorizontalPadding

/**
 * 发布动态（原版 qzonePublish / ag9.a 的精简文本版）：
 * 标题「发动态」、占位「说点什么」、字数「N 字」、按钮「发表动态」。
 * 原版的图片/视频/表情/@好友/位置/拍照/录像/语音输入不在本 UI 能力内，未绘制假入口。
 */
@Composable
fun QzonePublishScreen(
    onBack: () -> Unit,
    onPublish: (String) -> Unit,
    draft: String = "",
    onDraftChange: (String) -> Unit = {},
) {
    // Compose 1.14：改用 TextFieldState；草稿由上层保存（返回后再进来仍在；发表成功清空）。
    val textState = rememberTextFieldState(initialText = draft)
    val latestDraft by rememberUpdatedState(draft)
    val latestOnDraftChange by rememberUpdatedState(onDraftChange)
    val text = textState.text
    LaunchedEffect(textState) {
        snapshotFlow { textState.text.toString() }.collect { t ->
            if (t != latestDraft) latestOnDraftChange(t)
        }
    }
    // 同 ChatInputPane：不做「draft 变化 → 回写 textState」的反向同步（回声会在重组时序上截断正在输入的文字）。
    val cs = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    WqScrollScaffold(scrollState) { _ ->
    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = wqScreenHorizontalPadding())) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(top = 30.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WqBackEscapeChip(onBack)
                    Spacer(Modifier.width(8.dp))
                    Text("发动态", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                }
            }
            // 发表按钮：不放页面底部（返回 QQ空间 后同一坐标会落在「动态消息」行上，易误触），
            // 放在页头下方右侧；该位置在 QQ空间 页上不可点击，避免发布返回时的连带点击。
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp, end = 2.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                val canSend = text.isNotBlank()
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(50))
                        .background(if (canSend) cs.primary else cs.surfaceContainerHigh)
                        .clickable(enabled = canSend, onClick = { onPublish(textState.text.toString()) })
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Text(
                        "发表动态",
                        color = if (canSend) cs.onPrimary else cs.outline,
                        style = MaterialTheme.typography.bodyExtraSmall,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(scrollState),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
                        .background(cs.surfaceContainer).padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    WqBasicTextField(
                        state = textState,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(color = cs.onSurface),
                        cursorBrush = SolidColor(cs.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        onImeAction = {
                            if (textState.text.isNotBlank()) onPublish(textState.text.toString())
                        },
                        placeholder = {
                            Text("说点什么", color = cs.outline, style = MaterialTheme.typography.bodySmall)
                        },
                        showPlaceholder = textState.text.isEmpty(),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${text.length} 字",
                        color = cs.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyExtraSmall,
                        modifier = Modifier.align(Alignment.End),
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
