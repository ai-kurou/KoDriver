package kurou.kodriver.feature.main

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsStatusUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStatusUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5UseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsUseCase
import kurou.kodriver.domain.model.Simulator

internal fun selectTelemetryStream(
    simulator: Simulator,
    observeLmuWindows: ObserveLmuWindowsUseCase,
    observeGt7Ps5: ObserveGt7Ps5UseCase,
    observeAceWindowsStatus: ObserveAceWindowsStatusUseCase,
    observeAcrWindowsStatus: ObserveAcrWindowsStatusUseCase,
): Flow<*> =
    when (simulator) {
        Simulator.LmuWindows -> observeLmuWindows()

        Simulator.Gt7Ps5 -> observeGt7Ps5()

        Simulator.AceWindows -> observeAceWindowsStatus()

        Simulator.AcrWindows -> observeAcrWindowsStatus()

        // 状態の取得は後続の PR で実装する。それまでは何も流さない。
        Simulator.IracingWindows -> emptyFlow<Unit>()
    }
