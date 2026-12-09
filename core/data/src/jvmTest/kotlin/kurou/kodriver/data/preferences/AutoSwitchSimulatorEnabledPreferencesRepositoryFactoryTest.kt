package kurou.kodriver.data.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AutoSwitchSimulatorEnabledPreferencesRepositoryFactoryTest {
    private val tempDir = Files.createTempDirectory("kodriver_auto_switch_simulator_enabled_factory_test").toFile()

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `デフォルト値はtrue`() =
        runTest {
            val repository = createAutoSwitchSimulatorEnabledPreferencesRepository(tempDir.absolutePath)

            assertTrue(repository.observeAutoSwitchSimulatorEnabled().first())
        }

    @Test
    fun `保存した値を読み出せる`() =
        runTest {
            val repository = createAutoSwitchSimulatorEnabledPreferencesRepository(tempDir.absolutePath)
            repository.saveAutoSwitchSimulatorEnabled(false)

            assertFalse(repository.observeAutoSwitchSimulatorEnabled().first())
        }
}
