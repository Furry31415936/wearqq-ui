package rebuild.shell.ui.login

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import rebuild.shell.ui.icons.WqIcons
import rebuild.shell.ui.main.components.LocalWqToast
import rebuild.shell.ui.main.components.WqEdgeButton
import rebuild.shell.ui.main.components.WqEdgeScaffold
import rebuild.shell.ui.main.components.WqListScaffold
import rebuild.shell.ui.main.components.rememberWqRoundScalingListState

/**
 * 登录前引导流程的 7 个页面（自研 Compose 复刻原版 LoginPage 的前 7 态）。
 * 文案见 LoginFlowTexts；色板走 MaterialTheme.colorScheme。
 * 页面结构对齐原版：ScalingLazyColumn 列表 + 官方 ScreenScaffold（WqEdgeScaffold）托管的
 * 底部 EdgeButton（原版 v.e：Welcome/ScreenFit 为 icon-only Small(56dp) 箭头、声明页为
 * 带文案 Medium(70dp) 箭头、二维码页为 icon-only Small 刷新图标）；ScalingLazyColumn 自带
 * 表冠旋转滚动。尺寸对齐原版 dump bounds（456px@density2：标题顶 ~77px、标题高 44px、图标 96px…）。
 */

/** 紧凑胶囊：QR 页的演示入口（原版无该按钮，仅用于离线演示进入主界面；避免压住底部边缘按钮）。 */
@Composable
private fun QrDemoEntry(onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.height(40.dp).widthIn(min = 132.dp).clip(MaterialTheme.shapes.extraLarge)
            .background(cs.secondaryContainer).clickable(onClick = onClick).padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text("进入主界面（演示）", color = cs.onSecondaryContainer, fontSize = 13.sp)
    }
}

/** 欢迎使用（原版 LoginPage.Welcome / v.v）：标题 + QQ 图标 + 「WearQQ\nNext」+ 边缘箭头按钮「下一步」。 */
@Composable
fun WelcomePage(onNext: () -> Unit) {
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    val cs = MaterialTheme.colorScheme
    WqEdgeScaffold(
        listState = listState,
        horizontalPadding = 16.dp,
        topPadding = 38.dp,
        verticalArrangement = Arrangement.spacedBy(0.dp),
        edgeButtonSpacing = 0.dp,
        edge = {
            WqEdgeButton(
                icon = WqIcons.ArrowForward,
                contentDescription = LoginFlowTexts.ACTION_NEXT,
                onClick = onNext,
                size = EdgeButtonSize.Small,
                oneHandedPrimary = true,
                oneHandedGestureId = "wq_login_next",
            )
        },
    ) {
        item(key = "title") {
            Text(
                LoginFlowTexts.WELCOME_TITLE, color = cs.onSurfaceVariant,
                fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item(key = "icon") {
            Box(Modifier.fillMaxWidth().padding(top = 27.dp), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White)
                        .semantics { contentDescription = "App Icon" },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(imageVector = WqIcons.QqLogo, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(40.dp))
                }
            }
        }
        item(key = "next") {
            Text(
                LoginFlowTexts.WELCOME_NEXT, color = cs.onSurface,
                fontSize = 18.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            )
        }
    }
}

/**
 * 长文页（原版 zu7.a）：标题 + 段落列表 + 底部 EdgeButton（可带倒计时，等待时禁用并显示「等待 N 秒」）。
 *
 * 2027-01-02：不再放进 ScreenScaffold 的 edgeButton 槽。官方会在列表未滚到底时把 edgeButton
 * 内容做成低 alpha 的揭示动画，长文（尤其隐私页「已了解」）看不懂。这里把确认按钮作为
 * 列表最后一项：先读完再滚到底，按钮始终完整、不透明，也不会浮在正文上遮挡文字。
 */
@Composable
fun LongTextPage(title: String, body: String, actionLabel: String, countdown: Int, onNext: () -> Unit) {
    val listState = rememberWqRoundScalingListState()
    val cs = MaterialTheme.colorScheme
    val ready = countdown <= 0
    val paragraphs = remember(body) { statementParagraphs(body) }
    WqListScaffold(listState) { _ ->
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 38.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            autoCentering = null,
        ) {
            item(key = "title") {
                Text(
                    title, color = cs.onSurfaceVariant,
                    fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                )
            }
            paragraphs.forEachIndexed { index, paragraph ->
                item(key = "p$index") {
                    Text(paragraph, color = cs.onSurfaceVariant, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
            item(key = "action") {
                Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
                WqEdgeButton(
                    icon = WqIcons.ArrowForward,
                    contentDescription = if (ready) actionLabel else LoginFlowTexts.waitButton(countdown),
                    label = if (ready) actionLabel else LoginFlowTexts.waitSub(countdown),
                    onClick = onNext,
                    enabled = ready,
                    size = EdgeButtonSize.Medium,
                    disabledContentColor = cs.onSurfaceVariant,
                    oneHandedPrimary = true,
                    oneHandedGestureId = "wq_login_next",
                )
                }
            }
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

/** 请选择屏幕尺寸（原版 LoginPage.ScreenFit / v.s + v.r + o6a）：列表 + 边缘箭头「下一步」。 */
@Composable
fun ScreenFitPage(selected: ScreenShape, onSelect: (ScreenShape) -> Unit, onNext: () -> Unit) {
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    WqEdgeScaffold(
        listState = listState,
        horizontalPadding = 12.dp,
        topPadding = 38.dp,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        edgeButtonSpacing = 0.dp,
        edge = {
            WqEdgeButton(
                icon = WqIcons.ArrowForward,
                contentDescription = LoginFlowTexts.ACTION_NEXT,
                onClick = onNext,
                size = EdgeButtonSize.Small,
                oneHandedPrimary = true,
                oneHandedGestureId = "wq_login_next",
            )
        },
    ) {
        item(key = "title") {
            Text(
                LoginFlowTexts.SCREEN_FIT_TITLE, color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            )
        }
        for (shape in ScreenShape.entries) {
            item(key = "shape-${shape.name}") {
                ShapeRow(shape = shape, selected = shape == selected, onClick = { onSelect(shape) })
            }
        }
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
    RadioButton(
        selected = selected,
        onClick = null,
        modifier = Modifier.size(22.dp),
        colors = RadioButtonDefaults.colors(
            selectedColor = MaterialTheme.colorScheme.primary,
            unselectedColor = MaterialTheme.colorScheme.outline,
        ),
    )
}

private const val QR_DEMO_PAYLOAD = "WearQQ-UI-DEMO-QR"

/**
 * 登录您的 QQ 账号（原版 LoginPage.Qr / v.q 的离线演示版）：
 * 用 ZXing 在本地生成演示二维码（固定演示串、不发起登录请求）；底部边缘按钮 = 原版「刷新二维码」。
 * 「进入主界面（演示）」为离线演示入口（原版无）。
 */
@Composable
fun QrPlaceholderPage(onEnterMain: () -> Unit = {}) {
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    val cs = MaterialTheme.colorScheme
    val toast = LocalWqToast.current
    val matrix = remember {
        runCatching { QRCodeWriter().encode(QR_DEMO_PAYLOAD, BarcodeFormat.QR_CODE, 0, 0) }.getOrNull()
    }
    WqEdgeScaffold(
        listState = listState,
        horizontalPadding = 16.dp,
        topPadding = 20.dp,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        edgeButtonSpacing = 0.dp,
        edge = {
            WqEdgeButton(
                icon = WqIcons.Refresh,
                contentDescription = "刷新二维码",
                onClick = { toast.show("二维码已刷新（演示）") },
                size = EdgeButtonSize.Small,
                oneHandedPrimary = true,
                oneHandedGestureId = "wq_qr_refresh",
            )
        },
    ) {
        item(key = "title") {
            Text(
                LoginFlowTexts.QR_TITLE, color = cs.onSurfaceVariant,
                fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item(key = "qr") {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier.size(150.dp).clip(MaterialTheme.shapes.large).background(Color.White)
                        .semantics { contentDescription = "演示二维码" },
                    contentAlignment = Alignment.Center,
                ) {
                    if (matrix != null) {
                        Canvas(Modifier.fillMaxSize().padding(10.dp)) {
                            val w = matrix.width
                            val h = matrix.height
                            val cellW = size.width / w
                            val cellH = size.height / h
                            for (y in 0 until h) {
                                for (x in 0 until w) {
                                    if (matrix.get(x, y)) {
                                        drawRect(Color.Black, Offset(x * cellW, y * cellH), Size(cellW + 0.5f, cellH + 0.5f))
                                    }
                                }
                            }
                        }
                    } else {
                        Text("二维码生成失败", color = Color.Black, fontSize = 12.sp)
                    }
                }
            }
        }
        item(key = "hint") {
            Text(
                LoginFlowTexts.QR_HINT, color = cs.onSurfaceVariant, fontSize = 14.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
            )
        }
        item(key = "note") {
            Text(
                "演示二维码 · 登录功能停用", color = cs.onSurfaceVariant, fontSize = 10.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
            )
        }
        item(key = "demo") {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                // 离线演示入口：直接进主界面（独立 UI 包无内核登录；整合包再走真登录）。
                QrDemoEntry(onClick = onEnterMain)
            }
        }
    }
}
