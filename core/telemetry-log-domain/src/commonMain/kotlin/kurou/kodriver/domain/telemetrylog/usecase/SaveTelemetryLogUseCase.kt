package kurou.kodriver.domain.telemetrylog.usecase

import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.repository.TelemetryLogRepository

public class SaveTelemetryLogUseCase(
    private val repository: TelemetryLogRepository,
) {
    public suspend operator fun invoke(log: NewTelemetryLog) {
        repository.saveTelemetryLog(log)
    }
}
