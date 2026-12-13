package kurou.kodriver.core.acrwindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.core.acrwindowsdata.datasource.AcrWindowsSharedMemorySource
import kurou.kodriver.core.acrwindowsdata.mapper.AcrWindowsMapper
import kurou.kodriver.core.windowssharedmemory.datasource.convertOnDefaultDispatcher
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository

internal class AcrWindowsVehicleRepositoryImpl(
    private val physicsSource: AcrWindowsSharedMemorySource,
) : AcrWindowsVehicleRepository {
    override fun vehicleStream(): Flow<AcrWindowsVehicleData> =
        physicsSource.bufferFlow.map(AcrWindowsMapper::mapVehicle).convertOnDefaultDispatcher()

    override suspend fun isConnected(): Boolean = physicsSource.isConnected()
}
