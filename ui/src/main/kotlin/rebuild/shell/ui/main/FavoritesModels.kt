package rebuild.shell.ui.main

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import rebuild.shell.ui.main.model.WqFavorite

/** 我的收藏（原版 fm7）纯逻辑：类型标签 / 时间格式 / 元信息行；便于 JVM 单测。 */

val FAVORITE_TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("MM-dd HH:mm")

fun favoriteTypeLabel(favorite: WqFavorite): String = favorite.type.label

/** 卡片标题行左侧：类型（+「 · 星标」）。 */
fun favoriteCardTitleLine(favorite: WqFavorite): String =
    favorite.type.label + if (favorite.starred) " · 星标" else ""

/** 收藏时间（原版 fm7.f5370a：MM-dd HH:mm）。 */
fun formatFavoriteTime(millis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
    FAVORITE_TIME_FORMATTER.format(Instant.ofEpochMilli(millis).atZone(zone))

/** 详情元信息行：来自 source · 收藏于 时间 · 星标收藏（空项跳过）。 */
fun favoriteMetaLine(favorite: WqFavorite, zone: ZoneId = ZoneId.systemDefault()): String {
    val parts = buildList {
        if (favorite.source.isNotBlank()) add("来自 ${favorite.source}")
        if (favorite.collectedAtMillis > 0) add("收藏于 ${formatFavoriteTime(favorite.collectedAtMillis, zone)}")
        if (favorite.starred) add("星标收藏")
    }
    return parts.joinToString(" · ")
}
