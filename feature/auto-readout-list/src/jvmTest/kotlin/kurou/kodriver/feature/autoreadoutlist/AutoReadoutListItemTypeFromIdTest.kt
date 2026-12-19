package kurou.kodriver.feature.autoreadoutlist

import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AutoReadoutListItemTypeFromIdTest {
    init {
        registerAllReadoutItemKeys()
    }

    @Test
    fun `lmu_windows の各キーは対応する LmuWindows の項目を返す`() {
        mapOf(
            LmuWindowsReadoutItemKey.VehicleApproach.Root to LmuWindowsAutoReadoutListItemType.VehicleApproach,
            LmuWindowsReadoutItemKey.Flag.Root to LmuWindowsAutoReadoutListItemType.Flag,
            LmuWindowsReadoutItemKey.VehicleDamage.Root to LmuWindowsAutoReadoutListItemType.VehicleDamage,
            LmuWindowsReadoutItemKey.MyBestLap.Root to LmuWindowsAutoReadoutListItemType.MyBestLap,
            LmuWindowsReadoutItemKey.TyreTemperature.Root to LmuWindowsAutoReadoutListItemType.TyreTemperature,
            LmuWindowsReadoutItemKey.BrakeWear.Root to LmuWindowsAutoReadoutListItemType.BrakeWear,
            LmuWindowsReadoutItemKey.BrakeTemperature.Root to LmuWindowsAutoReadoutListItemType.BrakeTemperature,
            LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to
                LmuWindowsAutoReadoutListItemType.RemainingVirtualEnergy,
            LmuWindowsReadoutItemKey.RemainingFuel.Root to LmuWindowsAutoReadoutListItemType.RemainingFuel,
            LmuWindowsReadoutItemKey.TyreWear.Root to LmuWindowsAutoReadoutListItemType.TyreWear,
            LmuWindowsReadoutItemKey.PitTiming.Root to LmuWindowsAutoReadoutListItemType.PitTiming,
        ).forEach { (key, expected) ->
            assertEquals(expected, AutoReadoutListItemType.fromId(Simulator.LmuWindows, key))
        }
    }

    @Test
    fun `gt7_ps5 の各キーは対応する Gt7Ps5 の項目を返す`() {
        mapOf(
            Gt7Ps5ReadoutItemKey.MyBestLap.Root to Gt7Ps5AutoReadoutListItemType.MyBestLap,
            Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root to Gt7Ps5AutoReadoutListItemType.RemainingFuelLaps,
            Gt7Ps5ReadoutItemKey.RemainingFuel.Root to Gt7Ps5AutoReadoutListItemType.RemainingFuel,
            Gt7Ps5ReadoutItemKey.TyreTemperature.Root to Gt7Ps5AutoReadoutListItemType.TyreTemperature,
        ).forEach { (key, expected) ->
            assertEquals(expected, AutoReadoutListItemType.fromId(Simulator.Gt7Ps5, key))
        }
    }

    @Test
    fun `lmu_windows のFFBクリッピングは詳細画面の追加までは項目種別を返さない`() {
        assertNull(AutoReadoutListItemType.fromId(Simulator.LmuWindows, LmuWindowsReadoutItemKey.FfbClipping.Root))
    }

    @Test
    fun `シミュレーターに属さないキーは null を返す`() {
        assertNull(AutoReadoutListItemType.fromId(Simulator.LmuWindows, Gt7Ps5ReadoutItemKey.MyBestLap.Root))
        assertNull(AutoReadoutListItemType.fromId(Simulator.LmuWindows, Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root))
        assertNull(AutoReadoutListItemType.fromId(Simulator.Gt7Ps5, LmuWindowsReadoutItemKey.Flag.Root))
    }

    @Test
    fun `lmu_windows のデフォルト並び順はlistPaneのトップレベル項目のみを含む`() {
        assertEquals(
            listOf(
                LmuWindowsReadoutItemKey.Flag.Root,
                LmuWindowsReadoutItemKey.VehicleApproach.Root,
                LmuWindowsReadoutItemKey.PitTiming.Root,
                LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                LmuWindowsReadoutItemKey.RemainingFuel.Root,
                LmuWindowsReadoutItemKey.TyreWear.Root,
                LmuWindowsReadoutItemKey.TyreTemperature.Root,
                LmuWindowsReadoutItemKey.BrakeTemperature.Root,
                LmuWindowsReadoutItemKey.BrakeWear.Root,
                LmuWindowsReadoutItemKey.VehicleDamage.Root,
                LmuWindowsReadoutItemKey.MyBestLap.Root,
                LmuWindowsReadoutItemKey.FfbClipping.Root,
            ),
            AutoReadoutListItemType.defaultOrder(Simulator.LmuWindows),
        )
    }

    @Test
    fun `gt7_ps5 のデフォルト並び順は2番目に燃料残量を含む`() {
        assertEquals(
            listOf(
                Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                Gt7Ps5ReadoutItemKey.RemainingFuel.Root,
                Gt7Ps5ReadoutItemKey.TyreTemperature.Root,
                Gt7Ps5ReadoutItemKey.MyBestLap.Root,
            ),
            AutoReadoutListItemType.defaultOrder(Simulator.Gt7Ps5),
        )
    }
}
