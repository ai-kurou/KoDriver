package kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail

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
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagReadoutTextKey
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.Res
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.flag_black
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.flag_blue
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.flag_caution
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.flag_checkered
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.flag_debris
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.flag_disqualify
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.flag_green
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.flag_red
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.flag_repair
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.flag_white
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.flag_yellow
import org.jetbrains.compose.resources.StringResource

/**
 * 詳細ペインに並べるフラッグ。[YellowFlag] は黄旗の点灯・振動、[CautionFlag] はコーションの点灯・振動の両方を表す。
 */
internal enum class FlagReadoutItem(
    val textKey: IracingWindowsFlagReadoutTextKey,
    val key: ReadoutItemKey,
    val labelRes: StringResource,
    val defaultText: String,
) {
    WhiteFlag(
        textKey = IracingWindowsFlagReadoutTextKey.WHITE,
        key = IracingWindowsReadoutItemKey.Flag.WhiteFlag,
        labelRes = Res.string.flag_white,
        defaultText = IRACING_WINDOWS_WHITE_FLAG_READOUT_TEXT_DEFAULT,
    ),
    GreenFlag(
        textKey = IracingWindowsFlagReadoutTextKey.GREEN,
        key = IracingWindowsReadoutItemKey.Flag.GreenFlag,
        labelRes = Res.string.flag_green,
        defaultText = IRACING_WINDOWS_GREEN_FLAG_READOUT_TEXT_DEFAULT,
    ),
    RedFlag(
        textKey = IracingWindowsFlagReadoutTextKey.RED,
        key = IracingWindowsReadoutItemKey.Flag.RedFlag,
        labelRes = Res.string.flag_red,
        defaultText = IRACING_WINDOWS_RED_FLAG_READOUT_TEXT_DEFAULT,
    ),
    BlueFlag(
        textKey = IracingWindowsFlagReadoutTextKey.BLUE,
        key = IracingWindowsReadoutItemKey.Flag.BlueFlag,
        labelRes = Res.string.flag_blue,
        defaultText = IRACING_WINDOWS_BLUE_FLAG_READOUT_TEXT_DEFAULT,
    ),
    YellowFlag(
        textKey = IracingWindowsFlagReadoutTextKey.YELLOW,
        key = IracingWindowsReadoutItemKey.Flag.YellowFlag,
        labelRes = Res.string.flag_yellow,
        defaultText = IRACING_WINDOWS_YELLOW_FLAG_READOUT_TEXT_DEFAULT,
    ),
    CautionFlag(
        textKey = IracingWindowsFlagReadoutTextKey.CAUTION,
        key = IracingWindowsReadoutItemKey.Flag.CautionFlag,
        labelRes = Res.string.flag_caution,
        defaultText = IRACING_WINDOWS_CAUTION_FLAG_READOUT_TEXT_DEFAULT,
    ),
    BlackFlag(
        textKey = IracingWindowsFlagReadoutTextKey.BLACK,
        key = IracingWindowsReadoutItemKey.Flag.BlackFlag,
        labelRes = Res.string.flag_black,
        defaultText = IRACING_WINDOWS_BLACK_FLAG_READOUT_TEXT_DEFAULT,
    ),
    DisqualifyFlag(
        textKey = IracingWindowsFlagReadoutTextKey.DISQUALIFY,
        key = IracingWindowsReadoutItemKey.Flag.DisqualifyFlag,
        labelRes = Res.string.flag_disqualify,
        defaultText = IRACING_WINDOWS_DISQUALIFY_FLAG_READOUT_TEXT_DEFAULT,
    ),
    CheckeredFlag(
        textKey = IracingWindowsFlagReadoutTextKey.CHECKERED,
        key = IracingWindowsReadoutItemKey.Flag.CheckeredFlag,
        labelRes = Res.string.flag_checkered,
        defaultText = IRACING_WINDOWS_CHECKERED_FLAG_READOUT_TEXT_DEFAULT,
    ),
    DebrisFlag(
        textKey = IracingWindowsFlagReadoutTextKey.DEBRIS,
        key = IracingWindowsReadoutItemKey.Flag.DebrisFlag,
        labelRes = Res.string.flag_debris,
        defaultText = IRACING_WINDOWS_DEBRIS_FLAG_READOUT_TEXT_DEFAULT,
    ),
    RepairFlag(
        textKey = IracingWindowsFlagReadoutTextKey.REPAIR,
        key = IracingWindowsReadoutItemKey.Flag.RepairFlag,
        labelRes = Res.string.flag_repair,
        defaultText = IRACING_WINDOWS_REPAIR_FLAG_READOUT_TEXT_DEFAULT,
    ),
}
