package kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail

import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsFlagEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsFlagReadoutTextUseCase
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * iRacingフラッグ詳細設定の Koin モジュール。
 * 提供: ViewModel・有効状態とフラッグ文言のObserve/Save UseCase・設定UseCase集約・ObserveSoundVolumeUseCase。
 * 消費: IracingWindowsFlagPreferencesRepository・IracingWindowsFlagReadoutTextPreferencesRepository・
 *   SoundVolumePreferencesRepository（:core:data）、named(Simulator.IracingWindows.id) の
 *   PlayStartSoundForKeyUseCase・SpeakTextUseCase・CheckTextToSpeechAvailableUseCase
 *   （:feature:iracing-windows-narrator。SpeakTextUseCaseは同名のObserveVoiceUseCaseを利用する）。
 */
public val iracingWindowsAutoReadoutFlagDetailModule: Module =
    module {
        viewModel {
            IracingWindowsAutoReadoutFlagDetailViewModel(
                get(),
                get(named(Simulator.IracingWindows.id)),
                get(named(Simulator.IracingWindows.id)),
                get(named(Simulator.IracingWindows.id)),
                get(),
            )
        }
        factory { FlagSettingsUseCases(get(), get(), get()) }
        factory { FlagReadoutTextUseCases(get(), get()) }
        factory { ObserveIracingWindowsFlagEnabledStatesUseCase(get()) }
        factory { SaveIracingWindowsFlagEnabledStateUseCase(get()) }
        factory { ObserveIracingWindowsFlagReadoutTextUseCase(get()) }
        factory { SaveIracingWindowsFlagReadoutTextUseCase(get()) }
        factory { ObserveSoundVolumeUseCase(get()) }
    }
