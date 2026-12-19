package kurou.kodriver.feature.acrwindowsdebugstatedetail

import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsVehicleUseCase
import kurou.kodriver.domain.debug.usecase.DebugStateCardOrderUseCases
import kurou.kodriver.domain.debug.usecase.ObserveDebugStateCardOrderUseCase
import kurou.kodriver.domain.debug.usecase.ResolveDebugStateCardOrderUseCase
import kurou.kodriver.domain.debug.usecase.SaveDebugStateCardOrderUseCase
import kurou.kodriver.domain.model.Simulator
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** ACR 専用デバッグ状態画面の ViewModel と UseCase を登録する。Repository は利用側で登録する。 */
public val acrWindowsDebugStateDetailModule: Module =
    module {
        viewModel { AcrWindowsDebugStateDetailViewModel(get(), get(), get(named(Simulator.AcrWindows.id))) }
        factory { ObserveAcrWindowsVehicleUseCase(get()) }
        factory { ObserveAcrWindowsStageProgressUseCase(get()) }
        factory(named(Simulator.AcrWindows.id)) {
            DebugStateCardOrderUseCases(
                AcrWindowsDebugStateCardKey.entries,
                ObserveDebugStateCardOrderUseCase(get(named(Simulator.AcrWindows.id))),
                ResolveDebugStateCardOrderUseCase(),
                SaveDebugStateCardOrderUseCase(get(named(Simulator.AcrWindows.id))),
            )
        }
    }
