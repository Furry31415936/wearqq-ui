package rebuild.shell.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import rebuild.shell.ui.StatementKind
import rebuild.shell.ui.main.components.WqEdgeScaffold
import rebuild.shell.ui.main.components.rememberWqRoundScalingListState

/** 原版 zu7 的声明正文行：普通行或「一、…」小标题。 */
internal data class StatementLine(val text: String, val heading: Boolean)

private val statementHeading = Regex("^[一二三四五六七八九十]+、")

/**
 * 对齐原版 zu7/xu7：过滤空行；行首 `* ` 改成 `• `；`^[一二三四五六七八九十]+、` 为小标题。
 * 纯函数，便于单测（不依赖 Compose/Android）。
 */
internal fun parseStatementLines(raw: String): List<StatementLine> =
    raw.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { line ->
            val text = if (line.startsWith("* ")) "• " + line.substring(2) else line
            StatementLine(text = text, heading = statementHeading.containsMatchIn(text))
        }
        .toList()

/**
 * 声明正文页（关于页三项声明）：按原版 zu7 的层级渲染。
 *
 * - 标题 titleMedium / onSurface，居中，底 4dp；
 * - 正文逐行：小标题 titleSmall / onSurfaceVariant（上下 8dp），普通行 bodyMedium / primary；
 * - 每项宽度 90% 居中，无底部按钮（原版 function0=null，不显示 EdgeButton）。
 */
@Composable
fun StatementScreen(kind: StatementKind) {
    val ctx = LocalContext.current
    val text = remember(kind) {
        try {
            ctx.assets.open("wq/${kind.rawName}.txt").bufferedReader().use { it.readText() }
        } catch (t: Throwable) {
            "（读取 assets/wq/${kind.rawName}.txt 失败：${t.message}）"
        }
    }
    val lines = remember(text) { parseStatementLines(text) }
    val listState = rememberWqRoundScalingListState()
    val cs = MaterialTheme.colorScheme

    WqEdgeScaffold(
        listState = listState,
        verticalArrangement = Arrangement.Top,
        edge = null,
    ) {
        item(key = "statement_title") {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    kind.title,
                    color = cs.onSurface,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(0.9f).padding(bottom = 4.dp),
                )
            }
        }
        lines.forEachIndexed { index, line ->
            item(key = "line_$index") {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        line.text,
                        color = if (line.heading) cs.onSurfaceVariant else cs.primary,
                        style = if (line.heading) {
                            MaterialTheme.typography.titleSmall
                        } else {
                            MaterialTheme.typography.bodyMedium
                        },
                        modifier = Modifier.fillMaxWidth(0.9f)
                            .padding(top = if (line.heading) 8.dp else 0.dp, bottom = 8.dp),
                    )
                }
            }
        }
    }
}
