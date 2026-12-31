package rebuild.shell.ui.main.components

import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.min

/**
 * 原版 RoundToast（WearQQ 1.8.7：`kx9.a` 叠加 + `lx9` 自绘；是全应用 17 处轻提示的通用组件）：
 *  - 沿圆屏底边的弧形深色胶囊带（内带 24dp `0xCC1A1A1A`、外描边 26dp `0x33FFFFFF`，圆头）；
 *  - 白色粗体 13dp 文字沿弧线居中排布（letterSpacing 0.05，fake bold）；
 *  - 圆心 = 屏幕中心，radius = min(w,h)/2 − 8dp − 13dp；
 *    sweep = clamp((textWidth + 20dp) / (radius×2π) × 360°, 20°, 140°)；addArc(90° + sweep/2, −sweep)；
 *  - 动画（原版 `ViewPropertyAnimator`）：进场 translationY 100px→0 + alpha 0→1（400ms，
 *    OvershootInterpolator(1.2f)）→ 停留 2000ms → 退场 translationY 0→100px + alpha 1→0
 *    （400ms，默认 AccelerateDecelerate）；新的 Toast 会取消旧的并重播；
 *  - 非阻塞：不拦截触摸（对应原版 FLAG_NOT_FOCUSABLE | FLAG_NOT_TOUCHABLE）。
 */
@Composable
fun WqRoundToast(
    trigger: Int,
    text: String,
    modifier: Modifier = Modifier,
    onFinished: () -> Unit = {},
) {
    val density = LocalDensity.current
    val progress = remember { Animatable(0f) }
    val curText by rememberUpdatedState(text)
    val curOnFinished by rememberUpdatedState(onFinished)
    val paints = remember(density.density) { ToastPaints(density.density) }

    LaunchedEffect(trigger) {
        if (trigger <= 0) return@LaunchedEffect
        // 原版：先移除旧 Toast / 取消旧计时，再从初始态重播。
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(400, easing = OvershootEasing),
        )
        delay(2_000L)
        progress.animateTo(
            targetValue = 0f,
            animationSpec = tween(400, easing = AccelDecelEasing),
        )
        curOnFinished()
    }

    Box(
        modifier = modifier.fillMaxSize().graphicsLayer {
            alpha = progress.value.coerceIn(0f, 1f)
            translationY = 100f * (1f - progress.value)
        },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val msg = curText
            if (msg.isEmpty()) return@Canvas
            val w = size.width
            val h = size.height
            val bandPx = 24.dp.toPx()
            val borderPx = 1.dp.toPx()
            val marginPx = 8.dp.toPx()
            val radius = min(w, h) / 2f - marginPx - (borderPx * 2f + bandPx) / 2f
            if (radius <= 0f) return@Canvas
            val textWidth = paints.text.measureText(msg)
            val sweep = (((textWidth + 20.dp.toPx()) / (radius * 2f * PI.toFloat())) * 360f)
                .coerceIn(20f, 140f)
            val cx = w / 2f
            val cy = h / 2f
            val rect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
            paints.path.reset()
            paints.path.addArc(rect, 90f + sweep / 2f, -sweep)
            paints.outer.strokeWidth = bandPx + borderPx * 2f
            paints.inner.strokeWidth = bandPx
            drawIntoCanvas { canvas ->
                val nc = canvas.nativeCanvas
                nc.drawPath(paints.path, paints.outer)
                nc.drawPath(paints.path, paints.inner)
                val fm = paints.text.fontMetrics
                val vOffset = -(fm.ascent + fm.descent) / 2f
                nc.drawTextOnPath(msg, paints.path, 0f, vOffset, paints.text)
            }
        }
    }
}

private val OvershootEasing = Easing { t -> OvershootInterpolator(1.2f).getInterpolation(t) }
private val AccelDecelEasing = Easing { t -> AccelerateDecelerateInterpolator().getInterpolation(t) }

/**
 * 应用级 RoundToast 状态（对应原版全局的 `kx9.a(context, text)`）：
 * 任意页面调用 `LocalWqToast.current.show("…")` 即可弹出底边弧形吐司；
 * 连续触发会顶掉上一条并重新计时（原版单实例语义）。
 * 宿主由 [WearQQApp] 根部统一挂载（[WqRoundToastHost]），吐司叠加在最上层、不拦截触摸。
 */
@Stable
class WqToastState {
    var trigger by mutableIntStateOf(0)
        private set
    var text by mutableStateOf("")
        private set
    /** 当前是否有吐司在展示（由 [finish] 在退场动画结束后复位）。 */
    var showing by mutableStateOf(false)
        private set

    fun show(message: String) {
        if (message.isEmpty()) return
        text = message
        showing = true
        trigger++
    }

    internal fun finish() {
        showing = false
    }
}

/** 全局吐司入口；未挂 [WqRoundToastHost] 时是安全的空转实例（不会绘制）。 */
val LocalWqToast = staticCompositionLocalOf { WqToastState() }

@Composable
fun rememberWqToastState(): WqToastState = remember { WqToastState() }

/** 在应用根 Box 最上层挂一次；任何页面的 `LocalWqToast.current.show(msg)` 都走它。 */
@Composable
fun WqRoundToastHost(state: WqToastState) {
    // 读屏无障碍：用一个 1dp 的隐藏节点做 polite live region，吐司触发时 TalkBack 会播报文案。
    // 注意不能把全屏节点（原 Canvas 的 fillMaxSize Box）挂上语义——那会盖住整棵 UI 的
    // 无障碍树（uiautomator dump 也会变成空）。
    if (state.showing && state.text.isNotEmpty()) {
        Box(
            Modifier.size(1.dp).semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = state.text
            },
        )
    }
    WqRoundToast(trigger = state.trigger, text = state.text, onFinished = { state.finish() })
}

/** 原版 lx9 的三个 Paint 与 Path（颜色/线宽/字距逐项对齐）。 */
private class ToastPaints(density: Float) {
    val path = Path()
    val outer = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = 0x33FFFFFF
        strokeCap = Paint.Cap.ROUND
    }
    val inner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = 0xCC1A1A1A.toInt()
        strokeCap = Paint.Cap.ROUND
    }
    val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        textSize = 13f * density
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
        letterSpacing = 0.05f
    }
}
