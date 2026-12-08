package kurou.kodriver.core.acrwindowsdata

import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryReader
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal fun acrBuffer(): ByteBuffer = ByteBuffer.allocate(976).order(ByteOrder.LITTLE_ENDIAN)

internal class FakeSharedMemoryReader(
    private val openResult: Boolean = true,
    private val buffer: ByteBuffer? = acrBuffer(),
) : SharedMemoryReader {
    private var opened = false
    var closeCount = 0

    override fun open(): Boolean {
        opened = openResult
        return openResult
    }

    override fun readBuffer(): ByteBuffer? = if (opened) buffer else null

    override fun isOpen(): Boolean = opened

    override fun close() {
        closeCount++
        opened = false
    }
}
