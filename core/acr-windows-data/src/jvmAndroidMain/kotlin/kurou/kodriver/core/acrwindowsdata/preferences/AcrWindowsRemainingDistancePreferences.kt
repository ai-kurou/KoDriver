package kurou.kodriver.core.acrwindowsdata.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT

@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class AcrWindowsRemainingDistancePreferences(
    @ProtoNumber(1) val thresholdMeters: Int = ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT,
)
