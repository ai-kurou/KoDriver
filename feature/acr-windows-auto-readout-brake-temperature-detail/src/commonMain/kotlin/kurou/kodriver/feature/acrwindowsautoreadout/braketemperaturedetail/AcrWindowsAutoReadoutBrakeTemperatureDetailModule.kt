package kurou.kodriver.feature.acrwindowsautoreadout.braketemperaturedetail

import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureEnabledStatesUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsBrakeTemperatureEnabledStateUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsBrakeTemperatureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * ブレーキ温度アナウンス詳細設定（acr-windows-auto-readout-brake-temperature-detail feature）の Koin モジュール。
 *
 * 提供: AcrWindowsAutoReadoutBrakeTemperatureDetailViewModel、UseCase 集約 data class とドメイン UseCase。
 * 消費（get で解決）: AcrWindowsBrakeTemperaturePreferencesRepository・TextToSpeechRepository・
 *   SoundVolumePreferencesRepository（:core:data）、試聴用の
 *   named(Simulator.AcrWindows.id) のTTS・開始音UseCase（:feature:acr-windows-narrator で登録）。
 */
public val acrWindowsAutoReadoutBrakeTemperatureDetailModule: Module =
    module {
        // 試聴用TTS・開始音は BrakeTemperatureReadoutUseCases 経由で解決する。
        viewModel {
            AcrWindowsAutoReadoutBrakeTemperatureDetailViewModel(
                get(),
                get(),
            )
        }

        factory {
            BrakeTemperatureReadoutUseCases(
                get(),
                get(),
                get(named(Simulator.AcrWindows.id)),
                get(named(Simulator.AcrWindows.id)),
                get(),
                get(),
            )
        }
        factoryOf(::ObserveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase)
        factoryOf(::SaveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase)
        factoryOf(::CheckTextToSpeechAvailableUseCase)
        factoryOf(::ObserveSoundVolumeUseCase)
        factory { BrakeTemperatureUseCases(get(), get(), get(), get()) }
        factoryOf(::ObserveAcrWindowsBrakeTemperatureEnabledStatesUseCase)
        factoryOf(::ObserveAcrWindowsBrakeTemperatureHighThresholdUseCase)
        factoryOf(::SaveAcrWindowsBrakeTemperatureEnabledStateUseCase)
        factoryOf(::SaveAcrWindowsBrakeTemperatureHighThresholdUseCase)
    }
