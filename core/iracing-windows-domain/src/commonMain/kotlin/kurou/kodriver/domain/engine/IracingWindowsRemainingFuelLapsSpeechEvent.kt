package kurou.kodriver.domain.engine

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsRemainingFuelLapsReadoutText
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

/**
 * iRacing の燃料残り周回数の警告。[laps] は判定時の残り周回数（端数切り捨て）。
 * [resolvedText] は判定時に解決済みの文言で、キュー待機中に設定が変わってもログと発話を一致させる。
 */
public data class IracingWindowsRemainingFuelLapsSpeechEvent(
    val laps: Int,
    override val resolvedText: String? = null,
) : ReadoutTextEvent {
    override val readoutItemKey: ReadoutItemKey = IracingWindowsReadoutItemKey.RemainingFuelLaps.Root
    override val narratedText: String =
        if (laps == 0) {
            IRACING_WINDOWS_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT
        } else {
            formatIracingWindowsRemainingFuelLapsReadoutText(
                IRACING_WINDOWS_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT,
                laps,
            )
        }

    override fun withResolvedText(text: String): IracingWindowsRemainingFuelLapsSpeechEvent = copy(resolvedText = text)
}
