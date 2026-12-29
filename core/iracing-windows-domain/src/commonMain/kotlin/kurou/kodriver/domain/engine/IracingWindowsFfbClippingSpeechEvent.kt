package kurou.kodriver.domain.engine

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

/** iRacing の FFB クリッピング発生を知らせるイベント。[resolvedText] は判定時に解決した利用者の文言。 */
public data class IracingWindowsFfbClippingSpeechEvent(
    override val resolvedText: String? = null,
) : ReadoutTextEvent {
    override val readoutItemKey: ReadoutItemKey = IracingWindowsReadoutItemKey.FfbClipping.Root
    override val narratedText: String = IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT

    override fun withResolvedText(text: String): IracingWindowsFfbClippingSpeechEvent = copy(resolvedText = text)
}
