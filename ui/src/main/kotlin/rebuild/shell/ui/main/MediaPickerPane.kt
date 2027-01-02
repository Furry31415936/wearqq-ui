package rebuild.shell.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import coil3.compose.AsyncImage
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.components.WqEdgeButton
import rebuild.shell.ui.main.components.WqEdgeScaffold

/**
 * 图片选择页（原版 mediaPicker/{chatId} → pe1 的精简版）：
 * 内置相册示例图片（assets/photos，可由后端替换为真实相册）；多选；底部官方 EdgeButton「发送」
 * 选中至少一张才可用；发送后由上层把所选图片作为 token 插回发消息页。
 */
@Composable
fun MediaPickerPane(
    images: List<String>,
    onSend: (List<String>) -> Unit,
    onBack: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    var selected by remember { mutableStateOf(listOf<String>()) }
    val rows = remember(images) { images.chunked(2) }

    WqEdgeScaffold(
        listState = listState,
        edge = {
            WqEdgeButton(
                icon = WqIcons.Send,
                contentDescription = "发送",
                onClick = { if (selected.isNotEmpty()) onSend(selected) },
                enabled = selected.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
                oneHandedPrimary = true,
                oneHandedGestureId = "wq_media_send",
            )
        },
    ) {
        item(key = "title") {
            Box(Modifier.fillMaxWidth()) {
                WqBackEscapeChip(onBack, Modifier.align(Alignment.CenterStart))
                Text(
                    "选择图片",
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
        if (images.isEmpty()) {
            item(key = "empty") {
                Text(
                    "没有可发送的图片",
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                )
            }
        }
        items(rows) { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { asset ->
                    val isSelected = asset in selected
                    Box(
                        modifier = Modifier.weight(1f).aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(cs.surfaceContainerHigh)
                            .border(
                                width = if (isSelected) 2.dp else 0.dp,
                                color = if (isSelected) cs.primary else Color.Transparent,
                                shape = RoundedCornerShape(16.dp),
                            )
                            .clickable(role = Role.Button) {
                                selected = if (isSelected) selected - asset else selected + asset
                            }
                            .semantics {
                                contentDescription = if (isSelected) "已选择图片" else "图片"
                                role = Role.Button
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        AsyncImage(
                            model = "file:///android_asset/$asset",
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().padding(if (isSelected) 2.dp else 0.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        )
                        if (isSelected) {
                            Box(
                                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
                                    .size(20.dp).clip(CircleShape).background(cs.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    WqIcons.Check,
                                    contentDescription = null,
                                    tint = cs.onPrimary,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
