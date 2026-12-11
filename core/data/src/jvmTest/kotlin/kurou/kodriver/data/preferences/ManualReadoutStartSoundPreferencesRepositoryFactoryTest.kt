package kurou.kodriver.data.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ManualReadoutStartSoundPreferencesRepositoryFactoryTest {
    private val tempDir = Files.createTempDirectory("kodriver_manual_readout_start_sound_factory_test").toFile()

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `デフォルト値はfalse`() =
        runTest {
            val repository = createManualReadoutStartSoundPreferencesRepository(tempDir.absolutePath)

            assertFalse(repository.observeManualReadoutStartSoundEnabled().first())
        }

    @Test
    fun `保存した値を読み出せる`() =
        runTest {
            val repository = createManualReadoutStartSoundPreferencesRepository(tempDir.absolutePath)
            repository.saveManualReadoutStartSoundEnabled(true)

            assertTrue(repository.observeManualReadoutStartSoundEnabled().first())
        }
}
