package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsRemainingDistanceThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressDivisionsUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsRemainingDistanceThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsStageProgressDivisionsUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * 残り距離アナウンス詳細設定（acr-windows-auto-readout-remaining-distance-detail feature）の Koin モジュール。
 *
 * 提供: AcrWindowsAutoReadoutRemainingDistanceDetailViewModel と、読み上げ距離・等分数・有効状態の Observe/Save UseCase。
 * 消費（get で解決）: AcrWindowsRemainingDistancePreferencesRepository（:core:acr-windows-data）・
 *   AutoReadoutPreferencesRepository（:core:data）。
 */
public val acrWindowsAutoReadoutRemainingDistanceDetailModule: Module =
    module {
        viewModel { AcrWindowsAutoReadoutRemainingDistanceDetailViewModel(get()) }

        factory { RemainingDistanceUseCases(get(), get(), get(), get(), get(), get()) }
        factoryOf(::ObserveAcrWindowsRemainingDistanceThresholdUseCase)
        factoryOf(::SaveAcrWindowsRemainingDistanceThresholdUseCase)
        factoryOf(::ObserveAcrWindowsStageProgressDivisionsUseCase)
        factoryOf(::SaveAcrWindowsStageProgressDivisionsUseCase)
        factoryOf(::ObserveAutoReadoutEnabledStatesUseCase)
        factoryOf(::SaveAutoReadoutEnabledStateUseCase)
    }
