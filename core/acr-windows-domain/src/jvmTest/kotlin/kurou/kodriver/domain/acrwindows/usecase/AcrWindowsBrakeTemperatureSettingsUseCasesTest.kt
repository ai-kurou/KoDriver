package kurou.kodriver.domain.acrwindows.usecase

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Celsius
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsBrakeTemperatureSettingsUseCasesTest {
    private val repository: AcrWindowsBrakeTemperaturePreferencesRepository = mockk()

    @Test
    fun `閾値と文言の観測と有効状態と閾値の保存をRepositoryへ委譲する`() =
        runTest {
            val key = AcrWindowsReadoutItemKey.BrakeTemperature.OverheatWarning
            every { repository.observeHighThresholdCelsius() } returns flowOf(Celsius(700))
            every { repository.observeOverheatReadoutText() } returns flowOf("過熱")
            coEvery { repository.saveEnabledState(key, false) } returns Unit
            coEvery { repository.saveHighThresholdCelsius(Celsius(900)) } returns Unit

            assertEquals(Celsius(700), ObserveAcrWindowsBrakeTemperatureHighThresholdUseCase(repository)().first())
            assertEquals("過熱", ObserveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase(repository)().first())
            SaveAcrWindowsBrakeTemperatureEnabledStateUseCase(repository)(key, false)
            SaveAcrWindowsBrakeTemperatureHighThresholdUseCase(repository)(Celsius(900))

            verify(exactly = 1) { repository.observeHighThresholdCelsius() }
            verify(exactly = 1) { repository.observeOverheatReadoutText() }
            coVerify(exactly = 1) { repository.saveEnabledState(key, false) }
            coVerify(exactly = 1) { repository.saveHighThresholdCelsius(Celsius(900)) }
            confirmVerified(repository)
        }
}
