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
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.registerIracingWindowsReadoutItemKeys
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class IracingWindowsFlagPreferencesRepositoryImplTest {
    @BeforeTest
    fun setUp() {
        registerIracingWindowsReadoutItemKeys()
    }

    private val tempDir = Files.createTempDirectory("kodriver_iracing_flag_prefs_test").toFile()
    private val dataStoreScope = CoroutineScope(UnconfinedTestDispatcher())
    private val dataStore =
        DataStoreFactory.create(
            serializer = IracingWindowsFlagPreferencesSerializer,
            scope = dataStoreScope,
            produceFile = { tempDir.resolve("test.pb") },
        )
    private val repository = IracingWindowsFlagPreferencesRepositoryImpl(dataStore)

    @AfterTest
    fun tearDown() {
        runBlocking { dataStoreScope.coroutineContext.job.cancelAndJoin() }
        tempDir.deleteRecursively()
    }

    @Test
    fun `初期値は空Mapで保存した値を独立して返し上書きで更新される`() =
        runTest {
            assertTrue(repository.observeFlagEnabledStates().first().isEmpty())

            repository.saveFlagEnabledState(IracingWindowsReadoutItemKey.Flag.BlueFlag, true)
            repository.saveFlagEnabledState(IracingWindowsReadoutItemKey.Flag.YellowFlag, false)
            repository.saveFlagEnabledState(IracingWindowsReadoutItemKey.Flag.BlueFlag, false)

            assertEquals(
                mapOf<ReadoutItemKey, Boolean>(
                    IracingWindowsReadoutItemKey.Flag.BlueFlag to false,
                    IracingWindowsReadoutItemKey.Flag.YellowFlag to false,
                ),
                repository.observeFlagEnabledStates().first(),
            )
        }

    @Test
    fun `保存した設定を既定値に戻せる`() =
        runTest {
            repository.saveFlagEnabledState(IracingWindowsReadoutItemKey.Flag.BlueFlag, false)
            assertNotEquals(IracingWindowsFlagPreferencesSerializer.defaultValue, dataStore.data.first())

            repository.resetToDefault()

            assertEquals(IracingWindowsFlagPreferencesSerializer.defaultValue, dataStore.data.first())
            assertTrue(repository.observeFlagEnabledStates().first().isEmpty())
        }
}
