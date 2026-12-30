package kurou.kodriver.feature.iracingwindowsnarrator

import kotlinx.coroutines.flow.first
import kurou.kodriver.domain.engine.DebugReadoutText
import kurou.kodriver.domain.engine.IracingWindowsEngineWarningSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsFfbClippingSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsFlagSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsIncidentPointSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsManualReadoutText
import kurou.kodriver.domain.engine.IracingWindowsMyBestLapSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsPitLimiterSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsRemainingFuelLapsSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsRemainingFuelSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsVehicleApproachSpeechEvent
import kurou.kodriver.domain.engine.ReadoutTextEvent
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsIncidentPointReadoutText
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsMyBestLapReadoutText
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsRemainingFuelLapsReadoutText
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsRemainingFuelReadoutText
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsEngineWarningReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsIncidentPointReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsMyBestLapReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsPitLimiterReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachReadoutTextUseCase
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

/**
 * iRacing の保存した自由文言をOS標準TTSで読み上げる。空白・TTS利用不可なら読み上げない。
 * 対象イベント: [IracingWindowsFlagSpeechEvent]（11種のフラッグ）・
 * [IracingWindowsVehicleApproachSpeechEvent]・[IracingWindowsMyBestLapSpeechEvent]・
 * [IracingWindowsRemainingFuelSpeechEvent]・[IracingWindowsRemainingFuelLapsSpeechEvent]・[IracingWindowsEngineWarningSpeechEvent]・
 * [IracingWindowsIncidentPointSpeechEvent]・[IracingWindowsFfbClippingSpeechEvent]・[IracingWindowsPitLimiterSpeechEvent]・
 * [IracingWindowsManualReadoutText]（手動読み上げ。本文は依頼時に確定している）・
 * [DebugReadoutText]（デバッグ読み上げ。入力した文言をそのまま読む）。
 */
@Suppress("LongParameterList")
internal class IracingWindowsReadoutTextSpeaker(
    private val observeFlagText: ObserveIracingWindowsFlagReadoutTextUseCase,
    private val observeVehicleApproachText: ObserveIracingWindowsVehicleApproachReadoutTextUseCase,
    private val observeMyBestLapText: ObserveIracingWindowsMyBestLapReadoutTextUseCase,
    private val observeRemainingFuelText: ObserveIracingWindowsRemainingFuelReadoutTextUseCase,
    private val observeEngineWarningText: ObserveIracingWindowsEngineWarningReadoutTextUseCase,
    private val observeIncidentPointText: ObserveIracingWindowsIncidentPointReadoutTextUseCase,
    private val observeRemainingFuelLapsText: ObserveIracingWindowsRemainingFuelLapsReadoutTextUseCase,
    private val observeRemainingFuelLapsEmptyText: ObserveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase,
    private val observeFfbClippingText: ObserveIracingWindowsFfbClippingReadoutTextUseCase,
    private val observePitLimiterText: ObserveIracingWindowsPitLimiterReadoutTextUseCase,
    private val checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    private val speakText: SpeakTextUseCase,
) {
    suspend operator fun invoke(
        event: SpeechEvent,
        volume: Int,
    ) {
        val textEvent = event.takeIf(::isIracingWindowsCustomSpeakEvent) as? ReadoutTextEvent ?: return
        val text = savedText(textEvent)
        if (text.isBlank()) return
        // Processorで利用可否を確認した解決済み本文は、そのまま再生する。
        if (textEvent.resolvedText == null && !checkTextToSpeechAvailable()) return
        speakText(text, volume = volume)
    }

    /** 現在の読み上げ文言。空白・TTS利用不可・対象外イベントは null。 */
    suspend fun readoutText(event: SpeechEvent): String? {
        val textEvent = event.takeIf(::isIracingWindowsCustomSpeakEvent) as? ReadoutTextEvent ?: return null
        return savedText(textEvent).takeIf { it.isNotBlank() && checkTextToSpeechAvailable() }
    }

    private suspend fun savedText(event: ReadoutTextEvent): String =
        event.resolvedText
            ?: when (event) {
                is IracingWindowsFlagSpeechEvent -> {
                    observeFlagText(event.flag).first()
                }

                is IracingWindowsVehicleApproachSpeechEvent -> {
                    observeVehicleApproachText(event.situation).first()
                }

                is IracingWindowsMyBestLapSpeechEvent -> {
                    formatIracingWindowsMyBestLapReadoutText(observeMyBestLapText().first(), event.lapTimeMs)
                }

                is IracingWindowsRemainingFuelSpeechEvent -> {
                    formatIracingWindowsRemainingFuelReadoutText(observeRemainingFuelText().first(), event.percent)
                }

                is IracingWindowsRemainingFuelLapsSpeechEvent -> {
                    remainingFuelLapsText(event.laps)
                }

                is IracingWindowsEngineWarningSpeechEvent -> {
                    observeEngineWarningText(event.warning).first()
                }

                is IracingWindowsIncidentPointSpeechEvent -> {
                    formatIracingWindowsIncidentPointReadoutText(observeIncidentPointText().first(), event.points)
                }

                is IracingWindowsFfbClippingSpeechEvent -> {
                    observeFfbClippingText().first()
                }

                is IracingWindowsPitLimiterSpeechEvent -> {
                    observePitLimiterText().first()
                }

                is IracingWindowsManualReadoutText -> {
                    event.text
                }

                else -> {
                    ""
                }
            }

    private suspend fun remainingFuelLapsText(laps: Int): String =
        if (laps == 0) {
            observeRemainingFuelLapsEmptyText().first()
        } else {
            formatIracingWindowsRemainingFuelLapsReadoutText(observeRemainingFuelLapsText().first(), laps)
        }
}

/** 自由文言を読み上げる対象のイベントか。Narrator と本文再生で判定を共有する。 */
internal fun isIracingWindowsCustomSpeakEvent(event: SpeechEvent): Boolean =
    event is DebugReadoutText ||
        event is IracingWindowsFlagSpeechEvent ||
        event is IracingWindowsVehicleApproachSpeechEvent ||
        event is IracingWindowsMyBestLapSpeechEvent ||
        event is IracingWindowsRemainingFuelSpeechEvent ||
        event is IracingWindowsRemainingFuelLapsSpeechEvent ||
        event is IracingWindowsEngineWarningSpeechEvent ||
        event is IracingWindowsIncidentPointSpeechEvent ||
        event is IracingWindowsFfbClippingSpeechEvent ||
        event is IracingWindowsPitLimiterSpeechEvent ||
        event is IracingWindowsManualReadoutText
