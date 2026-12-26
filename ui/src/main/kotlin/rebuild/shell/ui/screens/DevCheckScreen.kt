package rebuild.shell.ui.screens

import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Slider
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.LocalWqBackend
import androidx.wear.compose.material3.MaterialTheme

private const val TAG = "WearShell"

private data class ResRow(val label: String, val name: String, val id: Int, val value: String)

private val WEAR_STRINGS = listOf(
    "确认按钮" to "wear_m3c_alert_dialog_content_description_confirm_button",
    "取消按钮" to "wear_m3c_alert_dialog_content_description_dismiss_button",
    "滑块减" to "wear_m3c_slider_decrease_content_description",
    "滑块加" to "wear_m3c_slider_increase_content_description",
)

private val ENGINE_ANCHORS = listOf(
    "cfd" to "主VM",
    "fl6" to "门面",
    "qp6" to "主界面",
    "s5b" to "设置",
    "ec8" to "签名伪装",
    "moye.wearqq.ui.screens.v" to "登录UI",
)

private fun lookup(ctx: Context, label: String, name: String): ResRow {
    val id = ctx.resources.getIdentifier(name, "string", ctx.packageName)
    val v = if (id == 0) "<missing>" else try {
        ctx.resources.getString(id)
    } catch (t: Throwable) {
        "<err:${t.message}>"
    }
    return ResRow(label, name, id, v)
}

/**
 * 资源自检页（M1-A）：
 *  - 4 个 wear_m3c 字符串（原 arsc 里存在、stable-ids 对齐后才同 ID）按名字读出显示；
 *  - Wear M3 AlertDialog 的默认 Confirm/Dismiss 图标（contentDescription 来自 R.string）
 *    与 Slider 默认 ± 图标 → 运行期真正的 R.string 解析验证（uiautomator content-desc 可断言）；
 *  - 1.8.7 引擎锚点探测 → 经 WqBackend（独立 UI 包 NoopBackend=false；整合包 EngineBackend）。
 */
@Composable
fun DevCheckScreen() {
    val ctx = LocalContext.current
    val rows = remember { WEAR_STRINGS.map { (label, name) -> lookup(ctx, label, name) } }
    val backend = LocalWqBackend.current
    val anchors = remember(backend) { ENGINE_ANCHORS.map { (cls, role) -> role to backend.classExists(cls) } }
    var showDialog by remember { mutableStateOf(false) }
    var sliderValue by remember { mutableStateOf(4) }

    LaunchedEffect(Unit) {
        rows.forEach { Log.i(TAG, "M1-RES ${it.name}=${it.value} id=0x${it.id.toString(16)}") }
        anchors.forEachIndexed { i, (role, ok) ->
            Log.i(TAG, "M1-ENGINE ${ENGINE_ANCHORS[i].first} ($role) $ok")
        }
        Log.i(TAG, "M1-RES-DONE rows=${rows.size} missing=${rows.count { it.id == 0 }}")
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("资源自检", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(4.dp))

        Button(onClick = { showDialog = true }) { Text("AlertDialog 自检") }
        Spacer(Modifier.height(4.dp))

        Text("slider=$sliderValue", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground)
        Slider(
            value = sliderValue,
            onValueChange = { sliderValue = it },
            steps = 10,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(4.dp))

        for (r in rows) {
            Text("${r.label} = ${r.value}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground)
        }
        Text(
            "id: " + rows.joinToString(" ") { "0x" + it.id.toString(16) },
            fontSize = 8.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
        Spacer(Modifier.height(2.dp))
        for ((role, ok) in anchors) {
            Text("引擎 $role = ${if (ok) "OK" else "MISSING"}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground)
        }
    }

    if (showDialog) {
        AlertDialog(
            visible = true,
            onDismissRequest = { showDialog = false },
            title = { Text("自检对话框") },
            text = { Text("Confirm/Dismiss 的 contentDescription 来自 R.string") },
            confirmButton = {
                AlertDialogDefaults.ConfirmButton(onClick = { showDialog = false })
            },
            dismissButton = {
                AlertDialogDefaults.DismissButton(onClick = { showDialog = false })
            },
        )
    }
}
