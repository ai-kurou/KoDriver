package kurou.kodriver.feature.autoreadoutlist

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Straighten
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class AceWindowsItemIconTest {
    @Test
    fun `項目ごとのアイコンを返す`() {
        listOf(
            AceWindowsReadoutItemKey.CarGap.Root to Icons.Filled.Straighten,
            AceWindowsReadoutItemKey.BrakeTemperature.Root to Icons.Filled.DeviceThermostat,
            AceWindowsReadoutItemKey.VehicleApproach.Root to Icons.Filled.DirectionsCar,
        ).forEach { (key, icon) ->
            assertEquals(icon, aceWindowsItemIcon(key), "項目=$key")
        }
    }
}
