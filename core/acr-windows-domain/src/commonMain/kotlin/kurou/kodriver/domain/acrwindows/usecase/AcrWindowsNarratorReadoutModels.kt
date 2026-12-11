package kurou.kodriver.domain.acrwindows.usecase

import kotlinx.serialization.Serializable
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT
import kurou.kodriver.domain.engine.AcrWindowsSpeechEvent
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.ReadoutItemKey

/** ACR の読み上げ判定に使う設定。テレメトリログにそのまま記録する。 */
public data class AcrWindowsNarratorReadoutSettings(
    val enabledStates: Map<ReadoutItemKey, Boolean>,
    val brakeTemperatureHighThresholdCelsius: Celsius,
    val tyrePressureLowThreshold: PressureKpa,
    val tyrePressureHighThreshold: PressureKpa,
    val remainingDistanceMeters: Int,
    val stageProgressDivisions: Int = ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT,
)

/** ACR の読み上げ判定が引き継ぐ状態。 */
@Serializable
public data class AcrWindowsNarratorState(
    val brakeOverheating: Boolean = false,
    val tyrePressureLow: Boolean = false,
    val tyrePressureHigh: Boolean = false,
    val remainingDistanceAnnounced: Boolean = false,
    val previousDistanceTraveledMeters: Float? = null,
    val announcedStageProgressFraction: Float = 0f,
)

/** ACR の読み上げ判定の結果。 */
public data class AcrWindowsNarratorReadoutDecision(
    val state: AcrWindowsNarratorState,
    val events: List<AcrWindowsSpeechEvent>,
)
