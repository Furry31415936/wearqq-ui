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
import androidx.wear.compose.material3.TextButton
import rebuild.shell.ui.StatementKind
import androidx.wear.compose.material3.MaterialTheme

/** 声明与许可索引页：三份原包 raw 文本。 */
@Composable
fun StatementListScreen(onOpen: (StatementKind) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("声明与许可", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(4.dp))
        for (kind in StatementKind.entries) {
            TextButton(onClick = { onOpen(kind) }) { Text(kind.title, fontSize = 11.sp) }
        }
    }
}

/** 声明正文页：文本从原包 raw 资源实时读取（getIdentifier → openRawResource）。 */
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
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(kind.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(4.dp))
        Text(text, fontSize = 10.sp, lineHeight = 13.sp, color = MaterialTheme.colorScheme.onBackground)
    }
}
