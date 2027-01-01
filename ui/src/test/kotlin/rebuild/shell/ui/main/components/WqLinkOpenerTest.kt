package rebuild.shell.ui.main.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test

class WqLinkOpenerTest {

    @Test
    fun noopOpenerReportsFailure() {
        var result: Boolean? = null
        NoopLinkOpener.openOnPhone("https://github.com/Furry31415936/wearqq-ui") {
            result = it
        }
        assertNotNull(result)
        assertFalse(result!!)
    }
}
