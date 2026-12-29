package kurou.kodriver.feature.iracingwindowsdebugstatedetail

import kurou.kodriver.domain.debug.usecase.DebugStateCardOrderUseCases
import kurou.kodriver.domain.debug.usecase.ObserveDebugStateCardOrderUseCase
import kurou.kodriver.domain.debug.usecase.RequestDebugReadoutUseCase
import kurou.kodriver.domain.debug.usecase.ResolveDebugStateCardOrderUseCase
import kurou.kodriver.domain.debug.usecase.SaveDebugStateCardOrderUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsRemainingFuelLapsReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsTelemetryUseCase
import kurou.kodriver.domain.model.Simulator
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * iRacing 専用デバッグ状態画面の ViewModel と UseCase を登録する。Repository は利用側で登録する。
 * 状態の UseCase（ObserveIracingWindowsStatusUseCase）は main feature が登録する。
 */
public val iracingWindowsDebugStateDetailModule: Module =
    module {
        viewModel {
            IracingWindowsDebugStateDetailViewModel(get(), get(), get(named(Simulator.IracingWindows.id)), get(), get())
        }
        factory { RequestDebugReadoutUseCase(get()) }
        factory { DetermineIracingWindowsRemainingFuelLapsReadoutUseCase() }
        factory { ObserveIracingWindowsTelemetryUseCase(get()) }
        factory(named(Simulator.IracingWindows.id)) {
            DebugStateCardOrderUseCases(
                IracingWindowsDebugStateCardKey.entries,
                ObserveDebugStateCardOrderUseCase(get(named(Simulator.IracingWindows.id))),
                ResolveDebugStateCardOrderUseCase(),
                SaveDebugStateCardOrderUseCase(get(named(Simulator.IracingWindows.id))),
            )
        }
    }
