package kurou.kodriver.data.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kurou.kodriver.domain.model.AUTO_SWITCH_SIMULATOR_ENABLED_DEFAULT

@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class AutoSwitchSimulatorEnabledPreferences(
    @ProtoNumber(1) val enabled: Boolean = AUTO_SWITCH_SIMULATOR_ENABLED_DEFAULT,
)
