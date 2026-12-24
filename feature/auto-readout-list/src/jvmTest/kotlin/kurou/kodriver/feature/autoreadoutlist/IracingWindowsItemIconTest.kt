package kurou.kodriver.feature.autoreadoutlist

import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsItemIconTest {
    @Test
    fun `フラッグは旗のアイコンを返す`() {
        assertEquals(MaterialSymbols.FLAG, iracingWindowsItemIcon(IracingWindowsReadoutItemKey.Flag.Root))
    }

    @Test
    fun `車両接近は車のアイコンを返す`() {
        assertEquals(
            MaterialSymbols.DIRECTIONS_CAR,
            iracingWindowsItemIcon(IracingWindowsReadoutItemKey.VehicleApproach.Root),
        )
    }
}
