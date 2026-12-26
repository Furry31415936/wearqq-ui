package rebuild.shell.ui.login

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.wear.compose.material3.MaterialTheme as WearMaterialTheme
import kotlinx.coroutines.delay
import rebuild.shell.ui.theme.WearQQLoginTheme
import rebuild.shell.ui.main.settings.LocalWqSettings

/**
 * 原版「首次启动 → 登录前」流程的复刻宿主。
 *
 * 状态机：PreLoginPage 7 态（Welcome→StutterNotice→ScreenFit→Privacy→NonCommercial→Disclaimer→Qr）。
 * 与原版一致：状态用 remember（进程内，不持久化）→ 每次启动从 Welcome 开始；shape 初始 Auto。
 * 倒计时：卡顿声明 5s、免责声明 10s（原版 ph8 状态；同一进程内回退再进不重置）。
 * 过渡：原版 LoginPageTransition（AnimatedContent，按 ordinal 方向 slide + fade + scale 0.96/0.98）。
 */
@Composable
fun LoginFlowScreen(onEnterMain: () -> Unit = {}) {
    var page by remember { mutableStateOf(PreLoginPage.Welcome) }
    var shape by remember { mutableStateOf(ScreenShape.Auto) }
    val remaining = remember {
        mutableStateMapOf(
            PreLoginPage.StutterNotice to LoginFlowTexts.STUTTER_SECONDS,
            PreLoginPage.Disclaimer to LoginFlowTexts.DISCLAIMER_SECONDS,
        )
    }

    LaunchedEffect(page) {
        val total = remaining[page] ?: 0
        if (total > 0) {
            for (v in total downTo 1) {
                delay(1000)
                remaining[page] = v - 1
            }
        }
    }

    val blockBack = LocalWqSettings.current.settings.blockBackButton
    BackHandler(enabled = page != PreLoginPage.Welcome && !blockBack) {
        page.backTarget()?.let { page = it }
    }

    WearQQLoginTheme {
        val motion = WearMaterialTheme.motionScheme
        Box(Modifier.fillMaxSize().background(WearMaterialTheme.colorScheme.background)) {
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                val i = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                // 新版：Wear M3 Expressive MotionScheme 的 spring specs（不再用 tween）
                val spInt = motion.defaultSpatialSpec<androidx.compose.ui.unit.IntOffset>()
                val spFlt = motion.defaultSpatialSpec<Float>()
                val efFlt = motion.defaultEffectsSpec<Float>()
                (slideInHorizontally(spInt) { it * i / 5 } + fadeIn(efFlt) + scaleIn(spFlt, initialScale = 0.96f)) togetherWith
                    (slideOutHorizontally(spInt) { -it * i / 6 } + fadeOut(efFlt) + scaleOut(spFlt, targetScale = 0.98f))
            },
            label = "LoginPageTransition",
        ) { p ->
            when (p) {
                PreLoginPage.Welcome -> WelcomePage(onNext = { page = PreLoginPage.StutterNotice })
                PreLoginPage.StutterNotice -> LongTextPage(
                    title = LoginFlowTexts.STUTTER_TITLE,
                    body = LoginFlowTexts.STUTTER_BODY,
                    actionLabel = LoginFlowTexts.ACTION_NEXT,
                    countdown = remaining[p] ?: 0,
                    onNext = { page = PreLoginPage.ScreenFit },
                )
                PreLoginPage.ScreenFit -> ScreenFitPage(
                    selected = shape,
                    onSelect = { shape = it },
                    onNext = { page = PreLoginPage.Privacy },
                )
                PreLoginPage.Privacy -> LongTextPage(
                    title = LoginFlowTexts.PRIVACY_TITLE,
                    body = LoginFlowTexts.PRIVACY_BODY,
                    actionLabel = LoginFlowTexts.ACTION_ACK,
                    countdown = 0,
                    onNext = { page = PreLoginPage.NonCommercial },
                )
                PreLoginPage.NonCommercial -> RawStatementPage(
                    title = LoginFlowTexts.NON_COMMERCIAL_TITLE,
                    rawName = LoginFlowTexts.NON_COMMERCIAL_RAW,
                    countdown = 0,
                    onNext = { page = PreLoginPage.Disclaimer },
                )
                PreLoginPage.Disclaimer -> RawStatementPage(
                    title = LoginFlowTexts.DISCLAIMER_TITLE,
                    rawName = LoginFlowTexts.DISCLAIMER_RAW,
                    countdown = remaining[p] ?: 0,
                    onNext = { page = PreLoginPage.Qr },
                )
                PreLoginPage.Qr -> QrPlaceholderPage(onEnterMain = onEnterMain)
            }
        }
        }
    }
}
