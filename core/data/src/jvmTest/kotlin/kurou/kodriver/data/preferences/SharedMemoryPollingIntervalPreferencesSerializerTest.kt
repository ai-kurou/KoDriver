package kurou.kodriver.data.preferences

import kotlinx.coroutines.test.runTest
import java.io.ByteArrayInputStream
import kotlin.test.Test
import kotlin.test.assertEquals

class SharedMemoryPollingIntervalPreferencesSerializerTest {
    @Test
    fun `間隔を持たないデータは既定の100msで復元する`() =
        runTest {
            val result = SharedMemoryPollingIntervalPreferencesSerializer.readFrom(ByteArrayInputStream(ByteArray(0)))

            assertEquals(100L, result.intervalMs)
        }
}
