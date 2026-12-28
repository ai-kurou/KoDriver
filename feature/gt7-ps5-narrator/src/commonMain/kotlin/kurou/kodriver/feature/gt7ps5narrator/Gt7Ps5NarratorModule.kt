package kurou.kodriver.feature.gt7ps5narrator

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
import kurou.kodriver.domain.engine.ReadoutTextEvent
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.gt7ps5.usecase.DetermineGt7Ps5NarratorReadoutUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5MyBestLapReadoutTextUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5RemainingFuelLapsEmptyReadoutTextUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5RemainingFuelLapsReadoutTextUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5RemainingFuelLapsThresholdUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5RemainingFuelReadoutTextUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5RemainingFuelThresholdPercentUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5TyreTemperatureEnabledStatesUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5TyreTemperatureHighThresholdUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5TyreTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5UseCase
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
 * GT7 PS5 アナウンス制御（gt7-ps5-narrator feature）の Koin モジュール。
 *
 * 提供: Gt7Ps5NarratorViewModel、Gt7Ps5NarratorEventProcessor、この feature 内で定義した UseCase 集約 data class
 *   （MyBestLapUseCases / SimulatorUseCases / ReadoutListUseCases / RemainingFuelLapsUseCases / RemainingFuelUseCases /
 *   ManualReadoutUseCases / TyreTemperatureUseCases / Gt7Ps5ReadoutTextUseCases）、それらが束ねる
 *   各ドメイン UseCase、および named(Simulator.Gt7Ps5.id) の音声再生系
 *   （PlaySpeechEventUseCase・PlayStartSoundForKeyUseCase・TextToSpeechEngine・SpeakTextUseCase・
 *   自己ベストラップ更新・タイヤ過熱・燃料残量・残り周回数文言の Observe UseCase・
 *   CheckTextToSpeechAvailableUseCase・ObserveVoiceUseCase・ObserveVoiceSpeedUseCase・ObserveVoicePitchUseCase）、および Gt7Ps5ReadoutTextSpeaker。
 * 消費（get で解決）: 各 UseCase の依存 Repository（:core:gt7-ps5-data / :core:data）、
 *   TextToSpeechRepository・VoicePreferencesRepository・VoiceSpeedPreferencesRepository・VoicePitchPreferencesRepository、および SoundPlayer（[platformSoundModule]）。
 * 音声系は LMU と区別するため named(Simulator.Gt7Ps5.id) で登録している。
 */
public val gt7Ps5NarratorModule: Module =
    module {
        factory { ObserveDebugReadoutRequestUseCase(get()) }
        factory { ObserveManualReadoutRequestsUseCase(get()) }
        factory { ObserveManualReadoutItemRequestsUseCase(get()) }
        factory { NotifyManualReadoutItemSpokenUseCase(get()) }
        factory { ObserveManualReadoutHotkeyPressesUseCase(get()) }
        // ViewModel（Gt7Ps5NarratorEventProcessor 経由で下記の TextToSpeechEngine を利用）
        viewModel {
            Gt7Ps5NarratorViewModel(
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
        factory {
            ManualReadoutUseCases(
                get(),
                get(),
                get(),
                get(),
                ObserveManualReadoutSetsUseCase(get(named(Simulator.Gt7Ps5.id))),
            )
        }
        factory { MyBestLapUseCases(get()) }
        factory { SimulatorUseCases(get()) }
        factory { ReadoutListUseCases(get(), get(), get()) }
        factory { RemainingFuelLapsUseCases(get()) }
        factory { RemainingFuelUseCases(get()) }
        factory { TyreTemperatureUseCases(get(), get()) }
        factory {
            Gt7Ps5NarratorEventProcessor(
                get(named(Simulator.Gt7Ps5.id)),
                get(),
                get<Gt7Ps5ReadoutTextSpeaker>()::readoutText,
            )
        }

        // ドメイン UseCase（:core:domain。get() は :core:gt7-ps5-data / :core:data の Repository を解決）
        factory { DetermineGt7Ps5NarratorReadoutUseCase() }
        factory { SaveTelemetryLogUseCase(get()) }
        factory { ObserveGt7Ps5UseCase(get()) }
        factory { ObserveAutoReadoutEnabledStatesUseCase(get()) }
        factory { ObserveAutoReadoutOrderUseCase(get()) }
        factory { ResolveAutoReadoutOrderUseCase() }
        factory { ObserveResolvedAutoReadoutOrderUseCase(get(), get()) }
        factory { ObserveSelectedSimulatorUseCase(get()) }
        factory { ObserveGt7Ps5RemainingFuelLapsThresholdUseCase(get()) }
        factory { ObserveGt7Ps5RemainingFuelThresholdPercentUseCase(get()) }
        factory { ObserveGt7Ps5TyreTemperatureHighThresholdUseCase(get()) }
        factory { ObserveGt7Ps5TyreTemperatureEnabledStatesUseCase(get()) }
        factory { ObserveQueueEnabledStatesUseCase(get()) }

        // PR2の詳細ペイン用UseCaseや他シミュレーターと区別し、GT7のTTS依存を本モジュールで登録する。
        factory(named(Simulator.Gt7Ps5.id)) { ObserveGt7Ps5RemainingFuelReadoutTextUseCase(get()) }
        factory(named(Simulator.Gt7Ps5.id)) { ObserveGt7Ps5RemainingFuelLapsReadoutTextUseCase(get()) }
        factory(named(Simulator.Gt7Ps5.id)) { ObserveGt7Ps5RemainingFuelLapsEmptyReadoutTextUseCase(get()) }
        factory(named(Simulator.Gt7Ps5.id)) { ObserveGt7Ps5TyreTemperatureOverheatReadoutTextUseCase(get()) }
        factory(named(Simulator.Gt7Ps5.id)) { ObserveGt7Ps5MyBestLapReadoutTextUseCase(get()) }
        factory(named(Simulator.Gt7Ps5.id)) { ObserveVoiceUseCase(get()) }
        factory(named(Simulator.Gt7Ps5.id)) { ObserveVoiceSpeedUseCase(get()) }
        factory(named(Simulator.Gt7Ps5.id)) { ObserveVoicePitchUseCase(get()) }
        factory(named(Simulator.Gt7Ps5.id)) { CheckTextToSpeechAvailableUseCase(get()) }
        factory(named(Simulator.Gt7Ps5.id)) {
            SpeakTextUseCase(
                get(),
                get(named(Simulator.Gt7Ps5.id)),
                get(named(Simulator.Gt7Ps5.id)),
                get(named(Simulator.Gt7Ps5.id)),
            )
        }
        factory {
            Gt7Ps5ReadoutTextSpeaker(
                readoutTexts =
                    Gt7Ps5ReadoutTextUseCases(
                        remainingFuelLaps = get(named(Simulator.Gt7Ps5.id)),
                        remainingFuelLapsEmpty = get(named(Simulator.Gt7Ps5.id)),
                        remainingFuel = get(named(Simulator.Gt7Ps5.id)),
                        myBestLap = get(named(Simulator.Gt7Ps5.id)),
                        tyreOverheat = get(named(Simulator.Gt7Ps5.id)),
                    ),
                checkTextToSpeechAvailable = get(named(Simulator.Gt7Ps5.id)),
                speakText = get(named(Simulator.Gt7Ps5.id)),
            )
        }

        // 音声再生（named "gt7_ps5" で LMU/ACE と分離。SoundPlayer は core:narrator の platformSoundModule が提供）
        includes(platformSoundModule(named(Simulator.Gt7Ps5.id)))
        single<TextToSpeechEngine>(named(Simulator.Gt7Ps5.id)) {
            val reportSpeechPlaybackActive = ReportSpeechPlaybackActiveUseCase(get())
            Gt7Ps5NarratorEngine(
                NarratorEngine(
                    soundPlayer = get(named(Simulator.Gt7Ps5.id)),
                    resources =
                        WavResources(
                            startSoundTypeToFile = gt7Ps5StartSoundTypeToFile,
                            startSoundResourceLoader = ::readStartSoundBytes,
                        ),
                    customSpeak = get<Gt7Ps5ReadoutTextSpeaker>()::invoke,
                    isCustomSpeakEvent = { it is ReadoutTextEvent },
                    eventToKey = { it.readoutItemKey },
                    defaultStartSoundType = ReadoutStartSoundType.FORMULA_RADIO,
                    volumeFlow = ObserveSoundVolumeUseCase(get())(),
                    startSoundTypeFlow = ObserveReadoutStartSoundTypeUseCase(get())(),
                    startSoundEnabledStatesFlow = ObserveReadoutStartSoundEnabledStatesUseCase(get())(),
                    manualStartSoundEnabledFlow = ObserveManualReadoutStartSoundEnabledUseCase(get())(),
                    onPlaybackActiveChanged = { active -> reportSpeechPlaybackActive(Simulator.Gt7Ps5.id, active) },
                ),
            )
        }
        factory(named(Simulator.Gt7Ps5.id)) { PlayStartSoundForKeyUseCase(get(named(Simulator.Gt7Ps5.id))) }
        factory(named(Simulator.Gt7Ps5.id)) { PlaySpeechEventUseCase(get(named(Simulator.Gt7Ps5.id))) }
    }

private val gt7Ps5StartSoundTypeToFile: Map<ReadoutStartSoundType, String> =
    mapOf(
        ReadoutStartSoundType.FORMULA_RADIO to FORMULA_RADIO_START_SOUND_PATH,
        ReadoutStartSoundType.ELECTRONIC_NOISE to ELECTRONIC_NOISE_START_SOUND_PATH,
    )
