package kurou.kodriver.core.acewindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.core.acewindowsdata.datasource.AceWindowsGraphicsSharedMemorySource
import kurou.kodriver.core.acewindowsdata.mapper.AceWindowsMapper
import kurou.kodriver.core.windowssharedmemory.datasource.convertOnDefaultDispatcher
import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import kurou.kodriver.domain.acewindows.repository.AceWindowsFfbClippingRepository

internal class AceWindowsFfbClippingRepositoryImpl(
    private val source: AceWindowsGraphicsSharedMemorySource,
) : AceWindowsFfbClippingRepository {
    override fun ffbClippingStream(): Flow<AceWindowsFfbClippingData> =
        source.bufferFlow.map { AceWindowsMapper.mapFfbClipping(it) }.convertOnDefaultDispatcher()
}
