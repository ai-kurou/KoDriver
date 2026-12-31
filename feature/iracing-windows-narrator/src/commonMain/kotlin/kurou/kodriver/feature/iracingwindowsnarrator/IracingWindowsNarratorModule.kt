package kurou.kodriver.feature.iracingwindowsnarrator

import kurou.kodriver.core.narrator.ELECTRONIC_NOISE_START_SOUND_PATH
import kurou.kodriver.core.narrator.FORMULA_RADIO_START_SOUND_PATH
import kurou.kodriver.core.narrator.NarratorEngine
import kurou.kodriver.core.narrator.WavResources
import kurou.kodriver.core.narrator.platformSoundModule
import kurou.kodriver.core.narrator.readStartSoundBytes
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveResolvedAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ResolveAutoReadoutOrderUseCase
import kurou.kodriver.domain.debug.usecase.ObserveDebugReadoutRequestUseCase
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsEngineWarningReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsFfbClippingReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsFlagReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsIncidentPointReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsManualReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsMyBestLapReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsPitLimiterReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsRemainingFuelLapsReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsRemainingFuelReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsVehicleApproachReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsEngineWarningEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsEngineWarningReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsEngineWarningUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsIncidentCountUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsIncidentPointReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsIncidentPointTargetUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsMyBestLapReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsPitLimiterReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsPitLimiterUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsThresholdLapsUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelThresholdPercentUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsStatusUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsTelemetryUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachSkipFirstLapUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachSustainedDurationUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachUseCase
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
 * iRacing 向けの読み上げ判定とアナウンス制御の Koin モジュール。
 *
 * 提供: IracingWindowsNarratorViewModel（フラッグ・車両接近・自己ベストラップ・燃料残量・エンジン警告・インシデントポイント・FFB クリッピング・ピットリミッターの読み上げ）、IracingWindowsNarratorEventProcessor、
 *   この feature 内で定義した UseCase 集約 data class（IracingWindowsFlagUseCases・IracingWindowsVehicleApproachUseCases・IracingWindowsDrivingUseCases・IracingWindowsEngineWarningUseCases・IracingWindowsIncidentPointUseCases・IracingWindowsPitLimiterUseCases・IracingWindowsReadoutListUseCases）、
 *   それらが束ねる各ドメイン UseCase、自由文言TTSの IracingWindowsReadoutTextSpeaker、および
 *   named(Simulator.IracingWindows.id) の音声再生系（TextToSpeechEngine・PlayStartSoundForKeyUseCase・
 *   SpeakTextUseCase・CheckTextToSpeechAvailableUseCase・フラッグ・車両接近・自己ベストラップ・燃料残量・エンジン警告・インシデントポイント・FFB クリッピング・ピットリミッターの文言Observe UseCase）。
 * 消費: :core:iracing-windows-data / :core:data / :core:text-to-speech-data の Repository、
 *   SoundPlayer（[platformSoundModule]）。
 * 音声系は他シミュレーターと区別するため named(Simulator.IracingWindows.id) で登録している。
 */
public val iracingWindowsNarratorModule: org.koin.core.module.Module =
    module {
        val iracing = named(Simulator.IracingWindows.id)
        includes(platformSoundModule(iracing))

        viewModel { IracingWindowsNarratorViewModel(get(), get(), get(), get(), get(), get()) }
        factory {
            IracingWindowsManualReadoutUseCases(
                ObserveManualReadoutRequestsUseCase(get()),
                ObserveManualReadoutHotkeyPressesUseCase(get()),
                ObserveManualReadoutSetsUseCase(get(iracing)),
                ObserveManualReadoutItemRequestsUseCase(get()),
                NotifyManualReadoutItemSpokenUseCase(get()),
                DetermineIracingWindowsManualReadoutUseCase(),
                ObserveDebugReadoutRequestUseCase(get()),
            )
        }
        factory { IracingWindowsDrivingUseCases(get(), get(), get(), get(), get(), get(), get(), get(), get()) }
        factory { IracingWindowsPitLimiterUseCases(get(), get()) }
        factory { IracingWindowsRemainingFuelLapsUseCases(get(), get(), get()) }
        factory { IracingWindowsIncidentPointUseCases(get(), get(), get()) }
        factory { IracingWindowsEngineWarningUseCases(get(), get(), get()) }
        factory { IracingWindowsVehicleApproachUseCases(get(), get(), get(), get(), get()) }
        factory { IracingWindowsFlagUseCases(get(), get(), get()) }
        factory { IracingWindowsReadoutListUseCases(get(), get(), get(), get()) }
        factory {
            IracingWindowsNarratorEventProcessor(
                get(iracing),
                get(),
                get<IracingWindowsReadoutTextSpeaker>()::readoutText,
            )
        }

        // ドメイン UseCase（get() は :core:iracing-windows-data / :core:data の Repository を解決）
        factory { DetermineIracingWindowsFfbClippingReadoutUseCase() }
        factory { DetermineIracingWindowsPitLimiterReadoutUseCase() }
        factory { ObserveIracingWindowsPitLimiterUseCase(get()) }
        factory { DetermineIracingWindowsFlagReadoutUseCase() }
        factory { ObserveIracingWindowsFlagUseCase(get()) }
        factory { ObserveIracingWindowsFlagEnabledStatesUseCase(get()) }
        factory { DetermineIracingWindowsEngineWarningReadoutUseCase() }
        factory { ObserveIracingWindowsEngineWarningUseCase(get()) }
        factory { ObserveIracingWindowsEngineWarningEnabledStatesUseCase(get()) }
        factory { DetermineIracingWindowsIncidentPointReadoutUseCase() }
        factory { ObserveIracingWindowsIncidentCountUseCase(get()) }
        factory { ObserveIracingWindowsIncidentPointTargetUseCase(get()) }
        factory { DetermineIracingWindowsVehicleApproachReadoutUseCase() }
        factory { ObserveIracingWindowsVehicleApproachUseCase(get()) }
        factory { ObserveIracingWindowsVehicleApproachEnabledStatesUseCase(get()) }
        factory { ObserveIracingWindowsVehicleApproachSustainedDurationUseCase(get()) }
        factory { ObserveIracingWindowsVehicleApproachSkipFirstLapUseCase(get()) }
        factory { DetermineIracingWindowsMyBestLapReadoutUseCase() }
        factory { ObserveIracingWindowsTelemetryUseCase(get()) }
        factory { DetermineIracingWindowsRemainingFuelReadoutUseCase() }
        factory { ObserveIracingWindowsRemainingFuelThresholdPercentUseCase(get()) }
        factory { DetermineIracingWindowsRemainingFuelLapsReadoutUseCase() }
        factory { ObserveIracingWindowsRemainingFuelLapsThresholdLapsUseCase(get()) }
        factory { ObserveIracingWindowsStatusUseCase(get()) }
        factory { SaveTelemetryLogUseCase(get()) }
        factory { ObserveAutoReadoutEnabledStatesUseCase(get()) }
        factory { ObserveAutoReadoutOrderUseCase(get()) }
        factory { ResolveAutoReadoutOrderUseCase() }
        factory { ObserveResolvedAutoReadoutOrderUseCase(get(), get()) }
        factory { ObserveSelectedSimulatorUseCase(get()) }
        factory { ObserveQueueEnabledStatesUseCase(get()) }

        // TTS依存は他シミュレーターのunqualified登録と区別する。
        factory(iracing) { ObserveIracingWindowsFlagReadoutTextUseCase(get()) }
        factory(iracing) { ObserveIracingWindowsVehicleApproachReadoutTextUseCase(get()) }
        factory(iracing) { ObserveIracingWindowsMyBestLapReadoutTextUseCase(get()) }
        factory(iracing) { ObserveIracingWindowsRemainingFuelReadoutTextUseCase(get()) }
        factory(iracing) { ObserveIracingWindowsEngineWarningReadoutTextUseCase(get()) }
        factory(iracing) { ObserveIracingWindowsIncidentPointReadoutTextUseCase(get()) }
        factory(iracing) { ObserveIracingWindowsRemainingFuelLapsReadoutTextUseCase(get()) }
        factory(iracing) { ObserveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase(get()) }
        factory(iracing) { ObserveIracingWindowsFfbClippingReadoutTextUseCase(get()) }
        factory(iracing) { ObserveIracingWindowsPitLimiterReadoutTextUseCase(get()) }
        factory(iracing) { CheckTextToSpeechAvailableUseCase(get()) }
        factory(iracing) {
            SpeakTextUseCase(
                get(),
                ObserveVoiceUseCase(get()),
                ObserveVoiceSpeedUseCase(get()),
                ObserveVoicePitchUseCase(get()),
            )
        }
        factory {
            IracingWindowsReadoutTextSpeaker(
                observeFlagText = get(iracing),
                observeVehicleApproachText = get(iracing),
                observeMyBestLapText = get(iracing),
                observeRemainingFuelText = get(iracing),
                observeEngineWarningText = get(iracing),
                observeIncidentPointText = get(iracing),
                observeRemainingFuelLapsText = get(iracing),
                observeRemainingFuelLapsEmptyText = get(iracing),
                observeFfbClippingText = get(iracing),
                observePitLimiterText = get(iracing),
                checkTextToSpeechAvailable = get(iracing),
                speakText = get(iracing),
            )
        }

        // 音声再生（named "iracing_windows" で他シミュレーターと分離。SoundPlayer は core:narrator の platformSoundModule が提供）
        single<TextToSpeechEngine>(iracing) {
            val reportSpeechPlaybackActive = ReportSpeechPlaybackActiveUseCase(get())
            IracingWindowsNarratorEngine(
                NarratorEngine(
                    soundPlayer = get(iracing),
                    resources =
                        WavResources(
                            startSoundTypeToFile =
                                mapOf(
                                    ReadoutStartSoundType.FORMULA_RADIO to FORMULA_RADIO_START_SOUND_PATH,
                                    ReadoutStartSoundType.ELECTRONIC_NOISE to ELECTRONIC_NOISE_START_SOUND_PATH,
                                ),
                            startSoundResourceLoader = ::readStartSoundBytes,
                        ),
                    customSpeak = get<IracingWindowsReadoutTextSpeaker>()::invoke,
                    isCustomSpeakEvent = ::isIracingWindowsCustomSpeakEvent,
                    eventToKey = { it.readoutItemKey },
                    defaultStartSoundType = ReadoutStartSoundType.FORMULA_RADIO,
                    volumeFlow = ObserveSoundVolumeUseCase(get())(),
                    startSoundTypeFlow = ObserveReadoutStartSoundTypeUseCase(get())(),
                    startSoundEnabledStatesFlow = ObserveReadoutStartSoundEnabledStatesUseCase(get())(),
                    manualStartSoundEnabledFlow = ObserveManualReadoutStartSoundEnabledUseCase(get())(),
                    onPlaybackActiveChanged = { active ->
                        reportSpeechPlaybackActive(Simulator.IracingWindows.id, active)
                    },
                ),
            )
        }
        factory(iracing) { PlayStartSoundForKeyUseCase(get(iracing)) }
    }
