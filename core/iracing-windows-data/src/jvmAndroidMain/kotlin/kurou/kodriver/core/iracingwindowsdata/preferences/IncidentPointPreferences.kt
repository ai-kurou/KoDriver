package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_INCIDENT_POINT_TARGET_DEFAULT

/** ProtoNumber の既存番号は変更・再利用しない。 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class IncidentPointPreferences(
    @ProtoNumber(1) val readoutText: String = IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT,
    @ProtoNumber(2) val target: String = IRACING_WINDOWS_INCIDENT_POINT_TARGET_DEFAULT.name,
)
