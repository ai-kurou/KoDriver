package kurou.kodriver.core.lmuwindowsdata.repository

import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryReader
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicInteger

internal class FakeStaticSharedMemoryReader(
    private val buffer: ByteBuffer,
    initialOpen: Boolean = true,
    private val openResult: Boolean = true,
) : SharedMemoryReader {
    val readCount = AtomicInteger()
    val openCount = AtomicInteger()
    private var opened = initialOpen

    @Volatile
    var closeCalled = false

    override fun open(): Boolean {
        openCount.incrementAndGet()
        opened = openResult
        return openResult
    }

    override fun readBuffer(): ByteBuffer? {
        readCount.incrementAndGet()
        return if (opened) buffer.duplicate() else null
    }

    override fun isOpen(): Boolean = opened

    override fun close() {
        closeCalled = true
        opened = false
    }
}
