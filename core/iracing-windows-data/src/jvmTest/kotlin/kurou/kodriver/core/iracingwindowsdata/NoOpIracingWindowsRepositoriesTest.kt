package kurou.kodriver.core.iracingwindowsdata

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class NoOpIracingWindowsRepositoriesTest {
    @Test
    fun `何も流さず未接続を返す`() =
        runTest {
            val statusRepository = NoOpIracingWindowsStatusRepository()

            assertEquals(emptyList(), statusRepository.statusStream().toList())
            assertFalse(statusRepository.isConnected())
            assertEquals(emptyList(), NoOpIracingWindowsTelemetryRepository().telemetryStream().toList())
        }
}
