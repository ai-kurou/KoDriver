package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_BLACK_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_BLUE_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_CAUTION_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_CHECKERED_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_DEBRIS_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_DISQUALIFY_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_GREEN_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_RED_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REPAIR_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_WHITE_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_YELLOW_FLAG_READOUT_TEXT_DEFAULT

/** 後続フラッグの ProtoNumber は 12 以降を追加する。既存番号は変更・再利用しない。 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class IracingWindowsFlagReadoutTextPreferences(
    @ProtoNumber(1) val checkeredFlagText: String = IRACING_WINDOWS_CHECKERED_FLAG_READOUT_TEXT_DEFAULT,
    @ProtoNumber(2) val whiteFlagText: String = IRACING_WINDOWS_WHITE_FLAG_READOUT_TEXT_DEFAULT,
    @ProtoNumber(3) val greenFlagText: String = IRACING_WINDOWS_GREEN_FLAG_READOUT_TEXT_DEFAULT,
    @ProtoNumber(4) val yellowFlagText: String = IRACING_WINDOWS_YELLOW_FLAG_READOUT_TEXT_DEFAULT,
    @ProtoNumber(5) val redFlagText: String = IRACING_WINDOWS_RED_FLAG_READOUT_TEXT_DEFAULT,
    @ProtoNumber(6) val blueFlagText: String = IRACING_WINDOWS_BLUE_FLAG_READOUT_TEXT_DEFAULT,
    @ProtoNumber(7) val debrisFlagText: String = IRACING_WINDOWS_DEBRIS_FLAG_READOUT_TEXT_DEFAULT,
    @ProtoNumber(8) val cautionFlagText: String = IRACING_WINDOWS_CAUTION_FLAG_READOUT_TEXT_DEFAULT,
    @ProtoNumber(9) val blackFlagText: String = IRACING_WINDOWS_BLACK_FLAG_READOUT_TEXT_DEFAULT,
    @ProtoNumber(10) val disqualifyFlagText: String = IRACING_WINDOWS_DISQUALIFY_FLAG_READOUT_TEXT_DEFAULT,
    @ProtoNumber(11) val repairFlagText: String = IRACING_WINDOWS_REPAIR_FLAG_READOUT_TEXT_DEFAULT,
)
