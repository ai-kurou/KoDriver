package kurou.kodriver.core.acewindowsdata.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kurou.kodriver.core.acewindowsdata.datasource.AceWindowsGraphicsSharedMemorySource
import kurou.kodriver.core.windowssharedmemory.datasource.FakeWindowsSharedMemoryReader
import kotlin.test.Test
import kotlin.test.assertEquals

class AceWindowsFuelRepositoryImplTest {
    private fun makeSource(
        reader: FakeWindowsSharedMemoryReader,
        pollingIntervalMs: Long = 1L,
    ) = AceWindowsGraphicsSharedMemorySource(
        pollingIntervalMs = { pollingIntervalMs },
        reconnectIntervalMs = 1L,
        reader = reader,
        scope = CoroutineScope(SupervisorJob()),
    )

    @Test
    fun `reader が open 済みのときデータを emit する`() =
        runTest {
            val fake = FakeWindowsSharedMemoryReader(initialOpen = true, bufferSize = 8_192)
            val repo = AceWindowsFuelRepositoryImpl(source = makeSource(fake))

            repo.fuelStream().first()
        }

    @Test
    fun `reader が open できるかどうかを isConnected として返す`() =
        runTest {
            listOf(true, false).forEach { opened ->
                val fake = FakeWindowsSharedMemoryReader(openResults = listOf(opened), bufferSize = 8_192)
                val repo = AceWindowsFuelRepositoryImpl(source = makeSource(fake))

                assertEquals(opened, repo.isConnected(), "open結果=$opened")
            }
        }
}
