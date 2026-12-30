package kurou.kodriver.domain.model

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsReadoutItemKeyTest {
    @Test
    fun `車両接近のキーは永続化する値と既定値を持つ`() {
        assertEquals(
            listOf(
                "iracing_windows_auto_vehicle_approach",
                "iracing_windows_auto_vehicle_approach_start_readout",
                "iracing_windows_auto_vehicle_approach_sustained",
            ),
            listOf(
                IracingWindowsReadoutItemKey.VehicleApproach.Root,
                IracingWindowsReadoutItemKey.VehicleApproach.StartReadout,
                IracingWindowsReadoutItemKey.VehicleApproach.Sustained,
            ).map { it.value },
        )
        assertEquals("iracing_windows_auto_engine_warning", IracingWindowsReadoutItemKey.EngineWarning.Root.value)
        assertEquals(Simulator.IracingWindows, iracingWindowsReadoutSpec.simulator)
        val expectedOrder =
            listOf<ReadoutItemKey>(
                IracingWindowsReadoutItemKey.Flag.Root,
                IracingWindowsReadoutItemKey.VehicleApproach.Root,
                IracingWindowsReadoutItemKey.IncidentPoint.Root,
                IracingWindowsReadoutItemKey.EngineWarning.Root,
                IracingWindowsReadoutItemKey.RemainingFuel.Root,
                IracingWindowsReadoutItemKey.RemainingFuelLaps.Root,
                IracingWindowsReadoutItemKey.MyBestLap.Root,
                IracingWindowsReadoutItemKey.FfbClipping.Root,
                IracingWindowsReadoutItemKey.PitLimiter.Root,
            )
        assertEquals(expectedOrder, iracingWindowsReadoutSpec.defaultAutoReadoutOrder)
        assertEquals(IRACING_WINDOWS_READOUT_ITEM_KEYS, ReadoutItemKeyRegistry.specOf(Simulator.IracingWindows).keys)
        assertEquals(
            IracingWindowsReadoutItemKey.Flag.Root,
            ReadoutItemKey.fromValue("iracing_windows_auto_flag"),
        )
    }

    @Test
    fun `TopLevelのキーは自動読み上げと開始音とキューの既定値を持つ`() {
        // 自動読み上げ・開始音・キュー（非対応は null）の順。
        assertEquals(
            Triple(true, false, null),
            IracingWindowsReadoutItemKey.VehicleApproach.Root.let {
                Triple(it.autoReadoutEnabledDefault, it.startSoundEnabledDefault, it.queueEnabledDefault)
            },
        )
    }

    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerIracingWindowsReadoutItemKeys()
    }

    @Test
    fun `キーは既定値と順序を保ち登録後に値から復元できる`() {
        assertEquals(32, IRACING_WINDOWS_READOUT_ITEM_KEYS.size)
        assertEquals(
            listOf<ReadoutItemKey>(
                IracingWindowsReadoutItemKey.Flag.Root,
                IracingWindowsReadoutItemKey.VehicleApproach.Root,
                IracingWindowsReadoutItemKey.IncidentPoint.Root,
                IracingWindowsReadoutItemKey.EngineWarning.Root,
                IracingWindowsReadoutItemKey.RemainingFuel.Root,
                IracingWindowsReadoutItemKey.RemainingFuelLaps.Root,
                IracingWindowsReadoutItemKey.MyBestLap.Root,
                IracingWindowsReadoutItemKey.FfbClipping.Root,
                IracingWindowsReadoutItemKey.PitLimiter.Root,
            ),
            IRACING_WINDOWS_READOUT_ITEM_KEYS.filterIsInstance<ReadoutItemKey.TopLevel>(),
        )
        assertEquals(
            listOf(
                "iracing_windows_auto_flag",
                "iracing_windows_auto_checkered_flag",
                "iracing_windows_auto_white_flag",
                "iracing_windows_auto_green_flag",
                "iracing_windows_auto_yellow_flag",
                "iracing_windows_auto_red_flag",
                "iracing_windows_auto_blue_flag",
                "iracing_windows_auto_debris_flag",
                "iracing_windows_auto_caution_flag",
                "iracing_windows_auto_black_flag",
                "iracing_windows_auto_disqualify_flag",
                "iracing_windows_auto_repair_flag",
                "iracing_windows_auto_vehicle_approach",
                "iracing_windows_auto_vehicle_approach_start_readout",
                "iracing_windows_auto_vehicle_approach_sustained",
                "iracing_windows_auto_incident_point",
                "iracing_windows_auto_incident_point_detail_enabled",
                "iracing_windows_auto_engine_warning",
                "iracing_windows_auto_engine_warning_water_temperature",
                "iracing_windows_auto_engine_warning_fuel_pressure",
                "iracing_windows_auto_engine_warning_oil_pressure",
                "iracing_windows_auto_engine_warning_oil_temperature",
                "iracing_windows_auto_remaining_fuel",
                "iracing_windows_auto_remaining_fuel_detail_enabled",
                "iracing_windows_auto_remaining_fuel_laps",
                "iracing_windows_auto_remaining_fuel_laps_detail_enabled",
                "iracing_windows_auto_my_best_lap",
                "iracing_windows_auto_my_best_lap_detail_enabled",
                "iracing_windows_auto_ffb_clipping",
                "iracing_windows_auto_ffb_clipping_detail_enabled",
                "iracing_windows_auto_pit_limiter",
                "iracing_windows_auto_pit_limiter_detail_enabled",
            ),
            IRACING_WINDOWS_READOUT_ITEM_KEYS.map { it.value },
        )
        IRACING_WINDOWS_READOUT_ITEM_KEYS.forEach { key -> assertEquals(key, ReadoutItemKey.fromValue(key.value)) }
        assertEquals("iracing_windows_auto_flag", IracingWindowsReadoutItemKey.Flag.Root.value)
        // 自動読み上げ・開始音・キュー（キューは割り込みなしの false）の順。
        assertEquals(
            Triple(true, true, false),
            IracingWindowsReadoutItemKey.Flag.Root.let {
                Triple(it.autoReadoutEnabledDefault, it.startSoundEnabledDefault, it.queueEnabledDefault)
            },
        )
        assertEquals(
            Triple(false, true, false),
            IracingWindowsReadoutItemKey.MyBestLap.Root.let {
                Triple(it.autoReadoutEnabledDefault, it.startSoundEnabledDefault, it.queueEnabledDefault)
            },
        )
        assertEquals(
            Triple(true, true, true),
            IracingWindowsReadoutItemKey.RemainingFuel.Root.let {
                Triple(it.autoReadoutEnabledDefault, it.startSoundEnabledDefault, it.queueEnabledDefault)
            },
        )
        assertEquals(
            Triple(true, true, true),
            IracingWindowsReadoutItemKey.RemainingFuelLaps.Root.let {
                Triple(it.autoReadoutEnabledDefault, it.startSoundEnabledDefault, it.queueEnabledDefault)
            },
        )
        assertEquals(
            Triple(false, true, false),
            IracingWindowsReadoutItemKey.EngineWarning.Root.let {
                Triple(it.autoReadoutEnabledDefault, it.startSoundEnabledDefault, it.queueEnabledDefault)
            },
        )
        assertEquals(
            Triple(false, false, false),
            IracingWindowsReadoutItemKey.FfbClipping.Root.let {
                Triple(it.autoReadoutEnabledDefault, it.startSoundEnabledDefault, it.queueEnabledDefault)
            },
        )
        assertEquals(
            Triple(true, true, false),
            IracingWindowsReadoutItemKey.PitLimiter.Root.let {
                Triple(it.autoReadoutEnabledDefault, it.startSoundEnabledDefault, it.queueEnabledDefault)
            },
        )
    }

    @Test
    fun `手動読み上げ項目は定義順に登録される`() {
        assertEquals(
            listOf(
                IracingWindowsReadoutItemKey.RemainingFuel.Root.value,
                IracingWindowsReadoutItemKey.RemainingFuelLaps.Root.value,
                IracingWindowsReadoutItemKey.MyBestLap.Root.value,
                IracingWindowsReadoutItemKey.EngineWarning.Root.value,
                IracingWindowsReadoutItemKey.IncidentPoint.Root.value,
                IracingWindowsReadoutItemKey.FfbClipping.Root.value,
            ),
            iracingWindowsReadoutSpec.manualReadout
                ?.itemDefinitions
                ?.keys
                ?.toList(),
        )
    }

    @Test
    fun `インシデントポイントのキーは永続化する値と既定値を持つ`() {
        assertEquals(
            Triple(true, true, true),
            IracingWindowsReadoutItemKey.IncidentPoint.Root.let {
                Triple(it.autoReadoutEnabledDefault, it.startSoundEnabledDefault, it.queueEnabledDefault)
            },
        )
        assertEquals("iracing_windows_auto_incident_point", IracingWindowsReadoutItemKey.IncidentPoint.Root.value)
        assertEquals(
            "iracing_windows_auto_incident_point_detail_enabled",
            IracingWindowsReadoutItemKey.IncidentPoint.DetailEnabled.value,
        )
    }
}
