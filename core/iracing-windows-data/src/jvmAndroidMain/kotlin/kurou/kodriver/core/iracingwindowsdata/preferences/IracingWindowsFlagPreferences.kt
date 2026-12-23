package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class IracingWindowsFlagPreferences(
    @ProtoNumber(1) val enabledStates: Map<String, Boolean> = emptyMap(),
)
