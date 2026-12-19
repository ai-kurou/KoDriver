package kurou.kodriver.domain.model

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsReadoutItemKeyTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerLmuWindowsReadoutItemKeys()
    }

    @Test
    fun `LMU keys retain legacy order and every key round trips`() {
        assertEquals(35, LMU_WINDOWS_READOUT_ITEM_KEYS.size)
        val fuel = LmuWindowsReadoutItemKey.PitTiming.Fuel
        assertEquals("lmu_windows_auto_pit_timing_fuel", fuel.value)
        assertEquals(
            false,
            ReadoutItemKey.topLevelEntriesOf(Simulator.LmuWindows).map { it.value }.contains(fuel.value),
        )
        val laps = LmuWindowsReadoutItemKey.RemainingFuel.Laps
        assertEquals("lmu_windows_auto_remaining_fuel_laps", laps.value)
        val topLevelValues = ReadoutItemKey.topLevelEntriesOf(Simulator.LmuWindows).map { it.value }
        assertEquals(false, topLevelValues.contains(laps.value))
        assertEquals("lmu_windows_auto_class_car_gap", LmuWindowsReadoutItemKey.ClassCarGap.Root.value)
        assertEquals(false, topLevelValues.contains(LmuWindowsReadoutItemKey.ClassCarGap.Root.value))
        assertEquals(LmuWindowsReadoutItemKey.VehicleApproach.Root, LMU_WINDOWS_READOUT_ITEM_KEYS.first())
        assertEquals(
            listOf(
                LmuWindowsReadoutItemKey.MyBestLap.DetailEnabled,
                LmuWindowsReadoutItemKey.FfbClipping.Root,
                LmuWindowsReadoutItemKey.FfbClipping.DetailEnabled,
                LmuWindowsReadoutItemKey.ClassCarGap.Root,
            ),
            LMU_WINDOWS_READOUT_ITEM_KEYS.takeLast(4),
        )
        assertEquals(
            LMU_WINDOWS_READOUT_ITEM_KEYS.filterIsInstance<ReadoutItemKey.TopLevel>(),
            ReadoutItemKey.topLevelEntriesOf(Simulator.LmuWindows),
        )
        LMU_WINDOWS_READOUT_ITEM_KEYS.forEach { key -> assertEquals(key, ReadoutItemKey.fromValue(key.value)) }
    }

    @Test
    fun `LMU TopLevel keys keep their default values and order`() {
        // 自動読み上げ・開始音・キュー（null は非対応）の順。
        assertEquals(
            mapOf<ReadoutItemKey.TopLevel, Triple<Boolean, Boolean, Boolean?>>(
                LmuWindowsReadoutItemKey.Flag.Root to Triple(true, true, false),
                LmuWindowsReadoutItemKey.VehicleApproach.Root to Triple(true, false, null),
                LmuWindowsReadoutItemKey.PitTiming.Root to Triple(true, true, true),
                LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to Triple(false, true, true),
                LmuWindowsReadoutItemKey.RemainingFuel.Root to Triple(false, true, true),
                LmuWindowsReadoutItemKey.TyreWear.Root to Triple(false, true, true),
                LmuWindowsReadoutItemKey.TyreTemperature.Root to Triple(false, true, true),
                LmuWindowsReadoutItemKey.BrakeTemperature.Root to Triple(false, true, true),
                LmuWindowsReadoutItemKey.BrakeWear.Root to Triple(false, true, true),
                LmuWindowsReadoutItemKey.VehicleDamage.Root to Triple(false, true, false),
                LmuWindowsReadoutItemKey.MyBestLap.Root to Triple(false, true, false),
                LmuWindowsReadoutItemKey.FfbClipping.Root to Triple(false, false, false),
            ),
            LMU_WINDOWS_READOUT_ITEM_KEYS.filterIsInstance<ReadoutItemKey.TopLevel>().associateWith { key ->
                Triple(key.autoReadoutEnabledDefault, key.startSoundEnabledDefault, key.queueEnabledDefault)
            },
        )
        assertEquals(Simulator.LmuWindows, lmuWindowsReadoutSpec.simulator)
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
            lmuWindowsReadoutSpec.defaultAutoReadoutOrder,
        )
        assertEquals(LMU_WINDOWS_READOUT_ITEM_KEYS, ReadoutItemKeyRegistry.specOf(Simulator.LmuWindows).keys)
    }
}
