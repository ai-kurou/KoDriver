package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsRemainingDistanceReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsRemainingDistanceThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressDivisionsUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsRemainingDistanceReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsRemainingDistanceThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsStageProgressDivisionsUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsStageProgressReadoutTextUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * 残り距離アナウンス詳細設定（acr-windows-auto-readout-remaining-distance-detail feature）の Koin モジュール。
 *
 * 提供: AcrWindowsAutoReadoutRemainingDistanceDetailViewModel と、読み上げ距離・等分数・読み上げ文言・有効状態の Observe/Save UseCase。
 * 消費（get で解決）: AcrWindowsRemainingDistancePreferencesRepository（:core:acr-windows-data）・
 *   AutoReadoutPreferencesRepository（:core:data）、
 *   TextToSpeechRepository・SoundVolumePreferencesRepository、試聴用の named(Simulator.AcrWindows.id) の
 *   TTS・開始音UseCase（:feature:acr-windows-narrator で登録）。
 */
public val acrWindowsAutoReadoutRemainingDistanceDetailModule: Module =
    module {
        viewModel { AcrWindowsAutoReadoutRemainingDistanceDetailViewModel(get(), get()) }

        factory { RemainingDistanceUseCases(get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
        factory {
            RemainingDistancePreviewUseCases(
                get(named(Simulator.AcrWindows.id)),
                get(named(Simulator.AcrWindows.id)),
                get(),
                get(),
            )
        }
        factoryOf(::ObserveAcrWindowsRemainingDistanceThresholdUseCase)
        factoryOf(::SaveAcrWindowsRemainingDistanceThresholdUseCase)
        factoryOf(::ObserveAcrWindowsStageProgressDivisionsUseCase)
        factoryOf(::SaveAcrWindowsStageProgressDivisionsUseCase)
        factoryOf(::ObserveAcrWindowsRemainingDistanceReadoutTextUseCase)
        factoryOf(::SaveAcrWindowsRemainingDistanceReadoutTextUseCase)
        factoryOf(::ObserveAcrWindowsStageProgressReadoutTextUseCase)
        factoryOf(::SaveAcrWindowsStageProgressReadoutTextUseCase)
        factoryOf(::CheckTextToSpeechAvailableUseCase)
        factoryOf(::ObserveSoundVolumeUseCase)
        factoryOf(::ObserveAutoReadoutEnabledStatesUseCase)
        factoryOf(::SaveAutoReadoutEnabledStateUseCase)
    }
