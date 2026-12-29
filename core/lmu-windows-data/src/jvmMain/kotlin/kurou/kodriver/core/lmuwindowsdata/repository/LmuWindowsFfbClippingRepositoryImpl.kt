package kurou.kodriver.core.lmuwindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.core.lmuwindowsdata.datasource.LmuWindowsSharedMemorySource
import kurou.kodriver.core.lmuwindowsdata.mapper.LmuWindowsMapper
import kurou.kodriver.core.windowssharedmemory.datasource.convertOnDefaultDispatcher
import kurou.kodriver.core.windowssharedmemory.datasource.peakAbsoluteValue
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFfbClippingRepository
import kotlin.time.TimeSource

internal class LmuWindowsFfbClippingRepositoryImpl(
    private val source: LmuWindowsSharedMemorySource,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) : LmuWindowsFfbClippingRepository {
    // telemetryBufferFlow はプレイヤー車両の経過時間で重複を除くため、車両がない間は更新を落とす。FFBTorque は車両に依存しないので bufferFlow を使う。
    // 配信の間隔は bufferFlow のまま、前回の配信以降に短い間隔で読み取った値も含めた絶対値の最大を配信する。
    override fun ffbClippingStream(): Flow<LmuWindowsFfbClippingData> =
        source.bufferFlow
            .peakAbsoluteValue(source.ffbTorqueSampleFlow, timeSource, source.pollingIntervalMs) {
                LmuWindowsMapper.mapFfbClipping(it).ffbTorque
            }.map { LmuWindowsFfbClippingData(it) }
            .convertOnDefaultDispatcher()
}
