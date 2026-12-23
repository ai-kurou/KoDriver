package kurou.kodriver.domain.iracingwindows.model

import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

// detailPane（IracingWindowsAutoReadoutFlagDetailViewModel）と Narrator が
// 同じデフォルト値を参照できるよう、この一箇所にのみ定義する。
internal val IRACING_WINDOWS_FLAG_ENABLED_STATE_DEFAULT: Map<ReadoutItemKey, Boolean> =
    mapOf(
        IracingWindowsReadoutItemKey.Flag.CheckeredFlag to true,
        IracingWindowsReadoutItemKey.Flag.WhiteFlag to true,
        IracingWindowsReadoutItemKey.Flag.GreenFlag to true,
        IracingWindowsReadoutItemKey.Flag.YellowFlag to true,
        IracingWindowsReadoutItemKey.Flag.RedFlag to true,
        IracingWindowsReadoutItemKey.Flag.BlueFlag to true,
        IracingWindowsReadoutItemKey.Flag.DebrisFlag to true,
        IracingWindowsReadoutItemKey.Flag.CautionFlag to true,
        IracingWindowsReadoutItemKey.Flag.BlackFlag to true,
        IracingWindowsReadoutItemKey.Flag.DisqualifyFlag to true,
        IracingWindowsReadoutItemKey.Flag.RepairFlag to true,
    )

/** iRacing のフラッグ読み上げ文言の初期値。空白文言の場合は読み上げない。 */
public const val IRACING_WINDOWS_CHECKERED_FLAG_READOUT_TEXT_DEFAULT: String = "チェッカーフラッグ"
public const val IRACING_WINDOWS_WHITE_FLAG_READOUT_TEXT_DEFAULT: String = "ホワイトフラッグ"
public const val IRACING_WINDOWS_GREEN_FLAG_READOUT_TEXT_DEFAULT: String = "グリーンフラッグ"
public const val IRACING_WINDOWS_YELLOW_FLAG_READOUT_TEXT_DEFAULT: String = "イエローフラッグ"
public const val IRACING_WINDOWS_RED_FLAG_READOUT_TEXT_DEFAULT: String = "レッドフラッグ"
public const val IRACING_WINDOWS_BLUE_FLAG_READOUT_TEXT_DEFAULT: String = "ブルーフラッグ"
public const val IRACING_WINDOWS_DEBRIS_FLAG_READOUT_TEXT_DEFAULT: String = "デブリフラッグ、路面に落下物があります"
public const val IRACING_WINDOWS_CAUTION_FLAG_READOUT_TEXT_DEFAULT: String = "コーション"
public const val IRACING_WINDOWS_BLACK_FLAG_READOUT_TEXT_DEFAULT: String = "ブラックフラッグ"
public const val IRACING_WINDOWS_DISQUALIFY_FLAG_READOUT_TEXT_DEFAULT: String = "失格フラッグ"
public const val IRACING_WINDOWS_REPAIR_FLAG_READOUT_TEXT_DEFAULT: String = "リペアフラッグ、ピットで修理してください"
