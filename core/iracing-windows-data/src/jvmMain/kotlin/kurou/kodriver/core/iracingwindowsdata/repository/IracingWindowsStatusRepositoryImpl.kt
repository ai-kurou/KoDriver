package kurou.kodriver.core.iracingwindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.iracingwindowsdata.datasource.IracingWindowsSharedMemorySource
import kurou.kodriver.core.iracingwindowsdata.mapper.IracingWindowsMapper
import kurou.kodriver.core.iracingwindowsdata.parser.IracingWindowsLayoutParser
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository

internal class IracingWindowsStatusRepositoryImpl(
    private val source: IracingWindowsSharedMemorySource,
) : IracingWindowsStatusRepository {
    // パーサは状態（変数表）を持つので、この Repository 専用の1つを使う。変換は購読の数によらず1回だけ行われる。
    private val parser = IracingWindowsLayoutParser()
    private val statusFlow =
        source.sharedMappedFlow { buffer -> parser.parse(buffer)?.let(IracingWindowsMapper::mapStatus) }

    override fun statusStream(): Flow<IracingWindowsStatusData> = statusFlow

    override suspend fun isConnected(): Boolean = source.isConnected()
}
