package kurou.kodriver.domain.iracingwindows.model

import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

// detailPane と Narrator が同じデフォルト値を参照できるよう、この一箇所にのみ定義する。
internal val IRACING_WINDOWS_VEHICLE_APPROACH_ENABLED_STATE_DEFAULT: Map<ReadoutItemKey, Boolean> =
    mapOf(
        IracingWindowsReadoutItemKey.VehicleApproach.StartReadout to true,
        IracingWindowsReadoutItemKey.VehicleApproach.Sustained to false,
    )

/** 継続して接近しているとみなすまでの秒数の初期値と設定できる範囲。 */
public const val IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT: Int = 7
public const val IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_MIN: Int = 4
public const val IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_MAX: Int = 10

/** フォーメーションラップと1周目の読み上げをスキップするかの初期値。LMU とそろえる。 */
public const val IRACING_WINDOWS_VEHICLE_APPROACH_SKIP_FIRST_LAP_DEFAULT: Boolean = true

/** iRacing の車両接近読み上げ文言の初期値。空白文言の場合は読み上げない。 */
public const val IRACING_WINDOWS_VEHICLE_APPROACH_LEFT_READOUT_TEXT_DEFAULT: String = "カーレフト"
public const val IRACING_WINDOWS_VEHICLE_APPROACH_RIGHT_READOUT_TEXT_DEFAULT: String = "カーライト"
public const val IRACING_WINDOWS_VEHICLE_APPROACH_LEFT_RIGHT_READOUT_TEXT_DEFAULT: String = "スリーワイド"
public const val IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_LEFT_READOUT_TEXT_DEFAULT: String = "キープライト"
public const val IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_RIGHT_READOUT_TEXT_DEFAULT: String = "キープレフト"
