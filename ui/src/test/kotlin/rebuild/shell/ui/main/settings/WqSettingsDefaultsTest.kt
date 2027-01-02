package rebuild.shell.ui.main.settings

import org.junit.Assert.assertTrue
import org.junit.Test

/** 显示设置默认值：副标题滚动默认开启（所有行副标题默认单行横向滚动）。 */
class WqSettingsDefaultsTest {

    @Test
    fun subtitleScrollDefaultsToTrue() {
        assertTrue(WqSettings().subtitleScroll)
    }
}
