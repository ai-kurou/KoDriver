package kurou.kodriver.core.acewindowsdata.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT

@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class AceWindowsFfbClippingPreferences(
    @ProtoNumber(1) val readoutText: String = ACE_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT,
)
