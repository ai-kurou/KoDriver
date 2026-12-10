package kurou.kodriver.core.acrwindowsdata.datasource

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import kurou.kodriver.core.acrwindowsdata.FakeSharedMemoryReader
import kurou.kodriver.core.acrwindowsdata.acrBuffer
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsSharedMemorySourceTest {
    private fun makeSource(
        reader: FakeSharedMemoryReader,
        currentTimeMs: () -> Long = { 0L },
    ) = AcrWindowsSharedMemorySource(
        block = AcrWindowsSharedMemoryBlock.PHYSICS,
        scope = CoroutineScope(SupervisorJob()),
        readerFactory = { _, _ -> reader },
        currentTimeMs = currentTimeMs,
    )

    @Test
    fun `reader はブロックごとの共有メモリ名とサイズで作られる`() {
        val created = mutableListOf<Pair<String, Int>>()

        AcrWindowsSharedMemoryBlock.entries.forEach { block ->
            AcrWindowsSharedMemorySource(
                block = block,
                scope = CoroutineScope(SupervisorJob()),
                readerFactory = { name, size ->
                    created += name to size
                    FakeSharedMemoryReader()
                },
            )
        }

        assertEquals(
            listOf("Local\\acpmf_physics" to 800, "Local\\acpmf_graphics" to 976, "Local\\acpmf_static" to 528),
            created,
        )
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
    fun `isConnected は packetId が閾値以上変化しないと false を返し再び変化すると true を返す`() =
        runBlocking {
            var now = 0L
            val buffer = acrBuffer()
            val source = makeSource(FakeSharedMemoryReader(buffer = buffer)) { now }
            buffer.putInt(0, 1)

            assertEquals(true, source.isConnected())
            now = 2_999L
            assertEquals(true, source.isConnected())
            now = 3_000L
            assertEquals(false, source.isConnected())
            buffer.putInt(0, 2)
            assertEquals(true, source.isConnected())
        }
}
