package kurou.kodriver.domain.iracingwindows.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData

public interface IracingWindowsTelemetryRepository {
    public fun telemetryStream(): Flow<IracingWindowsTelemetryData>
}
