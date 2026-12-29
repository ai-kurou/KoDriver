package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsIncidentPointPreferencesRepositoryFactoryTest {
    private val tempDir =
        Files
            .createTempDirectory("kodriver_incident_point_preferences_repository_factory_test")
            .toFile()

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `保存した readoutText を読み出せる`() =
        runTest {
            val repository = createIracingWindowsIncidentPointPreferencesRepository(tempDir.absolutePath)

            repository.saveReadoutText("更新{points}")

            assertEquals("更新{points}", repository.observeReadoutText().first())
        }
}
