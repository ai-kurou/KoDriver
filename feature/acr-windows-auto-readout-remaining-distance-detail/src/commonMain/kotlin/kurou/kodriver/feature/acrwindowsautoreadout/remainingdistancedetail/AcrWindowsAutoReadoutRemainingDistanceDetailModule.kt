package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsRemainingDistanceThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsRemainingDistanceThresholdUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * 残り距離アナウンス詳細設定（acr-windows-auto-readout-remaining-distance-detail feature）の Koin モジュール。
 *
 * 提供: AcrWindowsAutoReadoutRemainingDistanceDetailViewModel とドメイン UseCase。
 * 消費（get で解決）: AcrWindowsRemainingDistancePreferencesRepository（:core:acr-windows-data）。
 */
public val acrWindowsAutoReadoutRemainingDistanceDetailModule: Module =
    module {
        viewModel { AcrWindowsAutoReadoutRemainingDistanceDetailViewModel(get(), get()) }

        factoryOf(::ObserveAcrWindowsRemainingDistanceThresholdUseCase)
        factoryOf(::SaveAcrWindowsRemainingDistanceThresholdUseCase)
    }
