package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT

internal data class AcrWindowsAutoReadoutRemainingDistanceDetailUiState(
    val enabled: Boolean = true,
    val thresholdMeters: Int = ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT,
    val progressEnabled: Boolean = true,
    val progressDivisions: Int = ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT,
)
