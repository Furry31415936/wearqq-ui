package rebuild.shell.ui.main.voice

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/** 「按住录音」手势句柄：由 [rememberWqVoiceHold] 创建；press/release 由按钮手势调用。 */
@Stable
class WqVoiceHoldHandle {
    var holding by mutableStateOf(false)
        internal set

    internal var pressCallback: () -> Unit = {}
    internal var releaseCallback: (Boolean) -> Unit = {}

    fun press() = pressCallback()

    fun release(inside: Boolean) = releaseCallback(inside)
}

/**
 * 按住录音（原版 g8d / y7d）的共享实现：聊天底栏与发消息页的录音键共用。
 *
 * - 按下：已有 RECORD_AUDIO 权限 → 开始录音；否则请求权限（结果回调里：仍按住 → 开始录音；
 *   已松手 → 提示「录音权限已开启，请再次按住语音按钮」；拒绝 → 「需要录音权限才能发送语音」）。
 * - 松手（inside=true）：<800ms → 丢弃 + 「录音时间太短」；否则停止 → Ready 并回调 [onCapture]。
 * - 滑出取消（inside=false）：丢弃 + 回调 [onCancel]（原版之外的用户体验增强）。
 * - 2 分钟自动停止时仍按住：自动交付 capture（[onCapture]）。
 */
@Composable
fun rememberWqVoiceHold(
    controller: WqVoiceRecorderController,
    onCapture: (WqVoiceCapture) -> Unit,
    onTooShort: () -> Unit,
    onCancel: () -> Unit,
    onPermissionGranted: () -> Unit,
    onPermissionDenied: () -> Unit,
    onError: (String) -> Unit = {},
): WqVoiceHoldHandle {
    val context = LocalContext.current
    val handle = remember { WqVoiceHoldHandle() }
    val captureCb by rememberUpdatedState(onCapture)
    val tooShortCb by rememberUpdatedState(onTooShort)
    val cancelCb by rememberUpdatedState(onCancel)
    val grantedCb by rememberUpdatedState(onPermissionGranted)
    val deniedCb by rememberUpdatedState(onPermissionDenied)
    val errorCb by rememberUpdatedState(onError)

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted && handle.holding) {
            if (controller.state.phase != WqVoicePhase.Recording) controller.startRecording()
        } else if (granted) {
            grantedCb()
        } else {
            deniedCb()
        }
    }

    handle.pressCallback = {
        handle.holding = true
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            controller.startRecording()
        } else {
            launcher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    handle.releaseCallback = release@{ inside ->
        val wasHolding = handle.holding
        handle.holding = false
        val s = controller.state
        // 自动停止（2 分钟上限）发生在仍按住期间：在这里补交付，避免与 LaunchedEffect 竞态丢失。
        if (wasHolding && s.phase == WqVoicePhase.Ready) {
            s.capture?.let { captureCb(it) }
            return@release
        }
        if (wasHolding && s.phase == WqVoicePhase.Error) {
            errorCb(s.errorMessage ?: "停止录音失败")
            return@release
        }
        if (s.phase != WqVoicePhase.Recording) return@release // 权限弹窗抢走手势等：不提示取消
        if (!inside) {
            controller.cancelRecording()
            cancelCb()
            return@release
        }
        val elapsed = controller.state.elapsedMillis
        if (voiceTooShort(elapsed)) {
            controller.cancelRecording()
            tooShortCb()
            return@release
        }
        controller.stopRecording()
        val after = controller.state
        when (after.phase) {
            WqVoicePhase.Ready -> after.capture?.let { captureCb(it) }
            WqVoicePhase.Error -> errorCb(after.errorMessage ?: "停止录音失败")
            else -> {}
        }
    }

    // 自动停止发生在仍按住时（不在 release 回调里）：交付结果并结束按住态。
    LaunchedEffect(handle.holding, controller.state.phase) {
        if (!handle.holding) return@LaunchedEffect
        val s = controller.state
        when (s.phase) {
            WqVoicePhase.Ready -> {
                handle.holding = false
                s.capture?.let { captureCb(it) }
            }
            WqVoicePhase.Error -> {
                handle.holding = false
                errorCb(s.errorMessage ?: "停止录音失败")
            }
            else -> {}
        }
    }

    return handle
}
