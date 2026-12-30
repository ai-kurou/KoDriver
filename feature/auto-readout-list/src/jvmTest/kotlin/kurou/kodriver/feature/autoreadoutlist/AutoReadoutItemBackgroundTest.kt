package kurou.kodriver.feature.autoreadoutlist

import kurou.kodriver.core.designsystem.ReadoutBackground
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class AutoReadoutItemBackgroundTest {
    @Test
    fun `項目ごとに対応する背景画像を表示し持たない項目は表示しない`() {
        val expected: Map<ReadoutBackground?, List<ReadoutItemKey>> =
            mapOf(
                ReadoutBackground.TYRE to
                    listOf(
                        LmuWindowsReadoutItemKey.TyreTemperature.Root,
                        LmuWindowsReadoutItemKey.TyreWear.Root,
                        Gt7Ps5ReadoutItemKey.TyreTemperature.Root,
                        AceWindowsReadoutItemKey.TyreTemperature.Root,
                    ),
                ReadoutBackground.BRAKE to
                    listOf(
                        LmuWindowsReadoutItemKey.BrakeTemperature.Root,
                        LmuWindowsReadoutItemKey.BrakeWear.Root,
                        AceWindowsReadoutItemKey.BrakeTemperature.Root,
                    ),
                ReadoutBackground.BEST_LAP to
                    listOf(
                        LmuWindowsReadoutItemKey.MyBestLap.Root,
                        Gt7Ps5ReadoutItemKey.MyBestLap.Root,
                        AceWindowsReadoutItemKey.MyBestLap.Root,
                        IracingWindowsReadoutItemKey.MyBestLap.Root,
                    ),
                ReadoutBackground.FLAG to
                    listOf(
                        LmuWindowsReadoutItemKey.Flag.Root,
                        AceWindowsReadoutItemKey.Flag.Root,
                        IracingWindowsReadoutItemKey.Flag.Root,
                    ),
                ReadoutBackground.FUEL to
                    listOf(
                        LmuWindowsReadoutItemKey.RemainingFuel.Root,
                        Gt7Ps5ReadoutItemKey.RemainingFuel.Root,
                        Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                        AceWindowsReadoutItemKey.RemainingFuel.Root,
                        AceWindowsReadoutItemKey.RemainingFuelLaps.Root,
                        IracingWindowsReadoutItemKey.RemainingFuel.Root,
                        IracingWindowsReadoutItemKey.RemainingFuelLaps.Root,
                    ),
                ReadoutBackground.VIRTUAL_ENERGY to listOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root),
                ReadoutBackground.VEHICLE_APPROACH to
                    listOf(
                        LmuWindowsReadoutItemKey.VehicleApproach.Root,
                        AceWindowsReadoutItemKey.VehicleApproach.Root,
                    ),
                ReadoutBackground.PIT_TIMING to
                    listOf(
                        LmuWindowsReadoutItemKey.PitTiming.Root,
                        IracingWindowsReadoutItemKey.IncidentPoint.Root,
                        IracingWindowsReadoutItemKey.PitLimiter.Root,
                    ),
                ReadoutBackground.VEHICLE_FAILURE to
                    listOf(
                        LmuWindowsReadoutItemKey.VehicleDamage.Root,
                        IracingWindowsReadoutItemKey.EngineWarning.Root,
                    ),
                ReadoutBackground.FFB to
                    listOf(
                        LmuWindowsReadoutItemKey.FfbClipping.Root,
                        AceWindowsReadoutItemKey.FfbClipping.Root,
                        IracingWindowsReadoutItemKey.FfbClipping.Root,
                    ),
                ReadoutBackground.REMAINING_DISTANCE to listOf(AcrWindowsReadoutItemKey.RemainingDistance.Root),
                null to listOf(LmuWindowsReadoutItemKey.ClassCarGap.Root),
            )
        expected.forEach { (background, keys) ->
            for (key in keys) {
                assertEquals(background, autoReadoutBackground(key), key.value)
            }
        }
    }
}
