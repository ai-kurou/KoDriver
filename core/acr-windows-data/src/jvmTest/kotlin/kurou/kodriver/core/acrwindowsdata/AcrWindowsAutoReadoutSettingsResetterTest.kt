package kurou.kodriver.core.acrwindowsdata

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository
import kotlin.test.Test

class AcrWindowsAutoReadoutSettingsResetterTest {
    private val brakeTemperatureRepository: AcrWindowsBrakeTemperaturePreferencesRepository = mockk()

    @Test
    fun `ブレーキ温度の設定を初期化する`() =
        runTest {
            coEvery { brakeTemperatureRepository.resetToDefault() } returns Unit

            AcrWindowsAutoReadoutSettingsResetter(brakeTemperatureRepository).resetToDefault()

            coVerify(exactly = 1) { brakeTemperatureRepository.resetToDefault() }
            confirmVerified(brakeTemperatureRepository)
        }
}
