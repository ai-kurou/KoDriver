package kurou.kodriver.core.lmuwindowsdata.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kurou.kodriver.core.lmuwindowsdata.datasource.LmuWindowsSharedMemorySource
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryReader
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsFfbClippingRepositoryImplTest {
    @Test
    fun `プレイヤー車両がなくても共有メモリのFFBTorqueをemitする`() =
        runBlocking {
            val buffer = ByteBuffer.allocate(BUFFER_SIZE).order(ByteOrder.LITTLE_ENDIAN)
            buffer.putFloat(OFF_GENERIC_FFB_TORQUE, -1.0f)
            val source =
                LmuWindowsSharedMemorySource(
                    pollingIntervalMs = 1L,
                    reconnectIntervalMs = 1L,
                    reader = FakeFfbMemoryReader(listOf(buffer)),
                    scope = CoroutineScope(SupervisorJob()),
                )

            val result = LmuWindowsFfbClippingRepositoryImpl(source = source).ffbClippingStream().first()

            assertEquals(LmuWindowsFfbClippingData(-1.0f), result)
        }

    @Test
    fun `プレイヤー車両がなくてもスコアリング時刻が進めばFFBTorqueの変化を続けてemitする`() =
        runBlocking {
            val frames =
                listOf(0.5f to 1.0, 1.0f to 2.0).map { (torque, scoringEt) ->
                    ByteBuffer.allocate(BUFFER_SIZE).order(ByteOrder.LITTLE_ENDIAN).apply {
                        putFloat(OFF_GENERIC_FFB_TORQUE, torque)
                        putDouble(OFF_SCORING_ET, scoringEt)
                    }
                }
            val source =
                LmuWindowsSharedMemorySource(
                    pollingIntervalMs = 1L,
                    reconnectIntervalMs = 1L,
                    reader = FakeFfbMemoryReader(frames),
                    scope = CoroutineScope(SupervisorJob()),
                )

            val result =
                withTimeout(TIMEOUT_MS) {
                    LmuWindowsFfbClippingRepositoryImpl(source = source).ffbClippingStream().take(2).toList()
                }

            assertEquals(listOf(LmuWindowsFfbClippingData(0.5f), LmuWindowsFfbClippingData(1.0f)), result)
        }

    @Test
    fun `配信の間に一瞬現れた絶対値の最大のFFBTorqueを次の配信に含める`() =
        runBlocking {
            val reader = ControlledFfbMemoryReader()
            val source =
                LmuWindowsSharedMemorySource(
                    pollingIntervalMs = 200L,
                    reconnectIntervalMs = 1L,
                    ffbSamplingIntervalMs = 1L,
                    reader = reader,
                    scope = CoroutineScope(SupervisorJob()),
                )
            val values = Channel<LmuWindowsFfbClippingData>(Channel.UNLIMITED)

            withTimeout(TIMEOUT_MS) {
                val job =
                    launch {
                        LmuWindowsFfbClippingRepositoryImpl(source = source).ffbClippingStream().collect {
                            values.send(it)
                        }
                    }
                assertEquals(LmuWindowsFfbClippingData(0.2f), values.receive())
                // 次の配信より前に、クリッピング、非有限値、小さい値の順に読み取らせる。
                listOf(-1.0f, Float.NaN, 0.3f).forEach { reader.awaitSamples(it) }
                reader.scoringEt = 2.0

                assertEquals(LmuWindowsFfbClippingData(-1.0f), values.receive())
                job.cancelAndJoin()
            }
        }

    private companion object {
        const val OFF_GENERIC_FFB_TORQUE = 68
        const val OFF_SCORING_ET = 1632 + 68
        const val TIMEOUT_MS = 5_000L
        const val BUFFER_SIZE = 135_000
    }
}

private class FakeFfbMemoryReader(
    private val frames: List<ByteBuffer>,
) : SharedMemoryReader {
    private var opened = false
    private var index = 0

    override fun open(): Boolean {
        opened = true
        return true
    }

    // 全フレームを順に返し、最後のフレームは繰り返し返す。
    override fun readBuffer(): ByteBuffer? {
        if (!opened) return null
        val frame = frames[minOf(index++, frames.lastIndex)]
        return ByteBuffer.wrap(frame.array().copyOf()).order(ByteOrder.LITTLE_ENDIAN)
    }

    override fun isOpen(): Boolean = opened

    override fun close() {
        opened = false
    }
}

private class ControlledFfbMemoryReader : SharedMemoryReader {
    @Volatile
    private var torque = 0.2f

    @Volatile
    var scoringEt = 1.0

    private val reads = AtomicInteger()

    @Volatile
    private var opened = false

    /** 指定した値へ切り替え、その値が数回読み取られるまで待つ。 */
    suspend fun awaitSamples(value: Float) {
        torque = value
        val target = reads.get() + 3
        while (reads.get() < target) delay(1)
    }

    override fun open(): Boolean {
        opened = true
        return true
    }

    override fun readBuffer(): ByteBuffer? {
        if (!opened) return null
        val buffer = ByteBuffer.allocate(135_000).order(ByteOrder.LITTLE_ENDIAN)
        buffer.putFloat(68, torque)
        buffer.putDouble(1632 + 68, scoringEt)
        reads.incrementAndGet()
        return buffer
    }

    override fun isOpen(): Boolean = opened

    override fun close() {
        opened = false
    }
}
