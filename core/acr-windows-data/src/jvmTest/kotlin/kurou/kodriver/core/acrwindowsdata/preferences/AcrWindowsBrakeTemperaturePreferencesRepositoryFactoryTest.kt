package kurou.kodriver.core.acrwindowsdata.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_BRAKE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.model.Celsius
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsBrakeTemperaturePreferencesRepositoryFactoryTest {
    private val tempDir = Files.createTempDirectory("kodriver_ace_brake_temperature_repository_factory_test").toFile()

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `デフォルト値は600度`() =
        runTest {
            val repository =
                createAcrWindowsBrakeTemperaturePreferencesRepository(
                    directory = tempDir.absolutePath,
                )

            assertEquals(
                ACR_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT,
                repository.observeHighThresholdCelsius().first(),
            )
        }

    @Test
    fun `保存した高温閾値を読み出せる`() =
        runTest {
            val repository =
                createAcrWindowsBrakeTemperaturePreferencesRepository(
                    directory = tempDir.absolutePath,
                )

            repository.saveHighThresholdCelsius(Celsius(900))

            assertEquals(Celsius(900), repository.observeHighThresholdCelsius().first())
        }

    @Test
    fun `Factoryで作成したRepositoryから文言を監視保存できる`() =
        runTest {
            val repository =
                createAcrWindowsBrakeTemperaturePreferencesRepository(
                    directory = tempDir.absolutePath,
                )
            assertEquals(
                ACR_WINDOWS_BRAKE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT,
                repository.observeOverheatReadoutText().first(),
            )
            repository.saveOverheatReadoutText("注意{celsius}度")
            assertEquals("注意{celsius}度", repository.observeOverheatReadoutText().first())
        }
}
