package kurou.kodriver.core.windowssharedmemory.datasource

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import java.nio.ByteBuffer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

@OptIn(ExperimentalCoroutinesApi::class)
class PeakAbsoluteValueTest {
    @Test
    fun `前回の配信以降の絶対値の最大を配信し、古い値は含めない`() =
        runTest(UnconfinedTestDispatcher()) {
            val buffers = Channel<ByteBuffer>()
            val samples = MutableSharedFlow<Float>()
            val timeSource = TestTimeSource()
            val values = mutableListOf<Float>()
            val job =
                launch {
                    buffers
                        .consumeAsFlow()
                        .peakAbsoluteValue(samples, timeSource, { 100L }) { it.getFloat(0) }
                        .collect { values.add(it) }
                }

            suspend fun emitBuffer(value: Float) = buffers.send(ByteBuffer.allocate(4).putFloat(0, value))

            emitBuffer(0.2f)
            listOf(Float.NaN, -1.0f, Float.NaN, 0.5f).forEach { samples.emit(it) }
            emitBuffer(0.3f)
            emitBuffer(Float.NaN)
            samples.emit(1.0f)
            timeSource += 1.seconds
            emitBuffer(0.1f)
            samples.emit(1.0f)
            timeSource += 1.seconds
            samples.emit(0.4f)
            emitBuffer(0.1f)
            job.cancel()

            assertEquals(listOf(0.2f, -1.0f, Float.NaN, 0.1f, 0.4f), values)
        }

    @Test
    fun `ポーリング間隔の2倍までの値はピークに含める`() =
        runTest(UnconfinedTestDispatcher()) {
            val buffers = Channel<ByteBuffer>()
            val samples = MutableSharedFlow<Float>()
            val timeSource = TestTimeSource()
            val values = mutableListOf<Float>()
            val job =
                launch {
                    buffers
                        .consumeAsFlow()
                        .peakAbsoluteValue(samples, timeSource, { 500L }) { 0.1f }
                        .collect { values.add(it) }
                }

            listOf(1_000, 1_001).forEach { ageMs ->
                samples.emit(1.0f)
                timeSource += ageMs.milliseconds
                buffers.send(ByteBuffer.allocate(4))
            }
            job.cancel()

            assertEquals(listOf(1.0f, 0.1f), values)
        }

    @Test
    fun `下流が止まっている間はピーク値を溜めない`() =
        runTest(UnconfinedTestDispatcher()) {
            val buffers = Channel<ByteBuffer>()
            var accepted = 0
            val job =
                launch {
                    buffers
                        .consumeAsFlow()
                        .peakAbsoluteValue(emptyFlow(), TestTimeSource(), { 100L }) { 0f }
                        .collect { awaitCancellation() }
                }
            val producer =
                launch {
                    repeat(5) {
                        buffers.send(ByteBuffer.allocate(4))
                        accepted++
                    }
                }

            // 下流が受け取った1件と、配信で待っている1件だけが読み込まれる。
            assertEquals(2, accepted)
            producer.cancel()
            job.cancel()
        }
}
