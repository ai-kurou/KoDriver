package kurou.kodriver.core.windowssharedmemory.datasource

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicInteger

class FakeWindowsSharedMemoryReader(
    initialOpen: Boolean = false,
    openResults: List<Boolean> = listOf(true),
    private val bufferSize: Int,
    private val returnNullBuffer: Boolean = false,
    private val configureBuffer: (ByteBuffer) -> Unit = {},
) : SharedMemoryReader {
    val readCount = AtomicInteger()
    val openCount = AtomicInteger()
    private var opened = initialOpen
    private val remainingOpenResults = ArrayDeque(openResults)

    @Volatile
    var closeCalled = false
    var openCallCount = 0
        private set

    override fun open(): Boolean {
        openCount.incrementAndGet()
        openCallCount++
        opened = remainingOpenResults.removeFirstOrNull() ?: false
        return opened
    }

    override fun readBuffer(): ByteBuffer? {
        readCount.incrementAndGet()
        return if (opened && !returnNullBuffer) {
            ByteBuffer.allocate(bufferSize).order(ByteOrder.LITTLE_ENDIAN).also(configureBuffer)
        } else {
            null
        }
    }

    override fun isOpen(): Boolean = opened

    override fun close() {
        closeCalled = true
        opened = false
    }
}
