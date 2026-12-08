package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_TYRE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_VEHICLE_APPROACH_THRESHOLD_METERS_DEFAULT
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagType
import kurou.kodriver.domain.engine.ReadoutTextEvent
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.ReadoutItemKey

/**
 * ACE 向け読み上げ判定の継続状態。
 *
 * 同じ低燃料警告・同じフラッグ状態・同じタイヤ過熱状態・同じブレーキ過熱状態・同じ車両接近状態・同じFFBクリッピング状態・同じ燃料残り周回数を連続で読み上げないため、
 * 前回の判定結果を保持する。
 */
public data class AceWindowsNarratorState(
    val remainingFuelWarned: Boolean = false,
    val previousFlag: AceWindowsFlagType? = null,
    val tyreOverheating: Boolean = false,
    val brakeOverheating: Boolean = false,
    val vehicleApproaching: Boolean = false,
    val ffbClipping: Boolean = false,
    val personalBestMs: Int = Int.MAX_VALUE,
    val previousBestLapTimeMs: Int? = null,
    /** 直近に観測した現在ラップ番号。減少を新しいセッションの開始とみなし、自己ベストの状態をリセットする。 */
    val previousLapCount: Int? = null,
    /** 直近に読み上げた（または給油後に基準とした）燃料残り周回数。閾値を上回っている間は null。 */
    val lastRemainingFuelLaps: Int? = null,
)

/** ACE 向け読み上げ判定で参照するユーザー設定。 */
public data class AceWindowsNarratorReadoutSettings(
    val enabledStates: Map<ReadoutItemKey, Boolean>,
    val remainingFuelThresholdPercentage: Int,
    val tyreTemperatureHighThresholdCelsius: Celsius = ACE_WINDOWS_TYRE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT,
    val vehicleApproachThresholdMeters: Double = ACE_WINDOWS_VEHICLE_APPROACH_THRESHOLD_METERS_DEFAULT,
    val remainingFuelLapsThreshold: Int = ACE_WINDOWS_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT,
    val brakeTemperatureHighThresholdCelsius: Celsius = ACE_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT,
)

/** ACE 向け読み上げ判定の結果。次回へ渡す状態と、今回再生すべきイベントを含む。 */
public data class AceWindowsNarratorReadoutDecision(
    val state: AceWindowsNarratorState,
    val events: List<ReadoutTextEvent>,
)
