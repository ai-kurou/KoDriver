package kurou.kodriver.core.acewindowsdata.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class AceWindowsRemainingFuelLapsPreferencesRepositoryFactoryTest {
    private val tempDir =
        Files
            .createTempDirectory(
                "kodriver_ace_windows_remaining_fuel_laps_preferences_repository_factory_test",
            ).toFile()

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `保存した燃料残り周回数を読み出せる`() =
        runTest {
            val repository =
                createAceWindowsRemainingFuelLapsPreferencesRepository(
                    directory = tempDir.absolutePath,
                )

            repository.saveThresholdLaps(5)

            assertEquals(5, repository.observeThresholdLaps().first())
        }
}
