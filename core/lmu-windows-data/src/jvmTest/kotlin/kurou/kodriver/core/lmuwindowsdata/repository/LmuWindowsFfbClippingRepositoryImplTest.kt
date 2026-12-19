package kurou.kodriver.core.lmuwindowsdata.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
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
