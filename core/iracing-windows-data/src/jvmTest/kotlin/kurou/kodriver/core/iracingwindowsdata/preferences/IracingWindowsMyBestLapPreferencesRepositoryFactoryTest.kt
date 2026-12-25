package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsMyBestLapPreferencesRepositoryFactoryTest {
    private val tempDir =
        Files
            .createTempDirectory("kodriver_my_best_lap_preferences_repository_factory_test")
            .toFile()

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `保存した readoutText を読み出せる`() =
        runTest {
            val repository = createIracingWindowsMyBestLapPreferencesRepository(tempDir.absolutePath)

            repository.saveReadoutText("更新{laptime}")

            assertEquals("更新{laptime}", repository.observeReadoutText().first())
        }
}
