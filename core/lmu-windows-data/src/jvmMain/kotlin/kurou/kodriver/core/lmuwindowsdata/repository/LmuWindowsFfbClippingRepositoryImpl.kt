package kurou.kodriver.core.lmuwindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.core.lmuwindowsdata.datasource.LmuWindowsSharedMemorySource
import kurou.kodriver.core.lmuwindowsdata.mapper.LmuWindowsMapper
import kurou.kodriver.core.windowssharedmemory.datasource.convertOnDefaultDispatcher
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFfbClippingRepository

internal class LmuWindowsFfbClippingRepositoryImpl(
    private val source: LmuWindowsSharedMemorySource,
) : LmuWindowsFfbClippingRepository {
    override fun ffbClippingStream(): Flow<LmuWindowsFfbClippingData> =
        source.telemetryBufferFlow.map { LmuWindowsMapper.mapFfbClipping(it) }.convertOnDefaultDispatcher()
}
