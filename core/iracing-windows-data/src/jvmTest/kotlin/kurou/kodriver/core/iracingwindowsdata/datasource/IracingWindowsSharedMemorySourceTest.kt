package kurou.kodriver.core.iracingwindowsdata.datasource

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import kurou.kodriver.core.iracingwindowsdata.FakeSharedMemoryReader
import kurou.kodriver.core.iracingwindowsdata.iracingTelemetryMemory
import kurou.kodriver.core.iracingwindowsdata.parser.HEADER_OFFSET_VAR_BUF
import kurou.kodriver.core.iracingwindowsdata.parser.VAR_BUF_OFFSET_TICK_COUNT
import kurou.kodriver.core.iracingwindowsdata.parser.VAR_BUF_STRIDE
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsSharedMemorySourceTest {
    private fun makeSource(
        reader: FakeSharedMemoryReader,
        currentTimeMs: () -> Long = { 0L },
    ) = IracingWindowsSharedMemorySource(
        scope = CoroutineScope(SupervisorJob()),
        readerFactory = { _, _ -> reader },
        currentTimeMs = currentTimeMs,
    )

    @Test
    fun `reader は iRacing の共有メモリ名とサイズで作られる`() {
        val created = mutableListOf<Pair<String, Int>>()

        IracingWindowsSharedMemorySource(
            scope = CoroutineScope(SupervisorJob()),
            readerFactory = { name, size ->
                created += name to size
                FakeSharedMemoryReader()
            },
        )

        assertEquals(listOf("Local\\IRSDKMemMapFileName" to 1164 * 1024), created)
    }

    @Test
    fun `isConnected は開けない場合と読み取れない場合に false を返す`() =
        runBlocking {
            listOf(
                FakeSharedMemoryReader(openResult = false),
                FakeSharedMemoryReader(buffer = null),
            ).forEach { reader ->
                assertEquals(false, makeSource(reader).isConnected())
                assertEquals(1, reader.closeCount)
            }
        }

    @Test
    fun `isConnected は接続ビットが立っていない間は tickCount が進んでいても false を返す`() =
        runBlocking {
            val source = makeSource(FakeSharedMemoryReader(buffer = iracingTelemetryMemory(status = 0)))

            assertEquals(false, source.isConnected())
        }

    @Test
    fun `isConnected は tickCount が閾値以上変化しないと false を返し再び変化すると true を返す`() =
        runBlocking {
            var now = 0L
            val memory = iracingTelemetryMemory(tickCounts = listOf(1, 2, 3, 4))
            val source = makeSource(FakeSharedMemoryReader(buffer = memory)) { now }

            assertEquals(true, source.isConnected())
            now = 2_999L
            assertEquals(true, source.isConnected())
            now = 3_000L
            assertEquals(false, source.isConnected())
            memory.putInt(HEADER_OFFSET_VAR_BUF + 3 * VAR_BUF_STRIDE + VAR_BUF_OFFSET_TICK_COUNT, 5)
            assertEquals(true, source.isConnected())
        }
}
