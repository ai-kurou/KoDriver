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

    @Test
    fun `自己ベストラップはタイマーのアイコンを返す`() {
        assertEquals(MaterialSymbols.TIMER, iracingWindowsItemIcon(IracingWindowsReadoutItemKey.MyBestLap.Root))
        assertEquals(
            MaterialSymbols.LOCAL_GAS_STATION,
            iracingWindowsItemIcon(IracingWindowsReadoutItemKey.RemainingFuel.Root),
        )
        assertEquals(
            MaterialSymbols.LOCAL_GAS_STATION,
            iracingWindowsItemIcon(IracingWindowsReadoutItemKey.RemainingFuelLaps.Root),
        )
        assertEquals(
            MaterialSymbols.CAR_REPAIR,
            iracingWindowsItemIcon(IracingWindowsReadoutItemKey.EngineWarning.Root),
        )
        assertEquals(MaterialSymbols.VIBRATION, iracingWindowsItemIcon(IracingWindowsReadoutItemKey.FfbClipping.Root))
        assertEquals(MaterialSymbols.SPEED, iracingWindowsItemIcon(IracingWindowsReadoutItemKey.PitLimiter.Root))
        assertEquals(
            MaterialSymbols.REPORT,
            iracingWindowsItemIcon(IracingWindowsReadoutItemKey.IncidentPoint.Root),
        )
    }
}
