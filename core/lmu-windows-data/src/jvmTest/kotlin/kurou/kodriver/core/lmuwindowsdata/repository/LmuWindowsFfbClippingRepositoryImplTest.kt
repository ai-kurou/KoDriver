package kurou.kodriver.core.lmuwindowsdata.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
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
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

class LmuWindowsFfbClippingRepositoryImplTest {
    @Test
    fun `プレイヤー車両がなくても共有メモリのFFBTorqueをemitし、スコアリング時刻が進めば変化を続けてemitする`() =
        runBlocking {
            val reader = ControlledFfbMemoryReader(initialTorque = -0.5f)
            val source = source(reader, pollingIntervalMs = 1L)
            val values = Channel<LmuWindowsFfbClippingData>(Channel.UNLIMITED)

            withTimeout(TIMEOUT_MS) {
                val job =
                    launch {
                        LmuWindowsFfbClippingRepositoryImpl(source = source).ffbClippingStream().collect {
                            values.send(it)
                        }
                    }
                assertEquals(LmuWindowsFfbClippingData(-0.5f), values.receive())
                reader.awaitSamples(1.0f)
                reader.scoringEt = 2.0

                assertEquals(LmuWindowsFfbClippingData(1.0f), values.receive())
                job.cancelAndJoin()
            }
        }

    @Test
    fun `配信の間に一瞬現れた絶対値の最大のFFBTorqueを次の配信に含め、古い値は含めない`() =
        runBlocking {
            val reader = ControlledFfbMemoryReader(initialTorque = 0.2f)
            val source = source(reader, pollingIntervalMs = 200L)
            val timeSource = TestTimeSource()
            val values = Channel<LmuWindowsFfbClippingData>(Channel.UNLIMITED)

            withTimeout(TIMEOUT_MS) {
                val job =
                    launch {
                        LmuWindowsFfbClippingRepositoryImpl(source, timeSource).ffbClippingStream().collect {
                            values.send(it)
                        }
                    }
                assertEquals(LmuWindowsFfbClippingData(0.2f), values.receive())
                // 次の配信より前に、クリッピング、非有限値、小さい値の順に読み取らせる。
                listOf(-1.0f, Float.NaN, 0.3f).forEach { reader.awaitSamples(it) }
                reader.scoringEt = 2.0
                assertEquals(LmuWindowsFfbClippingData(-1.0f), values.receive())

                // 読み取った後に時間が経ってから配信された場合は、そのときの値だけにする。
                listOf(1.0f, 0.1f).forEach { reader.awaitSamples(it) }
                timeSource += 1.seconds
                reader.scoringEt = 3.0
                assertEquals(LmuWindowsFfbClippingData(0.1f), values.receive())
                job.cancelAndJoin()
            }
        }

    private fun source(
        reader: SharedMemoryReader,
        pollingIntervalMs: Long,
    ) = LmuWindowsSharedMemorySource(
        pollingIntervalMs = { pollingIntervalMs },
        reconnectIntervalMs = 1L,
        ffbSamplingIntervalMs = 1L,
        reader = reader,
        scope = CoroutineScope(SupervisorJob()),
    )

    private companion object {
        const val TIMEOUT_MS = 5_000L
    }
}

private class ControlledFfbMemoryReader(
    initialTorque: Float,
) : SharedMemoryReader {
    @Volatile
    private var torque = initialTorque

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
