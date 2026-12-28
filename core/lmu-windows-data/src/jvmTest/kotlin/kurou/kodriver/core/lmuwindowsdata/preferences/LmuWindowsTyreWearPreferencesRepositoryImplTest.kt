package kurou.kodriver.core.lmuwindowsdata.preferences

import androidx.datastore.core.DataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_TYRE_WEAR_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_TYRE_WEAR_THRESHOLD_PERCENT_DEFAULT
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalCoroutinesApi::class)
class LmuWindowsTyreWearPreferencesRepositoryImplTest {
    private val tempDir =
        Files.createTempDirectory("kodriver_lmu_windows_tyre_wear_preferences_test").toFile()
    private val dataStoreScope = CoroutineScope(UnconfinedTestDispatcher())
    private val dataStore =
        DataStoreFactory.create(
            serializer = LmuWindowsTyreWearPreferencesSerializer,
            scope = dataStoreScope,
            produceFile = { tempDir.resolve("test.pb") },
        )
    private val repository = LmuWindowsTyreWearPreferencesRepositoryImpl(dataStore)

    @AfterTest
    fun tearDown() {
        runBlocking { dataStoreScope.coroutineContext.job.cancelAndJoin() }
        tempDir.deleteRecursively()
    }

    @Test
    fun `thresholdPercent の初期値は 30`() =
        runTest {
            assertEquals(
                LMU_WINDOWS_TYRE_WEAR_THRESHOLD_PERCENT_DEFAULT,
                repository.observeThresholdPercent().first(),
            )
        }

    @Test
    fun `saveThresholdPercent を複数回呼ぶと最後の値で上書きされる`() =
        runTest {
            repository.saveThresholdPercent(80)
            repository.saveThresholdPercent(50)
            assertEquals(50, repository.observeThresholdPercent().first())
        }

    @Test
    fun `文言の既定値と保存した空文字や文言を取得できる`() =
        runTest {
            assertEquals(
                LMU_WINDOWS_TYRE_WEAR_READOUT_TEXT_DEFAULT,
                repository.observeReadoutText().first(),
            )
            repository.saveThresholdPercent(50)
            listOf("残量{percent}%", "", " ", "タイヤ警告").forEach { text ->
                repository.saveReadoutText(text)
                assertEquals(text, repository.observeReadoutText().first())
                assertEquals(50, repository.observeThresholdPercent().first())
            }
            repository.saveThresholdPercent(80)
            assertEquals("タイヤ警告", repository.observeReadoutText().first())
        }

    @Test
    fun `保存した設定をすべて既定値に戻せる`() =
        runTest {
            val defaultThresholdPercent = repository.observeThresholdPercent().first()
            val defaultReadoutText = repository.observeReadoutText().first()

            repository.saveThresholdPercent(7)
            repository.saveReadoutText("変更した文言")

            assertNotEquals(LmuWindowsTyreWearPreferencesSerializer.defaultValue, dataStore.data.first())
            repository.resetToDefault()

            assertEquals(LmuWindowsTyreWearPreferencesSerializer.defaultValue, dataStore.data.first())
            assertEquals(defaultThresholdPercent, repository.observeThresholdPercent().first())
            assertEquals(defaultReadoutText, repository.observeReadoutText().first())
        }
}
