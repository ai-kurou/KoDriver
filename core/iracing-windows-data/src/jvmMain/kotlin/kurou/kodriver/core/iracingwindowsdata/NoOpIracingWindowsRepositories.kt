package kurou.kodriver.core.iracingwindowsdata

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsTelemetryRepository

internal class NoOpIracingWindowsStatusRepository : IracingWindowsStatusRepository {
    override fun statusStream(): Flow<IracingWindowsStatusData> = emptyFlow()

    override suspend fun isConnected(): Boolean = false
}

internal class NoOpIracingWindowsTelemetryRepository : IracingWindowsTelemetryRepository {
    override fun telemetryStream(): Flow<IracingWindowsTelemetryData> = emptyFlow()
}
