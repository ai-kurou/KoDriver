package kurou.kodriver.domain.engine

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsRemainingFuelReadoutText
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

/**
 * iRacing の燃料残量警告。[percent] は判定時の燃料残量（%）。
 * [resolvedText] は判定時に解決済みの文言で、キュー待機中に設定が変わってもログと発話を一致させる。
 */
public data class IracingWindowsRemainingFuelSpeechEvent(
    val percent: Int,
    override val resolvedText: String? = null,
) : ReadoutTextEvent {
    override val readoutItemKey: ReadoutItemKey = IracingWindowsReadoutItemKey.RemainingFuel.Root
    override val narratedText: String =
        formatIracingWindowsRemainingFuelReadoutText(IRACING_WINDOWS_REMAINING_FUEL_READOUT_TEXT_DEFAULT, percent)

    override fun withResolvedText(text: String): IracingWindowsRemainingFuelSpeechEvent = copy(resolvedText = text)
}
