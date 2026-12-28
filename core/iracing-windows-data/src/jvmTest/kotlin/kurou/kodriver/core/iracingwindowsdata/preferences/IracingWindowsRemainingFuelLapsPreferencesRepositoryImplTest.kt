package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalCoroutinesApi::class)
class IracingWindowsRemainingFuelLapsPreferencesRepositoryImplTest {
    private val tempDir =
        Files.createTempDirectory("kodriver_iracing_windows_remaining_fuel_laps_preferences_test").toFile()
    private val dataStoreScope = CoroutineScope(UnconfinedTestDispatcher())
    private val dataStore =
        DataStoreFactory.create(
            serializer = IracingWindowsRemainingFuelLapsPreferencesSerializer,
            scope = dataStoreScope,
            produceFile = { tempDir.resolve("test.pb") },
        )
    private val repository = IracingWindowsRemainingFuelLapsPreferencesRepositoryImpl(dataStore)

    @AfterTest
    fun tearDown() {
        runBlocking { dataStoreScope.coroutineContext.job.cancelAndJoin() }
        tempDir.deleteRecursively()
    }

    @Test
    fun `閾値と文言は既定値から上書き保存でき既定値に戻せる`() =
        runTest {
            assertEquals(3, repository.observeThresholdLaps().first())
            assertEquals("燃料は残り約{laps}周", repository.observeReadoutText().first())
            assertEquals("燃料は残り1周未満", repository.observeEmptyReadoutText().first())

            repository.saveThresholdLaps(5)
            repository.saveReadoutText("あと{laps}周")
            repository.saveEmptyReadoutText("")

            assertEquals(5, repository.observeThresholdLaps().first())
            assertEquals("あと{laps}周", repository.observeReadoutText().first())
            assertEquals("", repository.observeEmptyReadoutText().first())
            assertNotEquals(IracingWindowsRemainingFuelLapsPreferencesSerializer.defaultValue, dataStore.data.first())

            repository.resetToDefault()

            assertEquals(IracingWindowsRemainingFuelLapsPreferencesSerializer.defaultValue, dataStore.data.first())
        }
}
