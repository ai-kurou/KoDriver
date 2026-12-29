package kurou.kodriver.core.lmuwindowsdata.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsTyreWearPreferencesRepositoryFactoryTest {
    private val tempDir =
        Files
            .createTempDirectory(
                "kodriver_lmu_windows_tyre_wear_preferences_repository_factory_test",
            ).toFile()

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `保存した thresholdPercent を読み出せる`() =
        runTest {
            val repository = createLmuWindowsTyreWearPreferencesRepository(tempDir.absolutePath)

            repository.saveThresholdPercent(30)

            assertEquals(30, repository.observeThresholdPercent().first())
        }
}
