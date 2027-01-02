package rebuild.shell.ui.main.components

import org.junit.Assert.assertEquals
import org.junit.Test

/** 原版 `r7a` 默认水平内容边距 = 屏宽 5.2%（主界面四页 / 聊天 / 设置 / 存储统一）。 */
class LayoutPaddingTest {
    @Test
    fun originalHorizontalPaddingIsFivePointTwoPercentOfScreenWidth() {
        assertEquals(11.856f, wqScreenHorizontalPaddingDp(228), 0.0001f)
        assertEquals(12.116f, wqScreenHorizontalPaddingDp(233), 0.0001f)
        assertEquals(0f, wqScreenHorizontalPaddingDp(0), 0.0001f)
    }
}
