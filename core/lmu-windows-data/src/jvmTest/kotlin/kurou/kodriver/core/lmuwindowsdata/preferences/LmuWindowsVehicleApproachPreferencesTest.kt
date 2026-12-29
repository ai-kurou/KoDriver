package kurou.kodriver.core.lmuwindowsdata.preferences

import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsVehicleApproachPreferencesTest {
    @Test
    fun `デフォルト値は skipFirstLap が true で左右の文言は既定値を返す`() {
        val preferences = LmuWindowsVehicleApproachPreferences()

        assertEquals(true, preferences.skipFirstLap)
        assertEquals("カーレフト", preferences.startLeftReadoutText)
        assertEquals("カーライト", preferences.startRightReadoutText)
        assertEquals("キープライト", preferences.sustainedLeftReadoutText)
        assertEquals("キープレフト", preferences.sustainedRightReadoutText)
        assertEquals("スリーワイド", preferences.threeWideReadoutText)
    }
}
