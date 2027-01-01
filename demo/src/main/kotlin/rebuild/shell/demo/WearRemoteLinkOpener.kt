package rebuild.shell.demo

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.wear.remote.interactions.RemoteActivityHelper
import rebuild.shell.ui.main.components.WqLinkOpener
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * 把链接发到已配对手机（官方 Wear Remote Interactions）。
 *
 * startRemoteActivity 成功 = Intent 已发送到手机；Future 失败/无配对设备 = false。
 * 回调始终切回主线程，供 AboutScreen 显示官方 Success/Failure 全屏确认动画。
 */
class WearRemoteLinkOpener(context: Context) : WqLinkOpener {
    private val appContext = context.applicationContext
    private val executor = Executors.newSingleThreadExecutor()
    private val helper = RemoteActivityHelper(appContext, executor)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun openOnPhone(url: String, onResult: (Boolean) -> Unit) {
        scope.launch {
            // 没有配对设备时直接失败，避免用户盯着不动的界面等底层 30s 超时。
            val status = withTimeoutOrNull(1500) { helper.availabilityStatus.first() }
            Log.d(TAG, "availability=$status")
            if (status == RemoteActivityHelper.STATUS_UNAVAILABLE ||
                status == RemoteActivityHelper.STATUS_TEMPORARILY_UNAVAILABLE
            ) {
                onResult(false)
                return@launch
            }
            startRemote(url, onResult)
        }
    }

    private fun startRemote(url: String, onResult: (Boolean) -> Unit) {
        val main = ContextCompat.getMainExecutor(appContext)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .addCategory(Intent.CATEGORY_BROWSABLE)
        try {
            val future = helper.startRemoteActivity(intent, null)
            future.addListener({
                val ok = runCatching {
                    future.get()
                    true
                }.getOrElse { t ->
                    Log.w(TAG, "remote link failed", t)
                    false
                }
                main.execute { onResult(ok) }
            }, executor)
        } catch (t: Throwable) {
            Log.w(TAG, "remote link rejected", t)
            main.execute { onResult(false) }
        }
    }

    private companion object {
        const val TAG = "WearRemoteLink"
    }
}
