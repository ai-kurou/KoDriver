package kurou.kodriver.core.windowssharedmemory.datasource

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import java.nio.ByteBuffer
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

// ポーリング間隔が短くても、シミュレーター側の更新が遅い場合に値を捨てないための下限。
private val MIN_SAMPLE_AGE = 200.milliseconds

/**
 * バッファを受け取るたびに、そのバッファの値 [current] と、前回の配信以降に [samples] で届いた値のうち
 * 絶対値が最大のものを配信する。ポーリングより短い間隔で読み取った [samples] で、一瞬だけ現れる値を拾う。
 * [samples] から受け取って、[pollingIntervalMs] の2倍（最低 200ms）を超えた値は、配信が止まっていた間のものとみなして捨てる。ポーズ中も同じ値を読み取り続ける場合は新しい値とみなすため、
 * 再開後の最初の配信に含まれることがある。非有限値は、他に値がない場合だけ残す。
 * 下流が止まっている間に古い配信が溜まらないよう、配信はバッファしない。
 */
public fun Flow<ByteBuffer>.peakAbsoluteValue(
    samples: Flow<Float>,
    timeSource: TimeSource,
    pollingIntervalMs: () -> Long,
    current: (ByteBuffer) -> Float,
): Flow<Float> =
    channelFlow {
        val pending = ConcurrentLinkedQueue<Sample>()

        fun Sample.isExpired(): Boolean =
            readAt.elapsedNow() > maxOf(MIN_SAMPLE_AGE, (pollingIntervalMs() * 2).milliseconds)
        launch {
            samples.collect { value ->
                pending.add(Sample(value, timeSource.markNow()))
                // 配信がない間に溜まり続けないよう、古いサンプルはここでも捨てる。
                // 配信側も同じキューから取り出すため、先頭を確認してから取り出すと有効な値を捨てることがある。
                pending.removeIf { it.isExpired() }
            }
        }
        collect { buffer ->
            var peak: Float? = null
            while (true) {
                val sample = pending.poll() ?: break
                if (!sample.isExpired()) peak = largerAbsolute(peak, sample.value)
            }
            send(largerAbsolute(peak, current(buffer)))
        }
    }.buffer(Channel.RENDEZVOUS)

private class Sample(
    val value: Float,
    val readAt: TimeMark,
)

private fun largerAbsolute(
    previous: Float?,
    next: Float,
): Float =
    when {
        previous == null || !previous.isFinite() -> next
        next.isFinite() && abs(next) > abs(previous) -> next
        else -> previous
    }
