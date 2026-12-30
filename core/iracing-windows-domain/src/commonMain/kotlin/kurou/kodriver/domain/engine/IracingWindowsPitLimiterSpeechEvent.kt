package kurou.kodriver.domain.engine

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_PIT_LIMITER_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

/** iRacing のピットリミッターの入れ忘れを知らせるイベント。[resolvedText] は判定時に解決した利用者の文言。 */
public data class IracingWindowsPitLimiterSpeechEvent(
    override val resolvedText: String? = null,
) : ReadoutTextEvent {
    override val readoutItemKey: ReadoutItemKey = IracingWindowsReadoutItemKey.PitLimiter.Root
    override val narratedText: String = IRACING_WINDOWS_PIT_LIMITER_READOUT_TEXT_DEFAULT

    override fun withResolvedText(text: String): IracingWindowsPitLimiterSpeechEvent = copy(resolvedText = text)
}
