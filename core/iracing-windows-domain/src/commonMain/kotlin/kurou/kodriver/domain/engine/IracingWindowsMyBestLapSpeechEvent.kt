package kurou.kodriver.domain.engine

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_MY_BEST_LAP_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsMyBestLapReadoutText
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

/**
 * iRacing の更新後の自己ベストタイム。
 * [resolvedText] は判定時に解決済みの文言で、キュー待機中に設定が変わってもログと発話を一致させる。
 */
public data class IracingWindowsMyBestLapSpeechEvent(
    val lapTimeMs: Int,
    override val resolvedText: String? = null,
) : ReadoutTextEvent {
    override val readoutItemKey: ReadoutItemKey = IracingWindowsReadoutItemKey.MyBestLap.Root
    override val narratedText: String =
        formatIracingWindowsMyBestLapReadoutText(IRACING_WINDOWS_MY_BEST_LAP_READOUT_TEXT_DEFAULT, lapTimeMs)

    override fun withResolvedText(text: String): IracingWindowsMyBestLapSpeechEvent = copy(resolvedText = text)
}
