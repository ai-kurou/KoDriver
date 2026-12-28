package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsRemainingFuelLapsPreferencesRepositoryFactoryTest {
    private val tempDir =
        Files
            .createTempDirectory(
                "kodriver_iracing_windows_remaining_fuel_laps_preferences_repository_factory_test",
            ).toFile()

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `保存した thresholdLaps を読み出せる`() =
        runTest {
            val repository = createIracingWindowsRemainingFuelLapsPreferencesRepository(tempDir.absolutePath)

            repository.saveThresholdLaps(5)

            assertEquals(5, repository.observeThresholdLaps().first())
        }
}
