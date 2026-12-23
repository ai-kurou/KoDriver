package kurou.kodriver.feature.iracingwindowsnarrator

import kotlinx.coroutines.flow.first
import kurou.kodriver.domain.engine.IracingWindowsFlagSpeechEvent
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagReadoutTextUseCase
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

/**
 * iRacing の保存した自由文言をOS標準TTSで読み上げる。空白・TTS利用不可なら読み上げない。
 * 対象イベント: [IracingWindowsFlagSpeechEvent]（11種のフラッグ）。
 */
internal class IracingWindowsReadoutTextSpeaker(
    private val observeFlagText: ObserveIracingWindowsFlagReadoutTextUseCase,
    private val checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    private val speakText: SpeakTextUseCase,
) {
    suspend operator fun invoke(
        event: SpeechEvent,
        volume: Int,
    ) {
        val flagEvent = event as? IracingWindowsFlagSpeechEvent ?: return
        val text = flagText(flagEvent)
        if (text.isBlank()) return
        // Processorで利用可否を確認した解決済み本文は、そのまま再生する。
        if (flagEvent.resolvedText == null && !checkTextToSpeechAvailable()) return
        speakText(text, volume = volume)
    }

    /** 現在の読み上げ文言。空白・TTS利用不可・対象外イベントは null。 */
    suspend fun readoutText(event: SpeechEvent): String? {
        val flagEvent = event as? IracingWindowsFlagSpeechEvent ?: return null
        return flagText(flagEvent).takeIf { it.isNotBlank() && checkTextToSpeechAvailable() }
    }

    private suspend fun flagText(event: IracingWindowsFlagSpeechEvent): String =
        event.resolvedText ?: observeFlagText(event.flag).first()
}

/** 自由文言を読み上げる対象のイベントか。Narrator と本文再生で判定を共有する。 */
internal fun isIracingWindowsCustomSpeakEvent(event: SpeechEvent): Boolean = event is IracingWindowsFlagSpeechEvent
