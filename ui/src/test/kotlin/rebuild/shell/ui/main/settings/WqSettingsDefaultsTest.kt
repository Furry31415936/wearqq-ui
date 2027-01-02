package rebuild.shell.ui.main.settings

import org.junit.Assert.assertFalse
import org.junit.Test

/** 显示设置默认值：信息页副标题默认走原版单行滚动（换行开关关闭）。 */
class WqSettingsDefaultsTest {

    @Test
    fun infoSubtitleWrapDefaultsToFalse() {
        assertFalse(WqSettings().infoSubtitleWrap)
    }
}
