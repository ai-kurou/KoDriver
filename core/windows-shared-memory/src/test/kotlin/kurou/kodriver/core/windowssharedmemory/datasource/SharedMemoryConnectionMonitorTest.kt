package kurou.kodriver.core.windowssharedmemory.datasource

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SharedMemoryConnectionMonitorTest {
    private fun makeMonitor(
        reader: SharedMemoryReader,
        currentTimeMs: () -> Long = monotonicTimeMs(),
    ) = SharedMemoryConnectionMonitor(
        pollingSource =
            SharedMemoryPollingSource(
                reader = reader,
                pollingIntervalMs = { 1L },
                reconnectIntervalMs = 1L,
                changeKey = { it.getInt(0) },
                scope = CoroutineScope(SupervisorJob()),
            ),
        staleThresholdMillis = 1_000L,
        readKey = { it.getInt(0) },
        currentTimeMs = currentTimeMs,
    )

    @Test
    fun `開けない場合と読み取れない場合は false を返す`() =
        runBlocking {
            val cases =
                listOf(
                    FakeWindowsSharedMemoryReader(openResults = listOf(false), bufferSize = 4),
                    FakeWindowsSharedMemoryReader(openResults = listOf(true), bufferSize = 4, returnNullBuffer = true),
                )
            cases.forEach { reader ->
                assertEquals(false, makeMonitor(reader).isConnected())
                assertTrue(reader.closeCalled)
            }
        }

    @Test
    fun `キーが閾値以上変化しないと false を返し再び変化すると true を返す`() =
        runBlocking {
            var packetId = 1
            var now = 0L
            val reader =
                FakeWindowsSharedMemoryReader(
                    openResults = List(10) { true },
                    bufferSize = 4,
                    configureBuffer = { it.putInt(0, packetId) },
                )
            val monitor = makeMonitor(reader) { now }

            assertEquals(true, monitor.isConnected())
            now = 999L
            assertEquals(true, monitor.isConnected())
            now = 1_000L
            assertEquals(false, monitor.isConnected())
            packetId = 2
            assertEquals(true, monitor.isConnected())
        }

    @Test
    fun `既定の時刻は単調増加する`() {
        val time = monotonicTimeMs()
        val first = time()
        assertTrue(time() >= first)
    }
}
