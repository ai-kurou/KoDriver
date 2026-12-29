package kurou.kodriver.core.acewindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.core.acewindowsdata.datasource.AceWindowsGraphicsSharedMemorySource
import kurou.kodriver.core.acewindowsdata.mapper.AceWindowsMapper
import kurou.kodriver.core.windowssharedmemory.datasource.convertOnDefaultDispatcher
import kurou.kodriver.core.windowssharedmemory.datasource.peakAbsoluteValue
import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import kurou.kodriver.domain.acewindows.repository.AceWindowsFfbClippingRepository
import kotlin.time.TimeSource

internal class AceWindowsFfbClippingRepositoryImpl(
    private val source: AceWindowsGraphicsSharedMemorySource,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) : AceWindowsFfbClippingRepository {
    // 配信の間隔は bufferFlow のまま、前回の配信以降に短い間隔で読み取った値も含めた絶対値の最大を配信する。
    override fun ffbClippingStream(): Flow<AceWindowsFfbClippingData> =
        source.bufferFlow
            .peakAbsoluteValue(source.ffbStrengthSampleFlow, timeSource, source.pollingIntervalMs) {
                AceWindowsMapper.mapFfbClipping(it).ffbStrength
            }.map { AceWindowsFfbClippingData(it) }
            .convertOnDefaultDispatcher()
}
