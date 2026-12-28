package kurou.kodriver.domain.engine

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsIncidentPointReadoutText
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

/**
 * iRacing のインシデントポイント加算の読み上げイベント。[points] は判定時の累計ポイント。
 * [resolvedText] は判定時に解決済みの文言で、キュー待機中に設定が変わってもログと発話を一致させる。
 */
public data class IracingWindowsIncidentPointSpeechEvent(
    val points: Int,
    override val resolvedText: String? = null,
) : ReadoutTextEvent {
    override val readoutItemKey: ReadoutItemKey = IracingWindowsReadoutItemKey.IncidentPoint.Root
    override val narratedText: String =
        formatIracingWindowsIncidentPointReadoutText(IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT, points)

    override fun withResolvedText(text: String): IracingWindowsIncidentPointSpeechEvent = copy(resolvedText = text)
}
