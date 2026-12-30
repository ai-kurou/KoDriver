package kurou.kodriver.feature.autoreadoutlist

import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AutoReadoutListItemTypeTest {
    init {
        registerAllReadoutItemKeys()
    }

    @Test
    fun `アイテムは自分のシミュレーターにだけbelongsToがtrueを返す`() {
        assertTrue(LmuWindowsAutoReadoutListItemType.Flag.belongsTo(Simulator.LmuWindows))
        assertFalse(LmuWindowsAutoReadoutListItemType.Flag.belongsTo(Simulator.Gt7Ps5))
        assertTrue(Gt7Ps5AutoReadoutListItemType.MyBestLap.belongsTo(Simulator.Gt7Ps5))
        assertTrue(AceWindowsAutoReadoutListItemType.Flag.belongsTo(Simulator.AceWindows))
        assertFalse(AceWindowsAutoReadoutListItemType.Flag.belongsTo(Simulator.LmuWindows))
    }

    @Test
    fun `読み上げ項目が未実装のACRはfromIdがnullを返す`() {
        assertNull(AutoReadoutListItemType.fromId(Simulator.AcrWindows, LmuWindowsReadoutItemKey.Flag.Root))
    }

    @Test
    fun `iRacingはルートのキーだけが項目種別になる`() {
        assertEquals(
            IracingWindowsAutoReadoutListItemType.Flag,
            AutoReadoutListItemType.fromId(Simulator.IracingWindows, IracingWindowsReadoutItemKey.Flag.Root),
        )
        assertNull(AutoReadoutListItemType.fromId(Simulator.IracingWindows, IracingWindowsReadoutItemKey.Flag.BlueFlag))
        assertEquals(
            IracingWindowsAutoReadoutListItemType.VehicleApproach,
            AutoReadoutListItemType.fromId(
                Simulator.IracingWindows,
                IracingWindowsReadoutItemKey.VehicleApproach.Root,
            ),
        )
        assertEquals(
            IracingWindowsAutoReadoutListItemType.MyBestLap,
            AutoReadoutListItemType.fromId(Simulator.IracingWindows, IracingWindowsReadoutItemKey.MyBestLap.Root),
        )
        assertEquals(
            IracingWindowsAutoReadoutListItemType.RemainingFuel,
            AutoReadoutListItemType.fromId(Simulator.IracingWindows, IracingWindowsReadoutItemKey.RemainingFuel.Root),
        )
        assertEquals(
            IracingWindowsAutoReadoutListItemType.RemainingFuelLaps,
            AutoReadoutListItemType.fromId(
                Simulator.IracingWindows,
                IracingWindowsReadoutItemKey.RemainingFuelLaps.Root,
            ),
        )
        assertEquals(
            IracingWindowsAutoReadoutListItemType.EngineWarning,
            AutoReadoutListItemType.fromId(Simulator.IracingWindows, IracingWindowsReadoutItemKey.EngineWarning.Root),
        )
        assertEquals(
            IracingWindowsAutoReadoutListItemType.IncidentPoint,
            AutoReadoutListItemType.fromId(Simulator.IracingWindows, IracingWindowsReadoutItemKey.IncidentPoint.Root),
        )
        assertEquals(
            IracingWindowsAutoReadoutListItemType.FfbClipping,
            AutoReadoutListItemType.fromId(Simulator.IracingWindows, IracingWindowsReadoutItemKey.FfbClipping.Root),
        )
        assertEquals(
            IracingWindowsAutoReadoutListItemType.PitLimiter,
            AutoReadoutListItemType.fromId(Simulator.IracingWindows, IracingWindowsReadoutItemKey.PitLimiter.Root),
        )
        assertEquals(
            IracingWindowsAutoReadoutListItemType.PitLimiter,
            AutoReadoutListItemType.fromId(Simulator.IracingWindows, IracingWindowsReadoutItemKey.PitLimiter.Root),
        )
        assertNull(AutoReadoutListItemType.fromId(Simulator.IracingWindows, LmuWindowsReadoutItemKey.Flag.Root))
        assertTrue(IracingWindowsAutoReadoutListItemType.Flag.belongsTo(Simulator.IracingWindows))
    }
}
