package kurou.kodriver.feature.acewindowsautoreadout.ffbclippingdetail

import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.SaveAceWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * FFB クリッピングアナウンス詳細設定（ace-windows-auto-readout-ffb-clipping-detail feature）の Koin モジュール。
 *
 * 提供: AceWindowsAutoReadoutFfbClippingDetailViewModel と、それが使うドメイン UseCase。
 * 消費（get で解決）: AceWindowsFfbClippingPreferencesRepository（:core:ace-windows-data）、試聴用の
 *   named(Simulator.AceWindows.id) のTTS・開始音UseCase（:feature:ace-windows-narrator で登録）。
 */
public val aceWindowsAutoReadoutFfbClippingDetailModule: Module =
    module {
        viewModel {
            AceWindowsAutoReadoutFfbClippingDetailViewModel(
                get(),
                get(),
                get(named(Simulator.AceWindows.id)),
                get(named(Simulator.AceWindows.id)),
                get(named(Simulator.AceWindows.id)),
                get(),
                get(),
            )
        }

        factoryOf(::ObserveAceWindowsFfbClippingReadoutTextUseCase)
        factoryOf(::SaveAceWindowsFfbClippingReadoutTextUseCase)
        factoryOf(::ObserveSoundVolumeUseCase)
        factory { FfbClippingEnabledUseCases(get(), get()) }
        factoryOf(::ObserveAutoReadoutEnabledStatesUseCase)
        factoryOf(::SaveAutoReadoutEnabledStateUseCase)
    }
