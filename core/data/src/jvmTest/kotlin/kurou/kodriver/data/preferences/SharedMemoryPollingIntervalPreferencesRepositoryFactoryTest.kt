package kurou.kodriver.data.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SharedMemoryPollingIntervalPreferencesRepositoryFactoryTest {
    private val tempDir =
        Files.createTempDirectory("kodriver_shared_memory_polling_interval_repository_factory_test").toFile()

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `既定値は100msで保存した間隔を読み出せる`() =
        runTest {
            val repository = createSharedMemoryPollingIntervalPreferencesRepository(tempDir.absolutePath)
            assertEquals(100L, repository.intervalMs().first())

            repository.saveIntervalMs(25L)

            assertEquals(25L, repository.intervalMs().first())
        }
}
