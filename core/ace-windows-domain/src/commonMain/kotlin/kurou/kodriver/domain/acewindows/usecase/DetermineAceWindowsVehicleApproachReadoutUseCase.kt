package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.AceWindowsVehicleApproachData
import kurou.kodriver.domain.engine.AceWindowsVehicleApproach
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

/**
 * ACE の周辺車両接近から、今回読み上げるべき音声イベントを決定する UseCase。
 *
 * 注意: ACE の共有メモリには自車の向きに相当するフィールドが存在せず、周辺車両との直線距離
 * （[AceWindowsVehicleApproachData.nearbyVehicles]）のみが取得できるため、LMU（`LmuWindowsCarLeft`/
 * `LmuWindowsCarRight` 等）のような左右を区別した接近アナウンスはできない。単一の閾値
 * （[AceWindowsNarratorReadoutSettings.vehicleApproachThresholdMeters]）を下回る車両が1台でもいれば、
 * 左右を区別しない [AceWindowsVehicleApproach] を読み上げる。
 */
public class DetermineAceWindowsVehicleApproachReadoutUseCase {
    public fun determineVehicleApproach(
        state: AceWindowsNarratorState,
        data: AceWindowsVehicleApproachData,
        settings: AceWindowsNarratorReadoutSettings,
    ): AceWindowsNarratorReadoutDecision {
        val isApproaching = data.nearbyVehicles.any { it.distanceMeters <= settings.vehicleApproachThresholdMeters }
        val shouldAnnounce =
            !state.vehicleApproaching && isApproaching &&
                settings.enabledStates.readoutEnabled(AceWindowsReadoutItemKey.VehicleApproach.Root) &&
                settings.enabledStates.readoutEnabled(AceWindowsReadoutItemKey.VehicleApproach.StartReadout)
        return AceWindowsNarratorReadoutDecision(
            state = state.copy(vehicleApproaching = isApproaching),
            events = if (shouldAnnounce) listOf(AceWindowsVehicleApproach()) else emptyList(),
        )
    }
}
