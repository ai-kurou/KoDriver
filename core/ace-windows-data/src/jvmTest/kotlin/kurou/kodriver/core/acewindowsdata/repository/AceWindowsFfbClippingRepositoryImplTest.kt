package kurou.kodriver.core.acewindowsdata.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kurou.kodriver.core.acewindowsdata.datasource.AceWindowsGraphicsSharedMemorySource
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryReader
import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.TestTimeSource

class AceWindowsFfbClippingRepositoryImplTest {
    @Test
    fun `配信の間に一瞬現れたFFB強度を次の配信に含める`() =
        runBlocking {
            val reader = ControlledFfbReader()
            val source =
                AceWindowsGraphicsSharedMemorySource(
                    pollingIntervalMs = { 200L },
                    reconnectIntervalMs = 1L,
                    ffbSamplingIntervalMs = 1L,
                    reader = reader,
                    scope = CoroutineScope(SupervisorJob()),
                )
            val values = Channel<AceWindowsFfbClippingData>(Channel.UNLIMITED)

            withTimeout(TIMEOUT_MS) {
                val job =
                    launch {
                        // 時間を進めないことで、読み取った値が期限切れにならないようにする。
                        AceWindowsFfbClippingRepositoryImpl(source, TestTimeSource()).ffbClippingStream().collect {
                            values.send(it)
                        }
                    }
                assertEquals(AceWindowsFfbClippingData(0.2f), values.receive())
                listOf(-1.0f, 0.3f).forEach { reader.awaitSamples(it) }
                reader.packetId = 2

                assertEquals(AceWindowsFfbClippingData(-1.0f), values.receive())
                job.cancelAndJoin()
            }
        }

    private companion object {
        const val TIMEOUT_MS = 5_000L
    }
}

private class ControlledFfbReader : SharedMemoryReader {
    @Volatile
    private var strength = 0.2f

    @Volatile
    var packetId = 1

    private val reads = AtomicInteger()

    @Volatile
    private var opened = false

    /** 指定した値へ切り替え、その値が数回読み取られるまで待つ。 */
    suspend fun awaitSamples(value: Float) {
        strength = value
        val target = reads.get() + 3
        while (reads.get() < target) delay(1)
    }

    override fun open(): Boolean {
        opened = true
        return true
    }

    override fun readBuffer(): ByteBuffer? {
        if (!opened) return null
        val buffer = ByteBuffer.allocate(8_192).order(ByteOrder.LITTLE_ENDIAN)
        buffer.putInt(0, packetId)
        buffer.putFloat(96, strength)
        reads.incrementAndGet()
        return buffer
    }

    override fun isOpen(): Boolean = opened

    override fun close() {
        opened = false
    }
}
