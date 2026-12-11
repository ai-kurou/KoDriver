package kurou.kodriver.core.acrwindowsdata

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressurePreferencesRepository
import kotlin.test.Test

class AcrWindowsAutoReadoutSettingsResetterTest {
    private val brakeTemperatureRepository: AcrWindowsBrakeTemperaturePreferencesRepository = mockk()
    private val tyrePressureRepository: AcrWindowsTyrePressurePreferencesRepository = mockk()
    private val remainingDistanceRepository: AcrWindowsRemainingDistancePreferencesRepository = mockk()

    @Test
    fun `ブレーキ温度とタイヤ空気圧と残り距離の設定を初期化する`() =
        runTest {
            coEvery { brakeTemperatureRepository.resetToDefault() } returns Unit
            coEvery { tyrePressureRepository.resetToDefault() } returns Unit
            coEvery { remainingDistanceRepository.resetToDefault() } returns Unit

            AcrWindowsAutoReadoutSettingsResetter(
                brakeTemperatureRepository,
                tyrePressureRepository,
                remainingDistanceRepository,
            ).resetToDefault()

            coVerify(exactly = 1) { brakeTemperatureRepository.resetToDefault() }
            coVerify(exactly = 1) { tyrePressureRepository.resetToDefault() }
            coVerify(exactly = 1) { remainingDistanceRepository.resetToDefault() }
            confirmVerified(brakeTemperatureRepository, tyrePressureRepository, remainingDistanceRepository)
        }
}
