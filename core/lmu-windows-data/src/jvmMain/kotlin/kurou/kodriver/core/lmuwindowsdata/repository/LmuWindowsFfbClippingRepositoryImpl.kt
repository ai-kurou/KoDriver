package kurou.kodriver.core.lmuwindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kurou.kodriver.core.lmuwindowsdata.datasource.LmuWindowsSharedMemorySource
import kurou.kodriver.core.lmuwindowsdata.mapper.LmuWindowsMapper
import kurou.kodriver.core.windowssharedmemory.datasource.convertOnDefaultDispatcher
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFfbClippingRepository
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.abs

internal class LmuWindowsFfbClippingRepositoryImpl(
    private val source: LmuWindowsSharedMemorySource,
) : LmuWindowsFfbClippingRepository {
    // telemetryBufferFlow はプレイヤー車両の経過時間で重複を除くため、車両がない間は更新を落とす。FFBTorque は車両に依存しないので bufferFlow を使う。
    // 配信の間隔は bufferFlow のまま、前回の配信以降に短い間隔で読み取った値も含めた絶対値の最大を配信する。
    override fun ffbClippingStream(): Flow<LmuWindowsFfbClippingData> =
        channelFlow {
            val peak = AtomicReference<Float?>(null)
            launch {
                source.ffbTorqueSampleFlow.collect { sample -> peak.getAndUpdate { largerTorque(it, sample) } }
            }
            source.bufferFlow.collect { buffer ->
                val current = LmuWindowsMapper.mapFfbClipping(buffer).ffbTorque
                send(LmuWindowsFfbClippingData(largerTorque(peak.getAndSet(null), current)))
            }
        }.convertOnDefaultDispatcher()

    // 非有限値は、他に値がない場合だけ残す。
    private fun largerTorque(
        previous: Float?,
        next: Float,
    ): Float =
        when {
            previous == null || !previous.isFinite() -> next
            next.isFinite() && abs(next) > abs(previous) -> next
            else -> previous
        }
}
