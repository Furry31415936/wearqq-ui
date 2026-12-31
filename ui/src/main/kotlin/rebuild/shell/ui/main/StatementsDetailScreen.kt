package rebuild.shell.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.StatementKind
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.WqActionRow
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.settings.LocalWqSettings
import rebuild.shell.ui.screens.StatementScreen

/** 我的 → 声明与许可：列表 → 正文（复用 M1-A 的 StatementScreen，assets 文本）。 */
@Composable
fun StatementsDetailScreen(onBack: () -> Unit) {
    var kind by remember { mutableStateOf<StatementKind?>(null) }
    val blockBack = LocalWqSettings.current.settings.blockBackButton
    BackHandler(enabled = kind != null && !blockBack) { kind = null }
    val k = kind
    if (k == null) {
        Column(Modifier.fillMaxSize().padding(horizontal = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WqBackEscapeChip(onBack)
                Spacer(Modifier.width(8.dp))
                Text("声明与许可", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(Modifier.height(8.dp))
            for (sk in StatementKind.entries) {
                WqActionRow(WqIcons.Info, sk.title, onClick = { kind = sk })
                Spacer(Modifier.height(4.dp))
            }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WqBackEscapeChip(onBack = { kind = null })
                Spacer(Modifier.width(8.dp))
                Text(k.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            Box(Modifier.weight(1f).fillMaxWidth()) { StatementScreen(k) }
        }
    }
}
