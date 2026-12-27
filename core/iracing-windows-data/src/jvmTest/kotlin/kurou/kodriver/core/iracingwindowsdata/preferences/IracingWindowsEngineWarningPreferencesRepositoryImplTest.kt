package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.registerIracingWindowsReadoutItemKeys
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsEngineWarningPreferencesRepositoryImplTest {
    private val tempDir =
        Files.createTempDirectory("kodriver_iracing_windows_engine_warning_preferences_test").toFile()
    private val repository = createIracingWindowsEngineWarningPreferencesRepository(tempDir.absolutePath)

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `有効状態と種類ごとの文言を保存して読み出し既定値に戻せる`() =
        runTest {
            registerIracingWindowsReadoutItemKeys()
            val key = IracingWindowsReadoutItemKey.EngineWarning.OilPressure
            val defaultTexts =
                IracingWindowsEngineWarningType.entries.associateWith { repository.observeReadoutText(it).first() }
            assertEquals(emptyMap(), repository.observeEnabledStates().first())
            assertEquals(listOf("水温警告", "燃圧警告", "油圧警告", "油温警告"), defaultTexts.values.toList())

            repository.saveEnabledState(key, false)
            IracingWindowsEngineWarningType.entries.forEach { repository.saveReadoutText(it, "変更 ${it.name}") }

            assertEquals(mapOf<ReadoutItemKey, Boolean>(key to false), repository.observeEnabledStates().first())
            IracingWindowsEngineWarningType.entries.forEach {
                assertEquals("変更 ${it.name}", repository.observeReadoutText(it).first())
            }

            repository.resetToDefault()

            assertEquals(emptyMap(), repository.observeEnabledStates().first())
            IracingWindowsEngineWarningType.entries.forEach {
                assertEquals(defaultTexts.getValue(it), repository.observeReadoutText(it).first())
            }
        }
}
