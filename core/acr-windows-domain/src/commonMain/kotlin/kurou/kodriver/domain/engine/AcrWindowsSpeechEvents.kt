package kurou.kodriver.domain.engine

import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_BRAKE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsBrakeTemperatureReadoutText
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

/** ACR 由来の読み上げイベントを識別する共通マーカー。 */
public sealed interface AcrWindowsSpeechEvent : ReadoutTextEvent

/** 判定時点の過熱閾値と解決済み本文を保持するブレーキ過熱イベント。 */
public data class AcrWindowsBrakeOverheat(
    val celsius: Int,
    override val resolvedText: String? = null,
) : AcrWindowsSpeechEvent {
    override val readoutItemKey: ReadoutItemKey = AcrWindowsReadoutItemKey.BrakeTemperature.Root
    override val narratedText: String =
        formatAcrWindowsBrakeTemperatureReadoutText(
            ACR_WINDOWS_BRAKE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT,
            celsius,
        )

    override fun withResolvedText(text: String): AcrWindowsBrakeOverheat = copy(resolvedText = text)
}

/** 手動で依頼された現在値の読み上げ。本文は依頼時点の値で確定している。 */
public data class AcrWindowsManualReadoutText(
    val text: String,
    override val resolvedText: String? = null,
) : AcrWindowsSpeechEvent {
    override val readoutItemKey: ReadoutItemKey = AcrWindowsReadoutItemKey.BrakeTemperature.Root
    override val narratedText: String = resolvedText ?: text

    override fun withResolvedText(text: String): AcrWindowsManualReadoutText = copy(resolvedText = text)
}
