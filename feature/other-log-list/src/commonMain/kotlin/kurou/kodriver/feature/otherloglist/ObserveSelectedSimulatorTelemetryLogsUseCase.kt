package kurou.kodriver.feature.otherloglist

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogSummary
import kurou.kodriver.domain.telemetrylog.usecase.ObserveTelemetryLogsUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase

internal class ObserveSelectedSimulatorTelemetryLogsUseCase(
    private val observeTelemetryLogs: ObserveTelemetryLogsUseCase,
    private val observeSelectedSimulator: ObserveSelectedSimulatorUseCase,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<List<TelemetryLogSummary>> =
        observeSelectedSimulator()
            .distinctUntilChanged()
            .flatMapLatest { observeTelemetryLogs(it) }
}
