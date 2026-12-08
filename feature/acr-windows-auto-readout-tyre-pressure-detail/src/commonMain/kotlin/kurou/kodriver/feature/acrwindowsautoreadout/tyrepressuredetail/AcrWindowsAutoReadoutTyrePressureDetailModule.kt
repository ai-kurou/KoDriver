package kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail

import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureEnabledStatesUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureHighReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureLowReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureLowThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsTyrePressureEnabledStateUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsTyrePressureHighReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsTyrePressureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsTyrePressureLowReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsTyrePressureLowThresholdUseCase
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * タイヤ空気圧アナウンス詳細設定（acr-windows-auto-readout-tyre-pressure-detail feature）の Koin モジュール。
 *
 * 提供: AcrWindowsAutoReadoutTyrePressureDetailViewModel、UseCase 集約 data class とドメイン UseCase。
 * 消費（get で解決）: AcrWindowsTyrePressurePreferencesRepository・
 *   AcrWindowsTyrePressureReadoutTextPreferencesRepository（:core:acr-windows-data）、
 *   TextToSpeechRepository・SoundVolumePreferencesRepository、試聴用の
 *   named(Simulator.AcrWindows.id) のTTS・開始音UseCase（:feature:acr-windows-narrator で登録）。
 */
public val acrWindowsAutoReadoutTyrePressureDetailModule: Module =
    module {
        viewModel { AcrWindowsAutoReadoutTyrePressureDetailViewModel(get(), get(), get(), get()) }

        factory { TyrePressureEnabledStateUseCases(get(), get()) }
        factory { TyrePressureThresholdUseCases(get(), get(), get(), get()) }
        factory { TyrePressureTextUseCases(get(), get(), get(), get()) }
        factory {
            TyrePressurePreviewUseCases(
                get(named(Simulator.AcrWindows.id)),
                get(named(Simulator.AcrWindows.id)),
                get(),
                get(),
            )
        }
        factoryOf(::ObserveAcrWindowsTyrePressureEnabledStatesUseCase)
        factoryOf(::SaveAcrWindowsTyrePressureEnabledStateUseCase)
        factoryOf(::ObserveAcrWindowsTyrePressureLowThresholdUseCase)
        factoryOf(::SaveAcrWindowsTyrePressureLowThresholdUseCase)
        factoryOf(::ObserveAcrWindowsTyrePressureLowReadoutTextUseCase)
        factoryOf(::SaveAcrWindowsTyrePressureLowReadoutTextUseCase)
        factoryOf(::ObserveAcrWindowsTyrePressureHighThresholdUseCase)
        factoryOf(::SaveAcrWindowsTyrePressureHighThresholdUseCase)
        factoryOf(::ObserveAcrWindowsTyrePressureHighReadoutTextUseCase)
        factoryOf(::SaveAcrWindowsTyrePressureHighReadoutTextUseCase)
        factoryOf(::CheckTextToSpeechAvailableUseCase)
        factoryOf(::ObserveSoundVolumeUseCase)
    }
