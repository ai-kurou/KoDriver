package kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_SKIP_FIRST_LAP_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT

internal data class IracingWindowsAutoReadoutVehicleApproachDetailUiState(
    val startReadoutEnabled: Boolean = true,
    val sustainedReadoutEnabled: Boolean = false,
    val sustainedDurationSeconds: Int = IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT,
    val texts: Map<VehicleApproachReadoutItem, String> =
        VehicleApproachReadoutItem.entries.associateWith { it.defaultText },
    /** OS標準のTTSを利用できない場合は文言の入力を受け付けない。 */
    val isTextToSpeechAvailable: Boolean = false,
    val skipFirstLap: Boolean = IRACING_WINDOWS_VEHICLE_APPROACH_SKIP_FIRST_LAP_DEFAULT,
)
