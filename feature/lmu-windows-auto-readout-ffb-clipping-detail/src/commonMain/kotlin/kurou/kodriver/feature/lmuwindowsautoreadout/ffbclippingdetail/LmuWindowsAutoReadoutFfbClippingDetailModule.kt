package kurou.kodriver.feature.lmuwindowsautoreadout.ffbclippingdetail

import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * FFB クリッピングアナウンス詳細設定（lmu-windows-auto-readout-ffb-clipping-detail feature）の Koin モジュール。
 *
 * 提供: LmuWindowsAutoReadoutFfbClippingDetailViewModel と、それが使うドメイン UseCase。
 * 消費（get で解決）: LmuWindowsFfbClippingPreferencesRepository（:core:lmu-windows-data）、試聴用の
 *   named(Simulator.LmuWindows.id) のTTS・開始音UseCase（:feature:lmu-windows-narrator で登録）。
 */
public val lmuWindowsAutoReadoutFfbClippingDetailModule: Module =
    module {
        viewModel {
            LmuWindowsAutoReadoutFfbClippingDetailViewModel(
                get(),
                get(),
                get(named(Simulator.LmuWindows.id)),
                get(named(Simulator.LmuWindows.id)),
                get(),
                get(),
                get(),
            )
        }

        factoryOf(::ObserveLmuWindowsFfbClippingReadoutTextUseCase)
        factoryOf(::SaveLmuWindowsFfbClippingReadoutTextUseCase)
        factoryOf(::CheckTextToSpeechAvailableUseCase)
        factoryOf(::ObserveSoundVolumeUseCase)
        factory { FfbClippingEnabledUseCases(get(), get()) }
        factoryOf(::ObserveAutoReadoutEnabledStatesUseCase)
        factoryOf(::SaveAutoReadoutEnabledStateUseCase)
    }
