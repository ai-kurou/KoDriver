package kurou.kodriver.data.preferences

import androidx.datastore.core.DataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kurou.kodriver.data.CoreManualReadoutSettingsResetter
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalCoroutinesApi::class)
class CoreManualReadoutSettingsResetterDataStoreTest {
    private val tempDir = Files.createTempDirectory("manual_readout_reset_test").toFile()
    private val dataStoreScope = CoroutineScope(UnconfinedTestDispatcher())
    private val lmuDataStore = createSetDataStore("lmu.pb")
    private val aceDataStore = createSetDataStore("ace.pb")
    private val gt7DataStore = createSetDataStore("gt7.pb")
    private val playButtonDataStore =
        DataStoreFactory.create(
            serializer = ManualReadoutPlayButtonLayoutPreferencesSerializer,
            scope = dataStoreScope,
            produceFile = { tempDir.resolve("playButton.pb") },
        )
    private val startSoundDataStore =
        DataStoreFactory.create(
            serializer = ManualReadoutStartSoundPreferencesSerializer,
            scope = dataStoreScope,
            produceFile = { tempDir.resolve("startSound.pb") },
        )
    private val resetter =
        CoreManualReadoutSettingsResetter(
            manualReadoutSetPreferencesRepositories =
                listOf(lmuDataStore, aceDataStore, gt7DataStore).map { ManualReadoutSetPreferencesRepositoryImpl(it) },
            manualReadoutPlayButtonLayoutEnabledPreferencesRepository =
                ManualReadoutPlayButtonLayoutPreferencesRepositoryImpl(playButtonDataStore),
            manualReadoutStartSoundEnabledPreferencesRepository =
                ManualReadoutStartSoundPreferencesRepositoryImpl(startSoundDataStore),
        )

    @AfterTest
    fun tearDown() {
        runBlocking { dataStoreScope.coroutineContext.job.cancelAndJoin() }
        tempDir.deleteRecursively()
    }

    @Test
    fun `全対象のDataStoreを既定値へ戻す`() =
        runTest {
            val sets = listOf(ManualReadoutSetPreference("set-1"))
            listOf(lmuDataStore, aceDataStore, gt7DataStore).forEach { store ->
                store.updateData { it.copy(sets = sets) }
            }
            playButtonDataStore.updateData { it.copy(enabled = !it.enabled) }
            startSoundDataStore.updateData { it.copy(enabled = !it.enabled) }

            listOf(lmuDataStore, aceDataStore, gt7DataStore).forEach {
                assertNotEquals(ManualReadoutSetPreferencesSerializer.defaultValue, it.data.first())
            }
            val playButtonDefault = ManualReadoutPlayButtonLayoutPreferencesSerializer.defaultValue
            assertNotEquals(playButtonDefault, playButtonDataStore.data.first())
            val startSoundDefault = ManualReadoutStartSoundPreferencesSerializer.defaultValue
            assertNotEquals(startSoundDefault, startSoundDataStore.data.first())

            resetter.resetToDefault()

            listOf(lmuDataStore, aceDataStore, gt7DataStore).forEach {
                assertEquals(ManualReadoutSetPreferencesSerializer.defaultValue, it.data.first())
            }
            assertEquals(playButtonDefault, playButtonDataStore.data.first())
            assertEquals(startSoundDefault, startSoundDataStore.data.first())
        }

    private fun createSetDataStore(fileName: String) =
        DataStoreFactory.create(
            serializer = ManualReadoutSetPreferencesSerializer,
            scope = dataStoreScope,
            produceFile = { tempDir.resolve(fileName) },
        )
}
