package kurou.kodriver.domain.telemetrylog.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogSummary
import kurou.kodriver.domain.telemetrylog.repository.TelemetryLogRepository

public class ObserveTelemetryLogsUseCase(
    private val repository: TelemetryLogRepository,
) {
    public operator fun invoke(simulator: Simulator): Flow<List<TelemetryLogSummary>> =
        repository.observeTelemetryLogs(simulator)
}
