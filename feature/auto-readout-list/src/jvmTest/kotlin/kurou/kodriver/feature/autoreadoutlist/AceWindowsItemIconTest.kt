package kurou.kodriver.feature.autoreadoutlist

import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class AceWindowsItemIconTest {
    @Test
    fun `項目ごとのアイコンを返す`() {
        listOf(
            AceWindowsReadoutItemKey.CarGap.Root to MaterialSymbols.STRAIGHTEN,
            AceWindowsReadoutItemKey.BrakeTemperature.Root to MaterialSymbols.DEVICE_THERMOSTAT,
            AceWindowsReadoutItemKey.VehicleApproach.Root to MaterialSymbols.DIRECTIONS_CAR,
            AceWindowsReadoutItemKey.FfbClipping.Root to MaterialSymbols.VIBRATION,
        ).forEach { (key, icon) ->
            assertEquals(icon, aceWindowsItemIcon(key), "項目=$key")
        }
    }
}
