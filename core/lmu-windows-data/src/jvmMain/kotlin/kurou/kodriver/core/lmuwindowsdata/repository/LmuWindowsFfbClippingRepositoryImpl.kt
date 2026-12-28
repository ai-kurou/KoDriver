package kurou.kodriver.core.lmuwindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kurou.kodriver.core.lmuwindowsdata.datasource.LmuWindowsSharedMemorySource
import kurou.kodriver.core.lmuwindowsdata.mapper.LmuWindowsMapper
import kurou.kodriver.core.windowssharedmemory.datasource.convertOnDefaultDispatcher
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFfbClippingRepository
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

internal class LmuWindowsFfbClippingRepositoryImpl(
    private val source: LmuWindowsSharedMemorySource,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) : LmuWindowsFfbClippingRepository {
    // telemetryBufferFlow はプレイヤー車両の経過時間で重複を除くため、車両がない間は更新を落とす。FFBTorque は車両に依存しないので bufferFlow を使う。
    // 配信の間隔は bufferFlow のまま、前回の配信以降に短い間隔で読み取った値も含めた絶対値の最大を配信する。
    override fun ffbClippingStream(): Flow<LmuWindowsFfbClippingData> =
        channelFlow {
            val samples = ConcurrentLinkedQueue<Sample>()
            launch {
                source.ffbTorqueSampleFlow.collect { torque ->
                    samples.add(Sample(torque, timeSource.markNow()))
                    // 配信がない間に溜まり続けないよう、古いサンプルはここでも捨てる。
                    // 配信側も同じキューから取り出すため、先頭を確認してから取り出すと有効な値を捨てることがある。
                    samples.removeIf { it.isExpired() }
                }
            }
            source.bufferFlow.collect { buffer ->
                var peak: Float? = null
                while (true) {
                    val sample = samples.poll() ?: break
                    // ポーズや切断の前に読み取った値を、再開後の配信に混ぜない。
                    if (!sample.isExpired()) peak = largerTorque(peak, sample.torque)
                }
                val current = LmuWindowsMapper.mapFfbClipping(buffer).ffbTorque
                send(LmuWindowsFfbClippingData(largerTorque(peak, current)))
            }
        }.convertOnDefaultDispatcher()

    private fun Sample.isExpired(): Boolean = readAt.elapsedNow() > MAX_SAMPLE_AGE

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

    private class Sample(
        val torque: Float,
        val readAt: TimeMark,
    )

    private companion object {
        // bufferFlow のポーリング間隔の2倍。これより古い値は、配信が止まっていた間のものとみなす。
        val MAX_SAMPLE_AGE = 200.milliseconds
    }
}
