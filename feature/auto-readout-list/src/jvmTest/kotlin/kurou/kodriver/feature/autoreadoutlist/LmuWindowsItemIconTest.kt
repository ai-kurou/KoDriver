package kurou.kodriver.feature.autoreadoutlist

import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsItemIconTest {
    @Test
    fun `項目ごとに対応するアイコンを返す`() {
        mapOf(
            LmuWindowsReadoutItemKey.ClassCarGap.Root to MaterialSymbols.STRAIGHTEN,
            LmuWindowsReadoutItemKey.VehicleApproach.Root to MaterialSymbols.DIRECTIONS_CAR,
            LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to MaterialSymbols.BOLT,
            LmuWindowsReadoutItemKey.RemainingFuel.Root to MaterialSymbols.LOCAL_GAS_STATION,
            LmuWindowsReadoutItemKey.BrakeWear.Root to MaterialSymbols.ALBUM,
            LmuWindowsReadoutItemKey.FfbClipping.Root to MaterialSymbols.VIBRATION,
        ).forEach { (key, icon) ->
            assertEquals(icon, lmuWindowsItemIcon(key), "$key")
        }
    }
}
