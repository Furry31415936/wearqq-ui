package rebuild.shell.ui.main.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppearanceDarkModeTest {

    @Test
    fun followSystemDisablesAndUnselectsDarkAndLight() {
        val ui = wqDarkModeUiState(null)
        assertTrue(ui.followSystem)
        assertFalse(ui.selectedDark)
        assertFalse(ui.selectedLight)
        assertFalse(ui.canChooseMode)
    }

    @Test
    fun explicitDarkAndLightSelectExactlyOne() {
        val dark = wqDarkModeUiState(true)
        assertFalse(dark.followSystem)
        assertTrue(dark.selectedDark)
        assertFalse(dark.selectedLight)
        assertTrue(dark.canChooseMode)

        val light = wqDarkModeUiState(false)
        assertFalse(light.followSystem)
        assertFalse(light.selectedDark)
        assertTrue(light.selectedLight)
        assertTrue(light.canChooseMode)
    }

    @Test
    fun turningOffFollowUsesCurrentSystemTheme() {
        assertEquals(true, wqDarkModeInitialOverride(systemDark = true))
        assertEquals(false, wqDarkModeInitialOverride(systemDark = false))
    }
}
