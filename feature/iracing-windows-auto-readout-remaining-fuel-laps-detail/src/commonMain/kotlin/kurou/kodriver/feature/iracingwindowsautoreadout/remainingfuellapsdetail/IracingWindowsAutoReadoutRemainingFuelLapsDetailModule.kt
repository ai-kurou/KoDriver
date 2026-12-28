package kurou.kodriver.feature.iracingwindowsautoreadout.remainingfuellapsdetail

import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsThresholdLapsUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsRemainingFuelLapsReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsRemainingFuelLapsThresholdLapsUseCase
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * iRacing 燃料残り周回数アナウンス詳細設定（iracing-windows-auto-readout-remaining-fuel-laps-detail feature）の Koin モジュール。
 *
 * 提供: IracingWindowsAutoReadoutRemainingFuelLapsDetailViewModel と、閾値・有効状態・文言の Observe/Save UseCase と読み上げUseCase集約。
 * 消費（get で解決）: IracingWindowsRemainingFuelLapsPreferencesRepository・AutoReadoutPreferencesRepository・
 *   TextToSpeechRepository・SoundVolumePreferencesRepository（:core:data）、
 *   試聴用の named(Simulator.IracingWindows.id) の PlayStartSoundForKeyUseCase・SpeakTextUseCase
 *   （:feature:iracing-windows-narrator で登録）。
 */
public val iracingWindowsAutoReadoutRemainingFuelLapsDetailModule: Module =
    module {
        viewModel {
            IracingWindowsAutoReadoutRemainingFuelLapsDetailViewModel(
                get(),
                get(),
            )
        }

        factory {
            RemainingFuelLapsReadoutUseCases(
                get(),
                get(),
                get(),
                get(),
                get(named(Simulator.IracingWindows.id)),
                get(named(Simulator.IracingWindows.id)),
                get(),
                get(),
            )
        }
        factoryOf(::ObserveIracingWindowsRemainingFuelLapsReadoutTextUseCase)
        factoryOf(::SaveIracingWindowsRemainingFuelLapsReadoutTextUseCase)
        factoryOf(::ObserveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase)
        factoryOf(::SaveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase)
        factoryOf(::CheckTextToSpeechAvailableUseCase)
        factoryOf(::ObserveSoundVolumeUseCase)
        factoryOf(::ObserveIracingWindowsRemainingFuelLapsThresholdLapsUseCase)
        factoryOf(::SaveIracingWindowsRemainingFuelLapsThresholdLapsUseCase)
        factoryOf(::ObserveAutoReadoutEnabledStatesUseCase)
        factoryOf(::SaveAutoReadoutEnabledStateUseCase)
        factory { RemainingFuelLapsUseCases(get(), get(), get(), get()) }
    }
