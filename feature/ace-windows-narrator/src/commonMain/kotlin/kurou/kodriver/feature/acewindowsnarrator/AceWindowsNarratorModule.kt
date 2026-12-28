package kurou.kodriver.feature.acewindowsnarrator

import kurou.kodriver.core.narrator.ELECTRONIC_NOISE_START_SOUND_PATH
import kurou.kodriver.core.narrator.FORMULA_RADIO_START_SOUND_PATH
import kurou.kodriver.core.narrator.NarratorEngine
import kurou.kodriver.core.narrator.WavResources
import kurou.kodriver.core.narrator.platformSoundModule
import kurou.kodriver.core.narrator.readStartSoundBytes
import kurou.kodriver.domain.acewindows.usecase.AceWindowsVehicleApproachThresholdsUseCases
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsBrakeTemperatureReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsFfbClippingReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsFlagReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsFuelReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsManualReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsMyBestLapReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsTyreTemperatureReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsVehicleApproachReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBrakeTemperatureEnabledStatesUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBrakeTemperatureHighThresholdUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBrakeTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBrakeTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsCarGapUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFfbClippingUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFlagEnabledStatesUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFlagReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFlagUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFuelUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsMyBestLapReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsMyBestLapUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsEmptyReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsThresholdUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelThresholdPercentUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreCarcassTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreTemperatureEnabledStatesUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreTemperatureHighThresholdUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsVehicleApproachEnabledStatesUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsVehicleApproachReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsVehicleApproachUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveResolvedAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ResolveAutoReadoutOrderUseCase
import kurou.kodriver.domain.debug.usecase.ObserveDebugReadoutRequestUseCase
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
import kurou.kodriver.domain.usecase.PlaySpeechEventUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.ReportSpeechPlaybackActiveUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * ACE (Assetto Corsa EVO) Windows版 アナウンス制御（ace-windows-narrator feature）の Koin モジュール。
 *
 * 提供: AceWindowsNarratorViewModel、AceWindowsNarratorEventProcessor、この feature 内で定義した
 *   UseCase 集約 data class（MyBestLapUseCases / RemainingFuelUseCases / RemainingFuelLapsUseCases /
 *   ManualReadoutUseCases / SimulatorUseCases / ReadoutListUseCases / FlagUseCases / TyreTemperatureUseCases / VehicleApproachUseCases / CarGapUseCases / BrakeTemperatureUseCases / FfbClippingUseCases /
 *   AceWindowsRemainingFuelReadoutTextUseCases / AceWindowsReadoutTextUseCases）、
 *   それらが束ねる各ドメイン UseCase、および
 *   named(Simulator.AceWindows.id) の音声再生系（PlaySpeechEventUseCase・PlayStartSoundForKeyUseCase・
 *   TextToSpeechEngine・SpeakTextUseCase・
 *   ObserveVoiceUseCase・ObserveVoiceSpeedUseCase・ObserveVoicePitchUseCase・CheckTextToSpeechAvailableUseCase・フラッグ・車両接近・タイヤ過熱・ブレーキ過熱・燃料残量・残り周回数・自己ベストラップ文言Observe UseCase）、
 *   および自由文言TTSの AceWindowsReadoutTextSpeaker。
 * 消費（get で解決）: 各 UseCase の依存 Repository（:core:ace-windows-data / :core:data）、
 *   SoundPlayer（[platformSoundModule]）・TextToSpeechRepository（:core:text-to-speech-data）。
 * 音声・速度・高さ設定の VoicePreferencesRepository・VoiceSpeedPreferencesRepository・VoicePitchPreferencesRepository（:core:data）を消費する。
 * 音声系は LMU/GT7 と区別するため named(Simulator.AceWindows.id) で登録している。
 */
public val aceWindowsNarratorModule: Module =
    module {
        factory { ObserveDebugReadoutRequestUseCase(get()) }
        factory { ObserveManualReadoutRequestsUseCase(get()) }
        factory { ObserveManualReadoutItemRequestsUseCase(get()) }
        factory { NotifyManualReadoutItemSpokenUseCase(get()) }
        factory { ObserveManualReadoutHotkeyPressesUseCase(get()) }
        // ViewModel（AceWindowsNarratorEventProcessor 経由で下記の TextToSpeechEngine を利用）
        viewModel {
            AceWindowsNarratorViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                manualReadoutUseCases = get(),
                observeDebugReadoutRequest = get(),
            )
        }

        // この feature 固有の UseCase 集約 data class（本モジュールで定義）
        factory { NarratorUseCases(get(), get(), get(), get(), get(), get(), get(), get()) }
        factory { MyBestLapUseCases(get()) }
        factory { RemainingFuelUseCases(get(), get()) }
        factory { RemainingFuelLapsUseCases(get(), get()) }
        factory {
            ManualReadoutUseCases(
                get(),
                get(),
                get(),
                get(),
                ObserveManualReadoutSetsUseCase(get(named(Simulator.AceWindows.id))),
            )
        }
        factory { SimulatorUseCases(get()) }
        factory { ReadoutListUseCases(get(), get(), get()) }
        factory { FlagUseCases(get(), get()) }
        factory { TyreTemperatureUseCases(get(), get(), get()) }
        factory { VehicleApproachUseCases(get(), get(), get()) }
        factory { CarGapUseCases(get()) }
        factory { FfbClippingUseCases(get()) }
        factory { BrakeTemperatureUseCases(get(), get(), get()) }
        factory {
            AceWindowsNarratorEventProcessor(
                get(named(Simulator.AceWindows.id)),
                get(),
                get<AceWindowsReadoutTextSpeaker>()::readoutText,
            )
        }

        // ドメイン UseCase（:core:domain。get() は :core:ace-windows-data / :core:data の Repository を解決）
        factory { DetermineAceWindowsMyBestLapReadoutUseCase() }
        factory { DetermineAceWindowsFuelReadoutUseCase() }
        factory { DetermineAceWindowsFlagReadoutUseCase() }
        factory { DetermineAceWindowsTyreTemperatureReadoutUseCase() }
        factory { DetermineAceWindowsBrakeTemperatureReadoutUseCase() }
        factory { DetermineAceWindowsFfbClippingReadoutUseCase() }
        factory { DetermineAceWindowsVehicleApproachReadoutUseCase() }
        factory { DetermineAceWindowsManualReadoutUseCase() }
        factory { SaveTelemetryLogUseCase(get()) }
        factory { ObserveAceWindowsMyBestLapUseCase(get()) }
        factory { ObserveAceWindowsFuelUseCase(get()) }
        factory { ObserveAceWindowsCarGapUseCase(get()) }
        factory { ObserveAceWindowsRemainingFuelThresholdPercentUseCase(get()) }
        factory { ObserveAceWindowsRemainingFuelLapsUseCase(get()) }
        factory { ObserveAceWindowsRemainingFuelLapsThresholdUseCase(get()) }
        factory { ObserveAceWindowsFlagUseCase(get()) }
        factory { ObserveAceWindowsFlagEnabledStatesUseCase(get()) }
        factory { ObserveAceWindowsTyreCarcassTemperatureUseCase(get()) }
        factory { ObserveAceWindowsTyreTemperatureHighThresholdUseCase(get()) }
        factory { ObserveAceWindowsTyreTemperatureEnabledStatesUseCase(get()) }
        factory { ObserveAceWindowsBrakeTemperatureUseCase(get()) }
        factory { ObserveAceWindowsFfbClippingUseCase(get()) }
        factory { ObserveAceWindowsBrakeTemperatureHighThresholdUseCase(get()) }
        factory { ObserveAceWindowsBrakeTemperatureEnabledStatesUseCase(get()) }
        factory { ObserveAceWindowsVehicleApproachUseCase(get()) }
        factory { ObserveAceWindowsVehicleApproachEnabledStatesUseCase(get()) }
        factory { AceWindowsVehicleApproachThresholdsUseCases(get()) }
        factory { ObserveAutoReadoutEnabledStatesUseCase(get()) }
        factory { ObserveAutoReadoutOrderUseCase(get()) }
        factory { ResolveAutoReadoutOrderUseCase() }
        factory { ObserveResolvedAutoReadoutOrderUseCase(get(), get()) }
        factory { ObserveSelectedSimulatorUseCase(get()) }
        factory { ObserveQueueEnabledStatesUseCase(get()) }

        // TTS依存は他シミュレーターのunqualified登録と区別する。
        factory(named(Simulator.AceWindows.id)) { ObserveAceWindowsFlagReadoutTextUseCase(get()) }
        factory(named(Simulator.AceWindows.id)) { ObserveAceWindowsVehicleApproachReadoutTextUseCase(get()) }
        factory(named(Simulator.AceWindows.id)) { ObserveAceWindowsFfbClippingReadoutTextUseCase(get()) }
        factory(named(Simulator.AceWindows.id)) { ObserveAceWindowsTyreTemperatureOverheatReadoutTextUseCase(get()) }
        factory(named(Simulator.AceWindows.id)) { ObserveAceWindowsBrakeTemperatureOverheatReadoutTextUseCase(get()) }
        factory(named(Simulator.AceWindows.id)) { ObserveAceWindowsRemainingFuelReadoutTextUseCase(get()) }
        factory(named(Simulator.AceWindows.id)) { ObserveAceWindowsRemainingFuelLapsReadoutTextUseCase(get()) }
        factory(named(Simulator.AceWindows.id)) { ObserveAceWindowsRemainingFuelLapsEmptyReadoutTextUseCase(get()) }
        factory(named(Simulator.AceWindows.id)) { ObserveAceWindowsMyBestLapReadoutTextUseCase(get()) }
        factory(named(Simulator.AceWindows.id)) { ObserveVoiceUseCase(get()) }
        factory(named(Simulator.AceWindows.id)) { ObserveVoiceSpeedUseCase(get()) }
        factory(named(Simulator.AceWindows.id)) { ObserveVoicePitchUseCase(get()) }
        factory(named(Simulator.AceWindows.id)) { CheckTextToSpeechAvailableUseCase(get()) }
        factory(named(Simulator.AceWindows.id)) {
            SpeakTextUseCase(
                get(),
                get(named(Simulator.AceWindows.id)),
                get(named(Simulator.AceWindows.id)),
                get(named(Simulator.AceWindows.id)),
            )
        }
        factory {
            AceWindowsReadoutTextSpeaker(
                readoutTexts =
                    AceWindowsReadoutTextUseCases(
                        flag = get(named(Simulator.AceWindows.id)),
                        remainingFuel =
                            AceWindowsRemainingFuelReadoutTextUseCases(
                                fuel = get(named(Simulator.AceWindows.id)),
                                fuelLaps = get(named(Simulator.AceWindows.id)),
                                fuelLapsEmpty = get(named(Simulator.AceWindows.id)),
                            ),
                        vehicleApproach = get(named(Simulator.AceWindows.id)),
                        tyreOverheat = get(named(Simulator.AceWindows.id)),
                        myBestLap = get(named(Simulator.AceWindows.id)),
                        brakeOverheat = get(named(Simulator.AceWindows.id)),
                        ffbClipping = get(named(Simulator.AceWindows.id)),
                    ),
                checkTextToSpeechAvailable = get(named(Simulator.AceWindows.id)),
                speakText = get(named(Simulator.AceWindows.id)),
            )
        }

        // 音声再生（named "ace_windows" で LMU/GT7 と分離。SoundPlayer は core:narrator の platformSoundModule が提供）
        includes(platformSoundModule(named(Simulator.AceWindows.id)))
        single<TextToSpeechEngine>(named(Simulator.AceWindows.id)) {
            val reportSpeechPlaybackActive = ReportSpeechPlaybackActiveUseCase(get())
            AceWindowsNarratorEngine(
                NarratorEngine(
                    soundPlayer = get(named(Simulator.AceWindows.id)),
                    resources =
                        WavResources(
                            startSoundTypeToFile = aceWindowsStartSoundTypeToFile,
                            startSoundResourceLoader = ::readStartSoundBytes,
                        ),
                    customSpeak = get<AceWindowsReadoutTextSpeaker>()::invoke,
                    isCustomSpeakEvent = ::isAceWindowsCustomSpeakEvent,
                    eventToKey = { it.readoutItemKey },
                    defaultStartSoundType = ReadoutStartSoundType.FORMULA_RADIO,
                    volumeFlow = ObserveSoundVolumeUseCase(get())(),
                    startSoundTypeFlow = ObserveReadoutStartSoundTypeUseCase(get())(),
                    startSoundEnabledStatesFlow = ObserveReadoutStartSoundEnabledStatesUseCase(get())(),
                    manualStartSoundEnabledFlow = ObserveManualReadoutStartSoundEnabledUseCase(get())(),
                    onPlaybackActiveChanged = { active -> reportSpeechPlaybackActive(Simulator.AceWindows.id, active) },
                ),
            )
        }
        factory(named(Simulator.AceWindows.id)) { PlayStartSoundForKeyUseCase(get(named(Simulator.AceWindows.id))) }
        factory(named(Simulator.AceWindows.id)) { PlaySpeechEventUseCase(get(named(Simulator.AceWindows.id))) }
    }

private val aceWindowsStartSoundTypeToFile: Map<ReadoutStartSoundType, String> =
    mapOf(
        ReadoutStartSoundType.FORMULA_RADIO to FORMULA_RADIO_START_SOUND_PATH,
        ReadoutStartSoundType.ELECTRONIC_NOISE to ELECTRONIC_NOISE_START_SOUND_PATH,
    )
