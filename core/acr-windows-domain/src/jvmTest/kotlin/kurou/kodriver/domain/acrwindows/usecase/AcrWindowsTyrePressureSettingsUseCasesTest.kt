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
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressurePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressureReadoutTextPreferencesRepository
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.ReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsTyrePressureSettingsUseCasesTest {
    private val repository: AcrWindowsTyrePressurePreferencesRepository = mockk()
    private val textRepository: AcrWindowsTyrePressureReadoutTextPreferencesRepository = mockk()

    @Test
    fun `閾値の観測と保存をRepositoryへ委譲する`() =
        runTest {
            every { repository.observeLowThresholdKpa() } returns flowOf(PressureKpa(170.0))
            every { repository.observeHighThresholdKpa() } returns flowOf(PressureKpa(250.0))
            coEvery { repository.saveLowThresholdKpa(PressureKpa(160.0)) } returns Unit
            coEvery { repository.saveHighThresholdKpa(PressureKpa(260.0)) } returns Unit

            assertEquals(PressureKpa(170.0), ObserveAcrWindowsTyrePressureLowThresholdUseCase(repository)().first())
            assertEquals(PressureKpa(250.0), ObserveAcrWindowsTyrePressureHighThresholdUseCase(repository)().first())
            SaveAcrWindowsTyrePressureLowThresholdUseCase(repository)(PressureKpa(160.0))
            SaveAcrWindowsTyrePressureHighThresholdUseCase(repository)(PressureKpa(260.0))

            verify(exactly = 1) { repository.observeLowThresholdKpa() }
            verify(exactly = 1) { repository.observeHighThresholdKpa() }
            coVerify(exactly = 1) { repository.saveLowThresholdKpa(PressureKpa(160.0)) }
            coVerify(exactly = 1) { repository.saveHighThresholdKpa(PressureKpa(260.0)) }
            confirmVerified(repository)
        }

    @Test
    fun `有効状態は既定値を補って監視し保存をRepositoryへ委譲する`() =
        runTest {
            val low = AcrWindowsReadoutItemKey.TyrePressure.LowWarning
            val high = AcrWindowsReadoutItemKey.TyrePressure.HighWarning
            every { repository.observeEnabledStates() } returns flowOf(mapOf<ReadoutItemKey, Boolean>(low to false))
            coEvery { repository.saveEnabledState(high, false) } returns Unit

            assertEquals(
                mapOf<ReadoutItemKey, Boolean>(low to false, high to true),
                ObserveAcrWindowsTyrePressureEnabledStatesUseCase(repository)().first(),
            )
            SaveAcrWindowsTyrePressureEnabledStateUseCase(repository)(high, false)

            verify(exactly = 1) { repository.observeEnabledStates() }
            coVerify(exactly = 1) { repository.saveEnabledState(high, false) }
            confirmVerified(repository)
        }

    @Test
    fun `文言の観測は委譲し保存は前後の空白を除いて委譲する`() =
        runTest {
            every { textRepository.observeLowReadoutText() } returns flowOf("低下")
            every { textRepository.observeHighReadoutText() } returns flowOf("上昇")
            coEvery { textRepository.saveLowReadoutText("低下 注意") } returns Unit
            coEvery { textRepository.saveHighReadoutText("上昇 注意") } returns Unit

            assertEquals("低下", ObserveAcrWindowsTyrePressureLowReadoutTextUseCase(textRepository)().first())
            assertEquals("上昇", ObserveAcrWindowsTyrePressureHighReadoutTextUseCase(textRepository)().first())
            SaveAcrWindowsTyrePressureLowReadoutTextUseCase(textRepository)(" 低下 注意 ")
            SaveAcrWindowsTyrePressureHighReadoutTextUseCase(textRepository)(" 上昇 注意 ")

            verify(exactly = 1) { textRepository.observeLowReadoutText() }
            verify(exactly = 1) { textRepository.observeHighReadoutText() }
            coVerify(exactly = 1) { textRepository.saveLowReadoutText("低下 注意") }
            coVerify(exactly = 1) { textRepository.saveHighReadoutText("上昇 注意") }
            confirmVerified(textRepository)
        }
}
