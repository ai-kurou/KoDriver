package kurou.kodriver.core.acewindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.core.acewindowsdata.datasource.AceWindowsGraphicsSharedMemorySource
import kurou.kodriver.core.acewindowsdata.mapper.AceWindowsMapper
import kurou.kodriver.core.windowssharedmemory.datasource.convertOnDefaultDispatcher
import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData
import kurou.kodriver.domain.acewindows.repository.AceWindowsCarGapRepository

internal class AceWindowsCarGapRepositoryImpl(
    private val source: AceWindowsGraphicsSharedMemorySource,
) : AceWindowsCarGapRepository {
    override fun carGapStream(): Flow<AceWindowsCarGapData> =
        source.bufferFlow
            .map {
                AceWindowsMapper.mapGap(it)
            }.convertOnDefaultDispatcher()
}
