package kurou.kodriver.core.lmuwindowsdata.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_LATERAL_THRESHOLD_METERS_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_LONGITUDINAL_THRESHOLD_METERS_DEFAULT
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsVehicleApproachThresholdsPreferencesRepositoryFactoryTest {
    private val tempDir =
        Files
            .createTempDirectory("kodriver_lmu_windows_vehicle_approach_thresholds_preferences_repository_factory_test")
            .toFile()

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `デフォルト値は縦方向5m・横方向5m`() =
        runTest {
            val repository = createLmuWindowsVehicleApproachThresholdsPreferencesRepository(tempDir.absolutePath)

            assertEquals(
                LMU_WINDOWS_VEHICLE_APPROACH_LONGITUDINAL_THRESHOLD_METERS_DEFAULT,
                repository.observeLongitudinalThresholdMeters().first(),
            )
            assertEquals(
                LMU_WINDOWS_VEHICLE_APPROACH_LATERAL_THRESHOLD_METERS_DEFAULT,
                repository.observeLateralThresholdMeters().first(),
            )
        }

    @Test
    fun `保存した閾値を縦横独立に読み出せる`() =
        runTest {
            listOf(0.5 to 3.5, 0.3 to 4.0).forEachIndexed { index, (longitudinal, lateral) ->
                val directory = tempDir.resolve("case$index").apply { mkdirs() }
                val repository = createLmuWindowsVehicleApproachThresholdsPreferencesRepository(directory.absolutePath)

                repository.saveLongitudinalThresholdMeters(longitudinal)
                repository.saveLateralThresholdMeters(lateral)

                assertEquals(longitudinal, repository.observeLongitudinalThresholdMeters().first())
                assertEquals(lateral, repository.observeLateralThresholdMeters().first())
            }
        }
}
