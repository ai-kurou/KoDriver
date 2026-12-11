package kurou.kodriver.core.acrwindowsdata.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_READOUT_TEXT_DEFAULT

@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class AcrWindowsRemainingDistancePreferences(
    @ProtoNumber(1) val thresholdMeters: Int = ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT,
    @ProtoNumber(2) val progressDivisions: Int = ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT,
    @ProtoNumber(3) val distanceReadoutText: String = ACR_WINDOWS_REMAINING_DISTANCE_READOUT_TEXT_DEFAULT,
    @ProtoNumber(4) val progressReadoutText: String = ACR_WINDOWS_STAGE_PROGRESS_READOUT_TEXT_DEFAULT,
)
