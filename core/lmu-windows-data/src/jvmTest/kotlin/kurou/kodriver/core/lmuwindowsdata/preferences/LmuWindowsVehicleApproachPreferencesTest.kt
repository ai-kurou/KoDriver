package kurou.kodriver.core.lmuwindowsdata.preferences

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class LmuWindowsVehicleApproachPreferencesTest {
    @Test
    fun `デフォルト値は skipFirstLap が true で左右の文言は既定値を返す`() {
        val preferences = LmuWindowsVehicleApproachPreferences()

        assertEquals(true, preferences.skipFirstLap)
        assertEquals("カーレフト", preferences.startLeftReadoutText)
        assertEquals("カーライト", preferences.startRightReadoutText)
        assertEquals("キープライト", preferences.sustainedLeftReadoutText)
        assertEquals("キープレフト", preferences.sustainedRightReadoutText)
    }

    @Test
    fun `copy で skipFirstLap を変更できる`() {
        val original = LmuWindowsVehicleApproachPreferences(skipFirstLap = false)
        val updated = original.copy(skipFirstLap = true)

        assertEquals(true, updated.skipFirstLap)
        assertEquals(false, original.skipFirstLap)
    }

    @Test
    fun `同じ値を持つインスタンスだけが等しい`() {
        assertEquals(
            LmuWindowsVehicleApproachPreferences(skipFirstLap = true),
            LmuWindowsVehicleApproachPreferences(skipFirstLap = true),
        )
        assertNotEquals(
            LmuWindowsVehicleApproachPreferences(skipFirstLap = false),
            LmuWindowsVehicleApproachPreferences(skipFirstLap = true),
        )
    }
}
