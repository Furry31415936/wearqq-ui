package rebuild.shell.ui.main.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import rebuild.shell.ui.main.model.WqSticker

/**
 * 动态表情渲染（1.8.2 正常播放的根因对应的正确做法）：
 *
 * 必须走 Coil 3 的 [AsyncImage] / AsyncImagePainter —— 它在图片状态切换时调用 painter 的
 * RememberObserver 钩子（onRemembered/onForgotten），进而由 Coil 的 DrawablePainter 给
 * AnimatedImageDrawable 设置 callback、setVisible(true, true) 并 start()；这样 AID 的
 * invalidateSelf() 才会被转发成 Compose 状态变更并逐帧重绘。
 * （1.8.5 聊天图片改成手搓 painter + Modifier.painter，跳过了这一步，所以停在首帧。）
 *
 * 图片来自 APK assets 的 stickers 目录（GIF 文件），不引用任何资源 ID（整合包资源红线）。
 */
@Composable
fun WqAnimatedSticker(
    sticker: WqSticker,
    modifier: Modifier = Modifier,
    contentDescription: String? = sticker.description,
) {
    AsyncImage(
        model = "file:///android_asset/${sticker.asset}",
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}
