package rebuild.shell.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.TextButton
import androidx.wear.compose.material3.MaterialTheme
import rebuild.shell.ui.icons.WqIcons

/**
 * 欢迎页 = M1 登录入口。
 * - App 图标来自原包 drawable/qq（按名字取，不改原资源）。
 * - 「登录」先弹 Wear M3 AlertDialog（默认 Confirm/Dismiss 图标带 R.string contentDescription
 *   → 运行期验证 --stable-ids 对齐的 wear_m3c 字符串）；确认后进入 Home 骨架。
 */
@Composable
fun WelcomeScreen(
    onLogin: () -> Unit,
    onOpenStatements: () -> Unit,
) {
    var showLoginDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(imageVector = WqIcons.QqLogo, contentDescription = "QQ", tint = Color.Unspecified, modifier = Modifier.size(44.dp))
        Text("WearQQ", color = MaterialTheme.colorScheme.primary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("手表 QQ · 自研界面", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), fontSize = 11.sp)
        Spacer(Modifier.height(8.dp))
        Button(onClick = { showLoginDialog = true }) { Text("登录") }
        Spacer(Modifier.height(2.dp))
        TextButton(onClick = onOpenStatements) { Text("查看声明", fontSize = 11.sp) }
    }

    if (showLoginDialog) {
        AlertDialog(
            visible = true,
            onDismissRequest = { showLoginDialog = false },
            title = { Text("登录") },
            text = { Text("登录引擎接入将在下一批完成。") },
            confirmButton = {
                AlertDialogDefaults.ConfirmButton(onClick = {
                    showLoginDialog = false
                    onLogin()
                })
            },
            dismissButton = {
                AlertDialogDefaults.DismissButton(onClick = { showLoginDialog = false })
            },
        )
    }
}
