package kurou.kodriver.core.lmuwindowsdata.preferences

import androidx.datastore.core.DataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_PIT_TIMING_FUEL_IMMINENT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_PIT_TIMING_FUEL_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_IMMINENT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_IMMINENT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_READOUT_TEXT_DEFAULT
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class LmuWindowsPitTimingReadoutTextPreferencesRepositoryImplTest {
    private val tempDir = Files.createTempDirectory("kodriver_lmu_windows_pit_timing_preferences_test").toFile()
    private val dataStoreScope = CoroutineScope(UnconfinedTestDispatcher())
    private val pitTimingDataStore =
        DataStoreFactory.create(
            serializer = LmuWindowsPitTimingPreferencesSerializer,
            scope = dataStoreScope,
            produceFile = { tempDir.resolve("pit_timing.pb") },
        )
    private val repository = LmuWindowsPitTimingReadoutTextPreferencesRepositoryImpl(pitTimingDataStore)

    @AfterTest
    fun tearDown() {
        runBlocking { dataStoreScope.coroutineContext.job.cancelAndJoin() }
        tempDir.deleteRecursively()
    }

    @Test
    fun `各読み上げ文言の既定値と保存した空文字や文言を取得できる`() =
        runTest {
            listOf(
                Triple<suspend (String) -> Unit, () -> Flow<String>, String>(
                    repository::saveVirtualEnergyReadoutText,
                    repository::observeVirtualEnergyReadoutText,
                    LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_READOUT_TEXT_DEFAULT,
                ),
                Triple(
                    repository::saveVirtualEnergyImminentReadoutText,
                    repository::observeVirtualEnergyImminentReadoutText,
                    LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_IMMINENT_READOUT_TEXT_DEFAULT,
                ),
                Triple(
                    repository::saveTyreWearReadoutText,
                    repository::observeTyreWearReadoutText,
                    LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_READOUT_TEXT_DEFAULT,
                ),
                Triple(
                    repository::saveFuelReadoutText,
                    repository::observeFuelReadoutText,
                    LMU_WINDOWS_PIT_TIMING_FUEL_READOUT_TEXT_DEFAULT,
                ),
                Triple(
                    repository::saveTyreWearImminentReadoutText,
                    repository::observeTyreWearImminentReadoutText,
                    LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_IMMINENT_READOUT_TEXT_DEFAULT,
                ),
                Triple(
                    repository::saveFuelImminentReadoutText,
                    repository::observeFuelImminentReadoutText,
                    LMU_WINDOWS_PIT_TIMING_FUEL_IMMINENT_READOUT_TEXT_DEFAULT,
                ),
            ).forEach { (save, observe, default) ->
                assertEquals(default, observe().first())
                listOf("", " ", "残り{laps}周").forEach { text ->
                    save(text)
                    assertEquals(text, observe().first())
                }
            }
        }
}
