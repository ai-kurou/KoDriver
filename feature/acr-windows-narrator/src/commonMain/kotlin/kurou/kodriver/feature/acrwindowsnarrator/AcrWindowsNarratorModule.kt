package kurou.kodriver.feature.acrwindowsnarrator

import kurou.kodriver.core.narrator.ELECTRONIC_NOISE_START_SOUND_PATH
import kurou.kodriver.core.narrator.FORMULA_RADIO_START_SOUND_PATH
import kurou.kodriver.core.narrator.NarratorEngine
import kurou.kodriver.core.narrator.WavResources
import kurou.kodriver.core.narrator.platformSoundModule
import kurou.kodriver.core.narrator.readStartSoundBytes
import kurou.kodriver.domain.acrwindows.usecase.DetermineAcrWindowsBrakeTemperatureReadoutUseCase
import kurou.kodriver.domain.acrwindows.usecase.DetermineAcrWindowsManualReadoutUseCase
import kurou.kodriver.domain.acrwindows.usecase.DetermineAcrWindowsRemainingDistanceReadoutUseCase
import kurou.kodriver.domain.acrwindows.usecase.DetermineAcrWindowsStageProgressMilestoneUseCase
import kurou.kodriver.domain.acrwindows.usecase.DetermineAcrWindowsTyrePressureReadoutUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureEnabledStatesUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsRemainingDistanceReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsRemainingDistanceThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressDivisionsUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureEnabledStatesUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureHighReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureLowReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureLowThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsVehicleUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveResolvedAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ResolveAutoReadoutOrderUseCase
import kurou.kodriver.domain.engine.AcrWindowsSpeechEvent
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.manualreadout.usecase.NotifyManualReadoutItemSpokenUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutHotkeyPressesUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutItemRequestsUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutRequestsUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutSetsUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutStartSoundEnabledUseCase
import kurou.kodriver.domain.model.ReadoutStartSoundType
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.usecase.SaveTelemetryLogUseCase
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveQueueEnabledStatesUseCase
import kurou.kodriver.domain.usecase.ObserveReadoutStartSoundEnabledStatesUseCase
import kurou.kodriver.domain.usecase.ObserveReadoutStartSoundTypeUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.ObserveVoicePitchUseCase
import kurou.kodriver.domain.usecase.ObserveVoiceSpeedUseCase
import kurou.kodriver.domain.usecase.ObserveVoiceUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.ReportSpeechPlaybackActiveUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * ACR（Assetto Corsa Rally）向けの読み上げ判定とアナウンス制御の Koin モジュール。
 *
 * 提供: AcrWindowsNarratorViewModel と、`named(Simulator.AcrWindows.id)` の音声再生系
 * （TextToSpeechEngine・PlayStartSoundForKeyUseCase・SpeakTextUseCase）。
 * 消費: :core:acr-windows-data / :core:data / :core:text-to-speech-data の Repository。
 */
public val acrWindowsNarratorModule: org.koin.core.module.Module =
    module {
        val acr = named(Simulator.AcrWindows.id)
        includes(platformSoundModule(acr))
        viewModel {
            AcrWindowsNarratorViewModel(
                observeSelectedSimulator = ObserveSelectedSimulatorUseCase(get()),
                readoutListUseCases =
                    ReadoutListUseCases(
                        ObserveAutoReadoutEnabledStatesUseCase(get()),
                        ObserveResolvedAutoReadoutOrderUseCase(
                            ObserveAutoReadoutOrderUseCase(get()),
                            ResolveAutoReadoutOrderUseCase(),
                        ),
                        ObserveQueueEnabledStatesUseCase(get()),
                    ),
                itemUseCases =
                    ReadoutItemUseCases(
                        brakeTemperature =
                            BrakeTemperatureUseCases(
                                ObserveAcrWindowsVehicleUseCase(get()),
                                ObserveAcrWindowsBrakeTemperatureHighThresholdUseCase(get()),
                                ObserveAcrWindowsBrakeTemperatureEnabledStatesUseCase(get()),
                                DetermineAcrWindowsBrakeTemperatureReadoutUseCase(),
                            ),
                        tyrePressure =
                            TyrePressureUseCases(
                                ObserveAcrWindowsTyrePressureLowThresholdUseCase(get()),
                                ObserveAcrWindowsTyrePressureHighThresholdUseCase(get()),
                                ObserveAcrWindowsTyrePressureEnabledStatesUseCase(get()),
                                DetermineAcrWindowsTyrePressureReadoutUseCase(),
                            ),
                        remainingDistance =
                            RemainingDistanceUseCases(
                                ObserveAcrWindowsStageProgressUseCase(get()),
                                ObserveAcrWindowsRemainingDistanceThresholdUseCase(get()),
                                ObserveAcrWindowsStageProgressDivisionsUseCase(get()),
                                DetermineAcrWindowsRemainingDistanceReadoutUseCase(),
                                DetermineAcrWindowsStageProgressMilestoneUseCase(),
                            ),
                    ),
                manualReadoutUseCases =
                    ManualReadoutUseCases(
                        ObserveManualReadoutRequestsUseCase(get()),
                        ObserveManualReadoutHotkeyPressesUseCase(get()),
                        ObserveManualReadoutSetsUseCase(get(acr)),
                        ObserveManualReadoutItemRequestsUseCase(get()),
                        NotifyManualReadoutItemSpokenUseCase(get()),
                        DetermineAcrWindowsManualReadoutUseCase(),
                    ),
                eventProcessor =
                    AcrWindowsNarratorEventProcessor(
                        get(acr),
                        SaveTelemetryLogUseCase(get()),
                        get<AcrWindowsReadoutTextSpeaker>()::readoutText,
                    ),
            )
        }
        factory {
            AcrWindowsReadoutTextSpeaker(
                ObserveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase(get()),
                ObserveAcrWindowsTyrePressureLowReadoutTextUseCase(get()),
                ObserveAcrWindowsTyrePressureHighReadoutTextUseCase(get()),
                ObserveAcrWindowsRemainingDistanceReadoutTextUseCase(get()),
                ObserveAcrWindowsStageProgressReadoutTextUseCase(get()),
                CheckTextToSpeechAvailableUseCase(get()),
                get(acr),
            )
        }
        single<TextToSpeechEngine>(acr) {
            val reportSpeechPlaybackActive = ReportSpeechPlaybackActiveUseCase(get())
            AcrWindowsNarratorEngine(
                NarratorEngine(
                    soundPlayer = get(acr),
                    resources =
                        WavResources(
                            startSoundTypeToFile =
                                mapOf(
                                    ReadoutStartSoundType.FORMULA_RADIO to FORMULA_RADIO_START_SOUND_PATH,
                                    ReadoutStartSoundType.ELECTRONIC_NOISE to ELECTRONIC_NOISE_START_SOUND_PATH,
                                ),
                            startSoundResourceLoader = ::readStartSoundBytes,
                        ),
                    customSpeak = get<AcrWindowsReadoutTextSpeaker>()::invoke,
                    isCustomSpeakEvent = { it is AcrWindowsSpeechEvent },
                    eventToKey = { it.readoutItemKey },
                    defaultStartSoundType = ReadoutStartSoundType.FORMULA_RADIO,
                    volumeFlow = ObserveSoundVolumeUseCase(get())(),
                    startSoundTypeFlow = ObserveReadoutStartSoundTypeUseCase(get())(),
                    startSoundEnabledStatesFlow = ObserveReadoutStartSoundEnabledStatesUseCase(get())(),
                    manualStartSoundEnabledFlow = ObserveManualReadoutStartSoundEnabledUseCase(get())(),
                    onPlaybackActiveChanged = { active -> reportSpeechPlaybackActive(Simulator.AcrWindows.id, active) },
                ),
            )
        }
        factory(acr) { PlayStartSoundForKeyUseCase(get(acr)) }
        factory(acr) {
            SpeakTextUseCase(
                get(),
                ObserveVoiceUseCase(get()),
                ObserveVoiceSpeedUseCase(get()),
                ObserveVoicePitchUseCase(get()),
            )
        }
    }
