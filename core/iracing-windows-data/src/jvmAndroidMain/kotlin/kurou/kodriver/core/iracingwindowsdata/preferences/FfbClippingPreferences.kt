package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT

/** ProtoNumber の既存番号は変更・再利用しない。 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class FfbClippingPreferences(
    @ProtoNumber(1) val readoutText: String = IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT,
)
