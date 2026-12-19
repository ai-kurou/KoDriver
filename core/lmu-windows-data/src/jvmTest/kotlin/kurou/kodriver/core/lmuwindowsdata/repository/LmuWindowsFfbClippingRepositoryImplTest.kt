package kurou.kodriver.core.lmuwindowsdata.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kurou.kodriver.core.lmuwindowsdata.datasource.LmuWindowsSharedMemorySource
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryReader
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import java.nio.ByteBuffer
import java.nio.ByteOrder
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
                    reader = FakeFfbMemoryReader(buffer),
                    scope = CoroutineScope(SupervisorJob()),
                )

            val result = LmuWindowsFfbClippingRepositoryImpl(source = source).ffbClippingStream().first()

            assertEquals(LmuWindowsFfbClippingData(-1.0f), result)
        }

    private companion object {
        const val OFF_GENERIC_FFB_TORQUE = 68
        const val BUFFER_SIZE = 135_000
    }
}

private class FakeFfbMemoryReader(
    private val buffer: ByteBuffer,
) : SharedMemoryReader {
    private var opened = false

    override fun open(): Boolean {
        opened = true
        return true
    }

    override fun readBuffer(): ByteBuffer? =
        if (opened) ByteBuffer.wrap(buffer.array().copyOf()).order(ByteOrder.LITTLE_ENDIAN) else null

    override fun isOpen(): Boolean = opened

    override fun close() {
        opened = false
    }
}
