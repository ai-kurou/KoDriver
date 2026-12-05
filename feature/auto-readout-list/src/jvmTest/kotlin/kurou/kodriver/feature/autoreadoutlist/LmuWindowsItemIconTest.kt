package kurou.kodriver.feature.autoreadoutlist

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Straighten
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsItemIconTest {
    @Test
    fun `項目ごとに対応するアイコンを返す`() {
        mapOf(
            LmuWindowsReadoutItemKey.ClassCarGap.Root to Icons.Filled.Straighten,
            LmuWindowsReadoutItemKey.VehicleApproach.Root to Icons.Filled.DirectionsCar,
            LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to Icons.Filled.Bolt,
            LmuWindowsReadoutItemKey.RemainingFuel.Root to Icons.Filled.LocalGasStation,
            LmuWindowsReadoutItemKey.BrakeWear.Root to Icons.Filled.Album,
        ).forEach { (key, icon) ->
            assertEquals(icon, lmuWindowsItemIcon(key), "$key")
        }
    }
}
