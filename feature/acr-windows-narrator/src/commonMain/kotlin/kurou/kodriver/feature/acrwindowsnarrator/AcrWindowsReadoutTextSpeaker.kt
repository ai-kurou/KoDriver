package kurou.kodriver.feature.acrwindowsnarrator

import kotlinx.coroutines.flow.first
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsBrakeOverheatReadoutText
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsRemainingDistanceReadoutText
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsStageProgressReadoutText
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsTyrePressureWarningReadoutText
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsRemainingDistanceReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureHighReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureLowReadoutTextUseCase
import kurou.kodriver.domain.engine.AcrWindowsBrakeOverheat
import kurou.kodriver.domain.engine.AcrWindowsManualReadoutText
import kurou.kodriver.domain.engine.AcrWindowsRemainingDistance
import kurou.kodriver.domain.engine.AcrWindowsSpeechEvent
import kurou.kodriver.domain.engine.AcrWindowsStageProgressMilestone
import kurou.kodriver.domain.engine.AcrWindowsTyrePressureHigh
import kurou.kodriver.domain.engine.AcrWindowsTyrePressureLow
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

/** ACR の保存した自由文言をOS標準TTSで読み上げる。空白・TTS利用不可なら読み上げない。 */
internal class AcrWindowsReadoutTextSpeaker(
    private val observeBrakeOverheatText: ObserveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase,
    private val observeTyrePressureLowText: ObserveAcrWindowsTyrePressureLowReadoutTextUseCase,
    private val observeTyrePressureHighText: ObserveAcrWindowsTyrePressureHighReadoutTextUseCase,
    private val observeDistanceText: ObserveAcrWindowsRemainingDistanceReadoutTextUseCase,
    private val observeProgressText: ObserveAcrWindowsStageProgressReadoutTextUseCase,
    private val checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    private val speakText: SpeakTextUseCase,
) {
    /** 解決済み本文は利用可否を確認済みのため、そのまま再生する。 */
    suspend operator fun invoke(
        event: SpeechEvent,
        volume: Int,
    ) {
        val text = (event as? AcrWindowsSpeechEvent)?.resolvedText ?: readoutText(event) ?: return
        speakText(text, volume = volume)
    }

    /** 現在の読み上げ文言。空白・TTS利用不可・対象外イベントは null。 */
    suspend fun readoutText(event: SpeechEvent): String? {
        if (event !is AcrWindowsSpeechEvent) return null
        val text =
            when (event) {
                is AcrWindowsManualReadoutText -> {
                    event.text
                }

                is AcrWindowsBrakeOverheat -> {
                    formatAcrWindowsBrakeOverheatReadoutText(
                        observeBrakeOverheatText().first(),
                        event.wheel,
                        event.celsius,
                    )
                }

                is AcrWindowsTyrePressureLow -> {
                    formatAcrWindowsTyrePressureWarningReadoutText(
                        observeTyrePressureLowText().first(),
                        event.wheel,
                        event.pressure,
                    )
                }

                is AcrWindowsRemainingDistance -> {
                    formatAcrWindowsRemainingDistanceReadoutText(observeDistanceText().first(), event.meters)
                }

                is AcrWindowsStageProgressMilestone -> {
                    formatAcrWindowsStageProgressReadoutText(
                        observeProgressText().first(),
                        event.numerator,
                        event.denominator,
                    )
                }

                is AcrWindowsTyrePressureHigh -> {
                    formatAcrWindowsTyrePressureWarningReadoutText(
                        observeTyrePressureHighText().first(),
                        event.wheel,
                        event.pressure,
                    )
                }
            }
        return text.takeIf { it.isNotBlank() && checkTextToSpeechAvailable() }
    }
}
