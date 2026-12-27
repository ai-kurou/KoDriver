package kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail

import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsEngineWarningEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsEngineWarningReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsEngineWarningEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsEngineWarningReadoutTextUseCase
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * iRacingエンジン警告詳細設定の Koin モジュール。
 * 提供: ViewModel・有効状態と警告文言のObserve/Save UseCase・設定UseCase集約・ObserveSoundVolumeUseCase。
 * 消費: IracingWindowsEngineWarningPreferencesRepository・SoundVolumePreferencesRepository（:core:data）、
 *   named(Simulator.IracingWindows.id) の PlayStartSoundForKeyUseCase・SpeakTextUseCase・
 *   CheckTextToSpeechAvailableUseCase（:feature:iracing-windows-narrator）。
 */
public val iracingWindowsAutoReadoutEngineWarningDetailModule: Module =
    module {
        viewModel {
            IracingWindowsAutoReadoutEngineWarningDetailViewModel(
                get(),
                get(named(Simulator.IracingWindows.id)),
                get(named(Simulator.IracingWindows.id)),
                get(named(Simulator.IracingWindows.id)),
                get(),
            )
        }
        factory { EngineWarningSettingsUseCases(get(), get(), get(), get()) }
        factory { ObserveIracingWindowsEngineWarningEnabledStatesUseCase(get()) }
        factory { SaveIracingWindowsEngineWarningEnabledStateUseCase(get()) }
        factory { ObserveIracingWindowsEngineWarningReadoutTextUseCase(get()) }
        factory { SaveIracingWindowsEngineWarningReadoutTextUseCase(get()) }
        factory { ObserveSoundVolumeUseCase(get()) }
    }
