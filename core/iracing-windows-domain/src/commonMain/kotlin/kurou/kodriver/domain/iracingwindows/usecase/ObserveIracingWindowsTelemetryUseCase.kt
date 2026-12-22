package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsTelemetryRepository

public class ObserveIracingWindowsTelemetryUseCase(
    private val repository: IracingWindowsTelemetryRepository,
) {
    public operator fun invoke(): Flow<IracingWindowsTelemetryData> = repository.telemetryStream()
}
