package kurou.kodriver.core.lmuwindowsdata.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT

@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class LmuWindowsFfbClippingPreferences(
    @ProtoNumber(1) val readoutText: String = LMU_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT,
)
