package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagReadoutTextKey
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.registerIracingWindowsReadoutItemKeys
import java.nio.file.Files
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsPreferencesRepositoryFactoryTest {
    @BeforeTest
    fun setUp() {
        registerIracingWindowsReadoutItemKeys()
    }

    @Test
    fun `フラッグの有効状態と文言を保存して取得できる`() =
        runTest {
            val tempDir = Files.createTempDirectory("kodriver_iracing_pref_factory_test").toFile()
            try {
                val flags = createIracingWindowsFlagPreferencesRepository(tempDir.absolutePath)
                val texts = createIracingWindowsFlagReadoutTextPreferencesRepository(tempDir.absolutePath)

                flags.saveFlagEnabledState(IracingWindowsReadoutItemKey.Flag.BlueFlag, false)
                texts.saveText(IracingWindowsFlagReadoutTextKey.BLUE, "ブルー")

                assertEquals(
                    mapOf<ReadoutItemKey, Boolean>(IracingWindowsReadoutItemKey.Flag.BlueFlag to false),
                    flags.observeFlagEnabledStates().first(),
                )
                assertEquals("ブルー", texts.observeText(IracingWindowsFlagReadoutTextKey.BLUE).first())
            } finally {
                tempDir.deleteRecursively()
            }
        }
}
