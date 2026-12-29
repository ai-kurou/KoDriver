package kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail

import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * FFB クリッピングアナウンス詳細設定（iracing-windows-auto-readout-ffb-clipping-detail feature）の Koin モジュール。
 *
 * 提供: IracingWindowsAutoReadoutFfbClippingDetailViewModel と、それが使うドメイン UseCase。
 * 消費（get で解決）: IracingWindowsFfbClippingPreferencesRepository（:core:iracing-windows-data）、試聴用の
 *   named(Simulator.IracingWindows.id) のTTS・開始音UseCase（:feature:iracing-windows-narrator で登録）。
 */
public val iracingWindowsAutoReadoutFfbClippingDetailModule: Module =
    module {
        viewModel {
            IracingWindowsAutoReadoutFfbClippingDetailViewModel(
                get(),
                get(),
                get(named(Simulator.IracingWindows.id)),
                get(named(Simulator.IracingWindows.id)),
                get(named(Simulator.IracingWindows.id)),
                get(),
                get(),
            )
        }

        factoryOf(::ObserveIracingWindowsFfbClippingReadoutTextUseCase)
        factoryOf(::SaveIracingWindowsFfbClippingReadoutTextUseCase)
        factoryOf(::ObserveSoundVolumeUseCase)
        factory { FfbClippingEnabledUseCases(get(), get()) }
        factoryOf(::ObserveAutoReadoutEnabledStatesUseCase)
        factoryOf(::SaveAutoReadoutEnabledStateUseCase)
    }
