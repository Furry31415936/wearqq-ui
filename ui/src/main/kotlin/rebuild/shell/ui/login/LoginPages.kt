package rebuild.shell.ui.login

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.wear.compose.material3.MaterialTheme
import rebuild.shell.ui.icons.WqIcons
import androidx.wear.compose.material3.Icon
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Text

/**
 * 登录前引导流程的 7 个页面（自研 Compose 复刻原版 LoginPage 的前 7 态）。
 * 文案见 LoginFlowTexts；色板走 MaterialTheme.colorScheme（WqColor.kt 的 Material You dark scheme）。
 * 尺寸对齐原版 dump bounds（456px@density2：标题顶 ~77px、标题高 44px、图标 96px、正文行高 36px…）。
 */

/** 大胶囊按钮（v.e）：M3 primary/onPrimary token（→ 箭头 + 文案），52dp 高，形状取 theme shapes。 */
@Composable
fun BigPillButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val bg = if (enabled) cs.primary else cs.surfaceContainerHigh
    val fg = if (enabled) cs.onPrimary else cs.outline
    Box(
        modifier = Modifier.height(52.dp).widthIn(min = 142.dp).clip(MaterialTheme.shapes.extraLarge).background(bg)
            .clickable(enabled = enabled, onClick = onClick).padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("→", color = fg, fontSize = 20.sp)
            Spacer(Modifier.width(8.dp))
            Text(label, color = fg, fontSize = 16.sp)
        }
    }
}

/** 欢迎使用（原版 LoginPage.Welcome / v.v）：标题 + QQ 图标 + 「WearQQ\nNext」+ 下一步。 */
@Composable
fun WelcomePage(onNext: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(38.dp))
        Text(
            LoginFlowTexts.WELCOME_TITLE, color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(27.dp))
        Box(
            modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White)
                .semantics { contentDescription = "App Icon" },
            contentAlignment = Alignment.Center,
        ) {
            Icon(imageVector = WqIcons.QqLogo, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(
            LoginFlowTexts.WELCOME_NEXT, color = MaterialTheme.colorScheme.onSurface,
            fontSize = 18.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(5.dp))
        BigPillButton(LoginFlowTexts.ACTION_NEXT, enabled = true, onClick = onNext)
    }
}

/** 长文页（原版 zu7.a）：居中标题 + 可滚动正文 + 底部胶囊按钮（可带倒计时）。 */
@Composable
fun LongTextPage(title: String, body: String, actionLabel: String, countdown: Int, onNext: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(38.dp))
        Text(
            title, color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, lineHeight = 18.sp)
        Spacer(Modifier.height(14.dp))
        NextButton(actionLabel, countdown, onNext)
        Spacer(Modifier.height(8.dp))
    }
}

/** 原版 zu7 的底部按钮：倒计时中显示「请等待 N 秒」不可点（副标「等待 N 秒」），到点显示 actionLabel。 */
@Composable
fun NextButton(actionLabel: String, countdown: Int, onNext: () -> Unit) {
    val ready = countdown <= 0
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        BigPillButton(
            label = if (ready) actionLabel else LoginFlowTexts.waitButton(countdown),
            enabled = ready,
            onClick = onNext,
        )
        if (!ready) {
            Spacer(Modifier.height(2.dp))
            Text(LoginFlowTexts.waitSub(countdown), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
        }
    }
}

/** 原始 raw 声明页（原版 kx8.a → ix8 的 title/raw）：非商业化声明 / 免责声明。 */
@Composable
fun RawStatementPage(title: String, rawName: String, countdown: Int, onNext: () -> Unit) {
    val ctx = LocalContext.current
    val body = remember(rawName) {
        try {
            ctx.assets.open("wq/$rawName.txt").bufferedReader().use { it.readText() }
        } catch (t: Throwable) {
            "（读取 assets/wq/$rawName.txt 失败：${t.message}）"
        }
    }
    LongTextPage(title = title, body = body, actionLabel = LoginFlowTexts.ACTION_NEXT, countdown = countdown, onNext = onNext)
}

/** 请选择屏幕尺寸（原版 LoginPage.ScreenFit / v.s + v.r + o6a）。 */
@Composable
fun ScreenFitPage(selected: ScreenShape, onSelect: (ScreenShape) -> Unit, onNext: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(38.dp))
        Text(
            LoginFlowTexts.SCREEN_FIT_TITLE, color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        for (shape in ScreenShape.entries) {
            ShapeRow(shape = shape, selected = shape == selected, onClick = { onSelect(shape) })
            Spacer(Modifier.height(6.dp))
        }
        Spacer(Modifier.height(6.dp))
        BigPillButton(LoginFlowTexts.ACTION_NEXT, enabled = true, onClick = onNext)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ShapeRow(shape: ScreenShape, selected: Boolean, onClick: () -> Unit) {
    // 原版实测：Auto 行不可点（默认选中），Round/Square 可点。
    val clickable = shape != ScreenShape.Auto
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
    val fg = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier.fillMaxWidth().height(52.dp).clip(MaterialTheme.shapes.extraLarge).background(bg)
            .then(if (clickable) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ShapeGlyph(shape, fg)
        Spacer(Modifier.width(12.dp))
        Text(shape.label, color = fg, fontSize = 16.sp)
        Spacer(Modifier.weight(1f))
        RadioMark(selected)
    }
}

/** 三个选项的 leading 图标：官方 Material Icons（与原版一致：Filled.Autorenew / Filled.Watch / Filled.CropSquare）。 */
@Composable
private fun ShapeGlyph(shape: ScreenShape, tint: Color) {
    val icon = when (shape) {
        ScreenShape.Auto -> WqIcons.Autorenew
        ScreenShape.Round -> WqIcons.Watch
        ScreenShape.Square -> WqIcons.CropSquare
    }
    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
}

/** 单选圈：未选=空心环（outline 色）；选中=浅蓝环 + 实心点。 */
@Composable
private fun RadioMark(selected: Boolean) {
    val accent = MaterialTheme.colorScheme.primary
    val line = MaterialTheme.colorScheme.outline
    Canvas(Modifier.size(22.dp)) {
        if (selected) {
            drawCircle(accent, radius = size.minDimension * 0.42f, style = Stroke(width = 2.dp.toPx()))
            drawCircle(accent, radius = size.minDimension * 0.22f)
        } else {
            drawCircle(line, radius = size.minDimension * 0.42f, style = Stroke(width = 2.dp.toPx()))
        }
    }
}

/** 登录您的 QQ 账号（原版 LoginPage.Qr 的静态占位：不请求真实二维码）。 */
@Composable
fun QrPlaceholderPage(onEnterMain: () -> Unit = {}) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(20.dp))
        Text(
            LoginFlowTexts.QR_TITLE, color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier.size(150.dp).clip(MaterialTheme.shapes.large).background(MaterialTheme.colorScheme.onSurface)
                .semantics { contentDescription = "QQ 登录二维码" },
            contentAlignment = Alignment.Center,
        ) {
            Text("二维码占位（待接入）", color = MaterialTheme.colorScheme.surfaceContainerLow, fontSize = 12.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text(LoginFlowTexts.QR_HINT, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        // M2-1：QR 占位页的演示入口 —— 直接进主界面（独立 UI 包无内核登录；整合包 M2-2 再走真登录）。
        BigPillButton("进入主界面（演示）", enabled = true, onClick = onEnterMain)
        Spacer(Modifier.height(8.dp))
    }
}
