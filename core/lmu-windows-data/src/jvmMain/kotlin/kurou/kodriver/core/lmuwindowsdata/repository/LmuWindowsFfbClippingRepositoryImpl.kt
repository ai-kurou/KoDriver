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
    // telemetryBufferFlow はプレイヤー車両の経過時間で重複を除くため、車両がない間は更新を落とす。FFBTorque は車両に依存しないので bufferFlow を使う。
    override fun ffbClippingStream(): Flow<LmuWindowsFfbClippingData> =
        source.bufferFlow.map { LmuWindowsMapper.mapFfbClipping(it) }.convertOnDefaultDispatcher()
}
