package kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail

import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsPitLimiterReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsPitLimiterReadoutTextUseCase
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * ピットリミッターアナウンス詳細設定（iracing-windows-auto-readout-pit-limiter-detail feature）の Koin モジュール。
 *
 * 提供: IracingWindowsAutoReadoutPitLimiterDetailViewModel と、それが使うドメイン UseCase。
 * 消費（get で解決）: IracingWindowsPitLimiterPreferencesRepository（:core:iracing-windows-data）、試聴用の
 *   named(Simulator.IracingWindows.id) のTTS・開始音UseCase（:feature:iracing-windows-narrator で登録）。
 */
public val iracingWindowsAutoReadoutPitLimiterDetailModule: Module =
    module {
        viewModel {
            IracingWindowsAutoReadoutPitLimiterDetailViewModel(
                get(),
                get(),
                get(named(Simulator.IracingWindows.id)),
                get(named(Simulator.IracingWindows.id)),
                get(named(Simulator.IracingWindows.id)),
                get(),
                get(),
            )
        }

        factoryOf(::ObserveIracingWindowsPitLimiterReadoutTextUseCase)
        factoryOf(::SaveIracingWindowsPitLimiterReadoutTextUseCase)
        factoryOf(::ObserveSoundVolumeUseCase)
        factory { PitLimiterEnabledUseCases(get(), get()) }
        factoryOf(::ObserveAutoReadoutEnabledStatesUseCase)
        factoryOf(::SaveAutoReadoutEnabledStateUseCase)
    }
