package kurou.kodriver.core.acewindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.core.acewindowsdata.datasource.AceWindowsGraphicsSharedMemorySource
import kurou.kodriver.core.acewindowsdata.mapper.AceWindowsMapper
import kurou.kodriver.core.windowssharedmemory.datasource.convertOnDefaultDispatcher
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagData
import kurou.kodriver.domain.acewindows.repository.AceWindowsFlagRepository

internal class AceWindowsFlagRepositoryImpl(
    private val source: AceWindowsGraphicsSharedMemorySource,
) : AceWindowsFlagRepository {
    override fun flagStream(): Flow<AceWindowsFlagData> =
        source.bufferFlow
            .map {
                AceWindowsMapper.mapFlag(it)
            }.convertOnDefaultDispatcher()
}
