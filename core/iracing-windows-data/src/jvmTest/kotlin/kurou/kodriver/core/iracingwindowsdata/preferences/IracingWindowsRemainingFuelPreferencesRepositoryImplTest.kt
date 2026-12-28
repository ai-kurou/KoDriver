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
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_READOUT_TEXT_DEFAULT
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalCoroutinesApi::class)
class IracingWindowsRemainingFuelPreferencesRepositoryImplTest {
    private val tempDir =
        Files.createTempDirectory("kodriver_iracing_windows_remaining_fuel_preferences_test").toFile()
    private val dataStoreScope = CoroutineScope(UnconfinedTestDispatcher())
    private val dataStore =
        DataStoreFactory.create(
            serializer = IracingWindowsRemainingFuelPreferencesSerializer,
            scope = dataStoreScope,
            produceFile = { tempDir.resolve("test.pb") },
        )
    private val repository = IracingWindowsRemainingFuelPreferencesRepositoryImpl(dataStore)

    @AfterTest
    fun tearDown() {
        runBlocking { dataStoreScope.coroutineContext.job.cancelAndJoin() }
        tempDir.deleteRecursively()
    }

    @Test
    fun `thresholdPercent の初期値は 30`() =
        runTest {
            assertEquals(30, repository.observeThresholdPercent().first())
        }

    @Test
    fun `saveThresholdPercent を複数回呼ぶと最後の値で上書きされる`() =
        runTest {
            repository.saveThresholdPercent(80)
            repository.saveThresholdPercent(50)
            assertEquals(50, repository.observeThresholdPercent().first())
        }

    @Test
    fun `文言の初期値は既定値で保存と空欄の上書きは閾値を維持する`() =
        runTest {
            assertEquals(IRACING_WINDOWS_REMAINING_FUEL_READOUT_TEXT_DEFAULT, repository.observeReadoutText().first())
            repository.saveThresholdPercent(45)
            repository.saveReadoutText("残り{percent}%")
            assertEquals("残り{percent}%", repository.observeReadoutText().first())
            repository.saveReadoutText("")
            assertEquals("", repository.observeReadoutText().first())
            assertEquals(45, repository.observeThresholdPercent().first())
            repository.saveThresholdPercent(60)
            assertEquals("", repository.observeReadoutText().first())
        }

    @Test
    fun `保存した設定をすべて既定値に戻せる`() =
        runTest {
            val defaultThresholdPercent = repository.observeThresholdPercent().first()
            val defaultReadoutText = repository.observeReadoutText().first()

            repository.saveThresholdPercent(7)
            repository.saveReadoutText("変更した文言")

            assertNotEquals(IracingWindowsRemainingFuelPreferencesSerializer.defaultValue, dataStore.data.first())
            repository.resetToDefault()

            assertEquals(IracingWindowsRemainingFuelPreferencesSerializer.defaultValue, dataStore.data.first())
            assertEquals(defaultThresholdPercent, repository.observeThresholdPercent().first())
            assertEquals(defaultReadoutText, repository.observeReadoutText().first())
        }
}
