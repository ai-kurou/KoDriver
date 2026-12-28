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
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentPointTarget
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalCoroutinesApi::class)
class IracingWindowsIncidentPointPreferencesRepositoryImplTest {
    private val tempDir = Files.createTempDirectory("kodriver_incident_point_preferences_test").toFile()
    private val dataStoreScope = CoroutineScope(UnconfinedTestDispatcher())
    private val dataStore =
        DataStoreFactory.create(
            serializer = IncidentPointPreferencesSerializer,
            scope = dataStoreScope,
            produceFile = { tempDir.resolve("test.pb") },
        )
    private val repository = IracingWindowsIncidentPointPreferencesRepositoryImpl(dataStore)

    @AfterTest
    fun tearDown() {
        runBlocking { dataStoreScope.coroutineContext.job.cancelAndJoin() }
        tempDir.deleteRecursively()
    }

    @Test
    fun `readoutText の初期値は 既定文言`() =
        runTest {
            assertEquals(IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT, repository.observeReadoutText().first())
        }

    @Test
    fun `saveReadoutText で保存した値を observeReadoutText で取得できる`() =
        runTest {
            repository.saveReadoutText("更新{points}")
            assertEquals("更新{points}", repository.observeReadoutText().first())
        }

    @Test
    fun `saveReadoutText を複数回呼ぶと最後の値で上書きされる`() =
        runTest {
            repository.saveReadoutText("更新{points}")
            repository.saveReadoutText(IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT)
            assertEquals(IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT, repository.observeReadoutText().first())
        }

    @Test
    fun `対象は既定がチームで保存した値を取得でき未知の値は既定に戻す`() =
        runTest {
            assertEquals(IracingWindowsIncidentPointTarget.TEAM, repository.observeTarget().first())
            repository.saveTarget(IracingWindowsIncidentPointTarget.MY)
            assertEquals(IracingWindowsIncidentPointTarget.MY, repository.observeTarget().first())
            dataStore.updateData { it.copy(target = "UNKNOWN") }
            assertEquals(IracingWindowsIncidentPointTarget.TEAM, repository.observeTarget().first())
        }

    @Test
    fun `保存した設定をすべて既定値に戻せる`() =
        runTest {
            val defaultReadoutText = repository.observeReadoutText().first()

            repository.saveReadoutText("変更した文言")

            assertNotEquals(IncidentPointPreferencesSerializer.defaultValue, dataStore.data.first())
            repository.resetToDefault()

            assertEquals(IncidentPointPreferencesSerializer.defaultValue, dataStore.data.first())
            assertEquals(defaultReadoutText, repository.observeReadoutText().first())
        }
}
