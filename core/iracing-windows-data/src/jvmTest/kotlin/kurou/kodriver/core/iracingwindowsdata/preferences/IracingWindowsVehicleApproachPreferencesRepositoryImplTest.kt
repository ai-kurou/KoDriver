package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKeyRegistry
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.SimulatorReadoutSpec
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsVehicleApproachPreferencesRepositoryImplTest {
    // 車両接近のキーは一覧への公開まで登録されないため、保存値を復元できるようここで登録する。
    @BeforeTest
    fun setUp() {
        ReadoutItemKeyRegistry.register(
            SimulatorReadoutSpec(
                simulator = Simulator.IracingWindows,
                keys = listOf(IracingWindowsReadoutItemKey.VehicleApproach.Sustained),
                defaultAutoReadoutOrder = emptyList(),
            ),
        )
    }

    private val tempDir = Files.createTempDirectory("kodriver_iracing_approach_prefs_test").toFile()

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `有効状態と継続秒数と1周目スキップを保存して既定値に戻せる`() =
        runTest {
            val repository = createIracingWindowsVehicleApproachPreferencesRepository(tempDir.absolutePath)
            val key: ReadoutItemKey = IracingWindowsReadoutItemKey.VehicleApproach.Sustained
            assertEquals(emptyMap(), repository.observeEnabledStates().first())
            assertEquals(7, repository.observeSustainedDurationSeconds().first())

            assertEquals(true, repository.observeSkipFirstLap().first())

            repository.saveEnabledState(key, true)
            repository.saveSkipFirstLap(false)
            repository.saveSustainedDurationSeconds(5)

            assertEquals(mapOf(key to true), repository.observeEnabledStates().first())
            assertEquals(5, repository.observeSustainedDurationSeconds().first())
            assertEquals(false, repository.observeSkipFirstLap().first())

            repository.resetToDefault()

            assertEquals(emptyMap(), repository.observeEnabledStates().first())
            assertEquals(7, repository.observeSustainedDurationSeconds().first())
            assertEquals(true, repository.observeSkipFirstLap().first())
        }

    @Test
    fun `文言は状況ごとに独立して保存し既定値に戻せる`() =
        runTest {
            val repository = createIracingWindowsVehicleApproachReadoutTextPreferencesRepository(tempDir.absolutePath)
            val keys = IracingWindowsVehicleApproachReadoutTextKey.entries
            val defaults = listOf("カーレフト", "カーライト", "スリーワイド", "キープライト", "キープレフト")
            assertEquals(defaults, keys.map { repository.observeText(it).first() })

            keys.forEach { repository.saveText(it, it.name) }

            assertEquals(keys.map { it.name }, keys.map { repository.observeText(it).first() })

            repository.resetToDefault()

            assertEquals(defaults, keys.map { repository.observeText(it).first() })
        }
}
