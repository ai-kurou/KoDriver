package kurou.kodriver.feature.iracingwindowsautoreadout.remainingfueldetail

import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelThresholdPercentageUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsRemainingFuelReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsRemainingFuelThresholdPercentageUseCase
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * iRacing 燃料残量アナウンス詳細設定（iracing-windows-auto-readout-remaining-fuel-detail feature）の Koin モジュール。
 *
 * 提供: IracingWindowsAutoReadoutRemainingFuelDetailViewModel と、閾値・有効状態・文言の Observe/Save UseCase と読み上げUseCase集約。
 * 消費（get で解決）: IracingWindowsRemainingFuelPreferencesRepository・AutoReadoutPreferencesRepository・
 *   TextToSpeechRepository・SoundVolumePreferencesRepository（:core:data）、
 *   試聴用の named(Simulator.IracingWindows.id) の PlayStartSoundForKeyUseCase・SpeakTextUseCase（:feature:iracing-windows-narrator で登録）。
 */
public val iracingWindowsAutoReadoutRemainingFuelDetailModule: Module =
    module {
        viewModel {
            IracingWindowsAutoReadoutRemainingFuelDetailViewModel(
                get(),
                get(),
            )
        }

        factory {
            RemainingFuelReadoutUseCases(
                get(),
                get(),
                get(named(Simulator.IracingWindows.id)),
                get(named(Simulator.IracingWindows.id)),
                get(),
                get(),
            )
        }
        factoryOf(::ObserveIracingWindowsRemainingFuelReadoutTextUseCase)
        factoryOf(::SaveIracingWindowsRemainingFuelReadoutTextUseCase)
        factoryOf(::CheckTextToSpeechAvailableUseCase)
        factoryOf(::ObserveSoundVolumeUseCase)
        factoryOf(::ObserveIracingWindowsRemainingFuelThresholdPercentageUseCase)
        factoryOf(::SaveIracingWindowsRemainingFuelThresholdPercentageUseCase)
        factoryOf(::ObserveAutoReadoutEnabledStatesUseCase)
        factoryOf(::SaveAutoReadoutEnabledStateUseCase)
        factory { RemainingFuelUseCases(get(), get(), get(), get()) }
    }
