package kurou.kodriver.core.acrwindowsdata

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStageProgressRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStatusRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository

internal class NoOpAcrWindowsVehicleRepository : AcrWindowsVehicleRepository {
    override fun vehicleStream(): Flow<AcrWindowsVehicleData> = emptyFlow()

    override suspend fun isConnected(): Boolean = false
}

internal class NoOpAcrWindowsStatusRepository : AcrWindowsStatusRepository {
    override fun statusStream(): Flow<AcrWindowsStatusData> = emptyFlow()
}

internal class NoOpAcrWindowsStageProgressRepository : AcrWindowsStageProgressRepository {
    override fun stageProgressStream(): Flow<AcrWindowsStageProgressData> = emptyFlow()
}
