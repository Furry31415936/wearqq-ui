package rebuild.shell.ui.main.components

import org.junit.Assert.assertEquals
import org.junit.Test

/** 全局「副标题滚动」开关映射：默认开启走滚动，关闭走换行。 */
class WqSubtitleModeTest {

    @Test
    fun scrollEnabledMapsToScrollAndDisabledMapsToWrap() {
        assertEquals(WqSubtitleMode.Scroll, wqSubtitleMode(true))
        assertEquals(WqSubtitleMode.Wrap, wqSubtitleMode(false))
    }
}
