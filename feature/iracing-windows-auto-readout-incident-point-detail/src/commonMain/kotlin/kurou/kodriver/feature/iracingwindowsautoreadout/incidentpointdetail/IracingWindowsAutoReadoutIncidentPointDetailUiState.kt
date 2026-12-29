package kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_INCIDENT_POINT_TARGET_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentPointTarget

internal data class IracingWindowsAutoReadoutIncidentPointDetailUiState(
    val readoutText: String = IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT,
    val isTextToSpeechAvailable: Boolean = false,
    val enabled: Boolean = true,
    val target: IracingWindowsIncidentPointTarget = IRACING_WINDOWS_INCIDENT_POINT_TARGET_DEFAULT,
)
