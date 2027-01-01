package rebuild.shell.ui.main

import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test
import rebuild.shell.ui.main.model.WqFavorite
import rebuild.shell.ui.main.model.WqFavoriteType

/** 我的收藏纯逻辑：类型标签 / 时间格式 / 元信息行 / 卡片标题行。 */
class FavoritesTest {

    private val shanghai = ZoneId.of("Asia/Shanghai")
    private val utc = ZoneId.of("UTC")

    // 2026-12-30 21:10 北京时间 = 2026-12-30 13:10 UTC
    private val millis = 1_798_636_200_000L

    private fun fav(
        summary: String = "",
        source: String = "QQ空间",
        collected: Long = millis,
        starred: Boolean = false,
        type: WqFavoriteType = WqFavoriteType.Gallery,
    ) = WqFavorite(
        id = "f",
        type = type,
        title = "标题",
        summary = summary,
        source = source,
        collectedAtMillis = collected,
        starred = starred,
    )

    @Test
    fun typeLabelAndCardTitleLine() {
        assertEquals("图片", favoriteTypeLabel(fav(type = WqFavoriteType.Gallery)))
        assertEquals("链接", favoriteTypeLabel(fav(type = WqFavoriteType.Link)))
        assertEquals("图片", favoriteCardTitleLine(fav(starred = false)))
        assertEquals("文字 · 星标", favoriteCardTitleLine(fav(type = WqFavoriteType.Text, starred = true)))
    }

    @Test
    fun formatFavoriteTimeUsesMmDdHhMmInGivenZone() {
        assertEquals("12-30 21:10", formatFavoriteTime(millis, shanghai))
        assertEquals("12-30 13:10", formatFavoriteTime(millis, utc))
    }

    @Test
    fun metaLineSkipsBlankParts() {
        assertEquals("来自 QQ空间 · 收藏于 12-30 21:10 · 星标收藏", favoriteMetaLine(fav(starred = true), shanghai))
        assertEquals("来自 聊天 · 收藏于 12-30 21:10", favoriteMetaLine(fav(source = "聊天"), shanghai))
        assertEquals("收藏于 12-30 21:10", favoriteMetaLine(fav(source = ""), shanghai))
        assertEquals("星标收藏", favoriteMetaLine(fav(source = "", collected = 0L, starred = true), shanghai))
        assertEquals("", favoriteMetaLine(fav(source = "", collected = 0L), shanghai))
    }
}
