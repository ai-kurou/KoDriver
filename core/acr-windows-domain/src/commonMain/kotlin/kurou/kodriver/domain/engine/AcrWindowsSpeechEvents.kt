package kurou.kodriver.domain.engine

import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_BRAKE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_HIGH_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_LOW_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsBrakeOverheatReadoutText
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsRemainingDistanceReadoutText
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsStageProgressReadoutText
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsTyrePressureWarningReadoutText
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.WheelIndex

/** ACR 由来の読み上げイベントを識別する共通マーカー。 */
public sealed interface AcrWindowsSpeechEvent : ReadoutTextEvent

/** 判定時点の最高ブレーキ温度とその輪、解決済み本文を保持するブレーキ過熱イベント。 */
public data class AcrWindowsBrakeOverheat(
    val celsius: Int,
    val wheel: WheelIndex,
    override val resolvedText: String? = null,
) : AcrWindowsSpeechEvent {
    override val readoutItemKey: ReadoutItemKey = AcrWindowsReadoutItemKey.BrakeTemperature.Root
    override val narratedText: String =
        formatAcrWindowsBrakeOverheatReadoutText(
            ACR_WINDOWS_BRAKE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT,
            wheel,
            celsius,
        )

    override fun withResolvedText(text: String): AcrWindowsBrakeOverheat = copy(resolvedText = text)
}

/** 判定時点の最低空気圧とその輪、解決済み本文を保持するタイヤ空気圧低下イベント。 */
public data class AcrWindowsTyrePressureLow(
    val pressure: PressureKpa,
    val wheel: WheelIndex,
    override val resolvedText: String? = null,
) : AcrWindowsSpeechEvent {
    override val readoutItemKey: ReadoutItemKey = AcrWindowsReadoutItemKey.TyrePressure.Root
    override val narratedText: String =
        formatAcrWindowsTyrePressureWarningReadoutText(
            ACR_WINDOWS_TYRE_PRESSURE_LOW_READOUT_TEXT_DEFAULT,
            wheel,
            pressure,
        )

    override fun withResolvedText(text: String): AcrWindowsTyrePressureLow = copy(resolvedText = text)
}

/** 判定時点の最高空気圧とその輪、解決済み本文を保持するタイヤ空気圧上昇イベント。 */
public data class AcrWindowsTyrePressureHigh(
    val pressure: PressureKpa,
    val wheel: WheelIndex,
    override val resolvedText: String? = null,
) : AcrWindowsSpeechEvent {
    override val readoutItemKey: ReadoutItemKey = AcrWindowsReadoutItemKey.TyrePressure.Root
    override val narratedText: String =
        formatAcrWindowsTyrePressureWarningReadoutText(
            ACR_WINDOWS_TYRE_PRESSURE_HIGH_READOUT_TEXT_DEFAULT,
            wheel,
            pressure,
        )

    override fun withResolvedText(text: String): AcrWindowsTyrePressureHigh = copy(resolvedText = text)
}

/** 判定時点の読み上げ距離を保持するステージ残り距離イベント。 */
public data class AcrWindowsRemainingDistance(
    val meters: Int,
    override val resolvedText: String? = null,
) : AcrWindowsSpeechEvent {
    override val readoutItemKey: ReadoutItemKey = AcrWindowsReadoutItemKey.RemainingDistance.Root
    override val narratedText: String =
        formatAcrWindowsRemainingDistanceReadoutText(ACR_WINDOWS_REMAINING_DISTANCE_READOUT_TEXT_DEFAULT, meters)

    override fun withResolvedText(text: String): AcrWindowsRemainingDistance = copy(resolvedText = text)
}

/** コースを [denominator] 等分した [numerator] 番目の位置を通過したときのイベント。 */
public data class AcrWindowsStageProgressMilestone(
    val numerator: Int,
    val denominator: Int,
    override val resolvedText: String? = null,
) : AcrWindowsSpeechEvent {
    override val readoutItemKey: ReadoutItemKey = AcrWindowsReadoutItemKey.RemainingDistance.Root
    override val narratedText: String =
        formatAcrWindowsStageProgressReadoutText(
            ACR_WINDOWS_STAGE_PROGRESS_READOUT_TEXT_DEFAULT,
            numerator,
            denominator,
        )

    override fun withResolvedText(text: String): AcrWindowsStageProgressMilestone = copy(resolvedText = text)
}

/** 手動で依頼された現在値の読み上げ。本文は依頼時点の値で確定している。 */
public data class AcrWindowsManualReadoutText(
    val text: String,
    override val readoutItemKey: AcrWindowsReadoutItemKey,
    override val resolvedText: String? = null,
) : AcrWindowsSpeechEvent {
    override val narratedText: String = resolvedText ?: text

    override fun withResolvedText(text: String): AcrWindowsManualReadoutText = copy(resolvedText = text)
}
