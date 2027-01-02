package rebuild.shell.ui.main

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import rebuild.shell.ui.main.components.wqScreenHorizontalPadding
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.main.components.WqAvatar
import rebuild.shell.ui.main.components.WqBackEscapeChip
import rebuild.shell.ui.main.components.WqPillButton
import rebuild.shell.ui.main.model.ContactKind
import rebuild.shell.ui.main.model.WqContact

/** 好友 / 群聊 资料详情（一层，自研）。 */
@Composable
fun ContactDetailScreen(contact: WqContact, onBack: () -> Unit, onMessage: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = wqScreenHorizontalPadding()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 16.dp)) { WqBackEscapeChip(onBack) }
        Spacer(Modifier.height(4.dp))
        WqAvatar(contact.avatar, 62.dp)
        Spacer(Modifier.height(6.dp))
        Text(contact.name, color = cs.onSurface, style = MaterialTheme.typography.titleLarge)
        Text(contact.subtitle, color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(3.dp))
        Text(
            if (contact.kind == ContactKind.Group) "群聊" else "好友",
            color = cs.primary,
            style = MaterialTheme.typography.bodyExtraSmall,
        )
        Spacer(Modifier.height(12.dp))
        if (contact.chatId != null) {
            WqPillButton("发消息", onClick = { onMessage(contact.chatId) })
        } else {
            Text("还没有聊过天", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyExtraSmall)
        }
    }
}
