package kurou.kodriver.core.acrwindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.core.acrwindowsdata.datasource.AcrWindowsSharedMemorySource
import kurou.kodriver.core.acrwindowsdata.mapper.AcrWindowsMapper
import kurou.kodriver.core.windowssharedmemory.datasource.convertOnDefaultDispatcher
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStatusRepository

internal class AcrWindowsStatusRepositoryImpl(
    private val graphicsSource: AcrWindowsSharedMemorySource,
) : AcrWindowsStatusRepository {
    override fun statusStream(): Flow<AcrWindowsStatusData> =
        graphicsSource.bufferFlow.map(AcrWindowsMapper::mapStatus).convertOnDefaultDispatcher()
}
