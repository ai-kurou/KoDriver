package kurou.kodriver.feature.lmuwindowsautoreadout.flagdetail

import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_BLUE_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_CHECKERED_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_FULL_COURSE_YELLOW_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_RED_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_SECTOR_YELLOW_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.feature.lmuwindowsautoreadout.flagdetail.generated.resources.Res
import kurou.kodriver.feature.lmuwindowsautoreadout.flagdetail.generated.resources.flag_blue
import kurou.kodriver.feature.lmuwindowsautoreadout.flagdetail.generated.resources.flag_checkered
import kurou.kodriver.feature.lmuwindowsautoreadout.flagdetail.generated.resources.flag_full_course_yellow
import kurou.kodriver.feature.lmuwindowsautoreadout.flagdetail.generated.resources.flag_red
import kurou.kodriver.feature.lmuwindowsautoreadout.flagdetail.generated.resources.flag_yellow
import org.jetbrains.compose.resources.StringResource

internal enum class FlagReadoutItem(
    val key: ReadoutItemKey,
    val labelRes: StringResource,
    /** 読み上げ文言の初期値。 */
    val defaultText: String,
) {
    BlueFlag(
        key = LmuWindowsReadoutItemKey.Flag.BlueFlag,
        labelRes = Res.string.flag_blue,
        defaultText = LMU_WINDOWS_BLUE_FLAG_READOUT_TEXT_DEFAULT,
    ),
    SectorYellowFlag(
        key = LmuWindowsReadoutItemKey.Flag.SectorYellowFlag,
        labelRes = Res.string.flag_yellow,
        defaultText = LMU_WINDOWS_SECTOR_YELLOW_FLAG_READOUT_TEXT_DEFAULT,
    ),
    FullCourseYellow(
        key = LmuWindowsReadoutItemKey.Flag.FullCourseYellowFlag,
        labelRes = Res.string.flag_full_course_yellow,
        defaultText = LMU_WINDOWS_FULL_COURSE_YELLOW_FLAG_READOUT_TEXT_DEFAULT,
    ),
    RedFlag(
        key = LmuWindowsReadoutItemKey.Flag.RedFlag,
        labelRes = Res.string.flag_red,
        defaultText = LMU_WINDOWS_RED_FLAG_READOUT_TEXT_DEFAULT,
    ),
    CheckeredFlag(
        key = LmuWindowsReadoutItemKey.Flag.CheckeredFlag,
        labelRes = Res.string.flag_checkered,
        defaultText = LMU_WINDOWS_CHECKERED_FLAG_READOUT_TEXT_DEFAULT,
    ),
}
