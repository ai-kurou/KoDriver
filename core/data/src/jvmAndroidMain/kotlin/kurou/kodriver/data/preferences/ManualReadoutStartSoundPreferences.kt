package kurou.kodriver.data.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kurou.kodriver.domain.model.MANUAL_READOUT_START_SOUND_ENABLED_DEFAULT

@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class ManualReadoutStartSoundPreferences(
    @ProtoNumber(1) val enabled: Boolean = MANUAL_READOUT_START_SOUND_ENABLED_DEFAULT,
)
