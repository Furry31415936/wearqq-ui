package rebuild.shell.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.MaterialTheme
import rebuild.shell.ui.StatementKind
import rebuild.shell.ui.main.components.WqScrollScaffold

/** 声明正文页（「我的 → 声明与许可」里复用）：文本从 APK assets 的 wq 目录读取。 */
@Composable
fun StatementScreen(kind: StatementKind) {
    val ctx = LocalContext.current
    val text = androidx.compose.runtime.remember(kind) {
        try {
            ctx.assets.open("wq/${kind.rawName}.txt").bufferedReader().use { it.readText() }
        } catch (t: Throwable) {
            "（读取 assets/wq/${kind.rawName}.txt 失败：${t.message}）"
        }
    }
    val scrollState = rememberScrollState()
    WqScrollScaffold(scrollState) { _ ->
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(horizontal = 10.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(kind.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(4.dp))
            Text(text, fontSize = 10.sp, lineHeight = 13.sp, color = MaterialTheme.colorScheme.onBackground)
        }
    }
}
