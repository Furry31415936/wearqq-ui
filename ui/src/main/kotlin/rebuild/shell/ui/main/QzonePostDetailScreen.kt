package rebuild.shell.ui.main

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.model.WqQzonePost
import rebuild.shell.ui.main.components.WqScrollScaffold
import rebuild.shell.ui.main.components.wqScreenHorizontalPadding

/** QQ空间 动态详情（一层）：完整正文 + 图片占位 + 点赞。 */
@Composable
fun QzonePostDetailScreen(post: WqQzonePost, onBack: () -> Unit, onToggleLike: () -> Unit) {
    val scrollState = rememberScrollState()
    WqScrollScaffold(scrollState) { _ ->
    Column(Modifier.fillMaxSize().padding(horizontal = wqScreenHorizontalPadding())) {
            Row(Modifier.fillMaxWidth().padding(top = 30.dp)) { WqBackEscapeChip(onBack) }
            Spacer(Modifier.height(4.dp))
            Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(scrollState)) {
                QzonePostCard(
                    post = post,
                    onToggleLike = onToggleLike,
                    onClick = null,
                    expanded = true,
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
