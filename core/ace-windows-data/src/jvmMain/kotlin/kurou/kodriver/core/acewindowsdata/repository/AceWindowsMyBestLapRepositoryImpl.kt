package kurou.kodriver.core.acewindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.core.acewindowsdata.datasource.AceWindowsGraphicsSharedMemorySource
import kurou.kodriver.core.acewindowsdata.mapper.AceWindowsMapper
import kurou.kodriver.core.windowssharedmemory.datasource.convertOnDefaultDispatcher
import kurou.kodriver.domain.acewindows.model.AceWindowsMyBestLapData
import kurou.kodriver.domain.acewindows.repository.AceWindowsMyBestLapRepository

internal class AceWindowsMyBestLapRepositoryImpl(
    private val source: AceWindowsGraphicsSharedMemorySource,
) : AceWindowsMyBestLapRepository {
    override fun myBestLapStream(): Flow<AceWindowsMyBestLapData> =
        source.bufferFlow.map { AceWindowsMapper.mapBestLapTime(it) }.convertOnDefaultDispatcher()
}
