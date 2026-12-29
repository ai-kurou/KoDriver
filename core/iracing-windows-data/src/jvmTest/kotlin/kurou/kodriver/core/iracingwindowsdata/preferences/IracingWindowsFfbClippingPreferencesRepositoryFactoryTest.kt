package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsFfbClippingPreferencesRepositoryFactoryTest {
    private val tempDir =
        Files
            .createTempDirectory("kodriver_ffb_clipping_preferences_repository_factory_test")
            .toFile()

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `保存した readoutText を読み出せる`() =
        runTest {
            val repository = createIracingWindowsFfbClippingPreferencesRepository(tempDir.absolutePath)

            repository.saveReadoutText("通知")

            assertEquals("通知", repository.observeReadoutText().first())
        }
}
