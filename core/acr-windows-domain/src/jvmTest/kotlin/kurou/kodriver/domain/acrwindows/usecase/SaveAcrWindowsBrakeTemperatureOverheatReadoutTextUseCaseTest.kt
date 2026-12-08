package kurou.kodriver.domain.acrwindows.usecase

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import kotlin.test.Test

class SaveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCaseTest {
    private val repository: AcrWindowsBrakeTemperaturePreferencesRepository = mockk()

    @Test
    fun `前後の空白を除き上限の長さに切り詰めて保存する`() =
        runTest {
            val expected = "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH)
            coEvery { repository.saveOverheatReadoutText(expected) } returns Unit

            SaveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase(repository)(" ${expected}い ")

            coVerify(exactly = 1) { repository.saveOverheatReadoutText(expected) }
            confirmVerified(repository)
        }
}
