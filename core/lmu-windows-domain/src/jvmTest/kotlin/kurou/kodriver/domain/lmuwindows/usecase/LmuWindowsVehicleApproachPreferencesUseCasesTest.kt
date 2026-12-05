package kurou.kodriver.domain.lmuwindows.usecase

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleApproachPreferencesRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleApproachReadoutTextPreferencesRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsVehicleApproachPreferencesUseCasesTest {
    private val repository: LmuWindowsVehicleApproachPreferencesRepository = mockk()
    private val readoutTextRepository: LmuWindowsVehicleApproachReadoutTextPreferencesRepository =
        mockk(relaxUnitFun = true)

    @Test
    fun `SkipFirstLapの設定を取得し保存する`() =
        runTest {
            every { repository.observeSkipFirstLap() } returns flowOf(false)
            coEvery { repository.saveSkipFirstLap(false) } returns Unit
            val useCases = LmuWindowsVehicleApproachPreferencesUseCases(repository, readoutTextRepository)

            assertEquals(false, useCases.observeSkipFirstLap().first())
            useCases.saveSkipFirstLap(false)

            verify(exactly = 1) { repository.observeSkipFirstLap() }
            coVerify(exactly = 1) { repository.saveSkipFirstLap(false) }
            confirmVerified(repository, readoutTextRepository)
        }

    @Test
    fun `左右の開始文言と継続文言の設定を取得し保存する`() =
        runTest {
            every { readoutTextRepository.observeStartLeftReadoutText() } returns flowOf("左開始")
            every { readoutTextRepository.observeStartRightReadoutText() } returns flowOf("右開始")
            every { readoutTextRepository.observeSustainedLeftReadoutText() } returns flowOf("左継続")
            every { readoutTextRepository.observeSustainedRightReadoutText() } returns flowOf("右継続")
            coEvery { readoutTextRepository.saveStartLeftReadoutText("左開始") } returns Unit
            coEvery { readoutTextRepository.saveStartRightReadoutText("右開始") } returns Unit
            coEvery { readoutTextRepository.saveSustainedLeftReadoutText("左継続") } returns Unit
            coEvery { readoutTextRepository.saveSustainedRightReadoutText("右継続") } returns Unit
            val useCases = LmuWindowsVehicleApproachPreferencesUseCases(repository, readoutTextRepository)

            assertEquals("左開始", useCases.observeStartLeftReadoutText().first())
            assertEquals("右開始", useCases.observeStartRightReadoutText().first())
            assertEquals("左継続", useCases.observeSustainedLeftReadoutText().first())
            assertEquals("右継続", useCases.observeSustainedRightReadoutText().first())
            useCases.saveStartLeftReadoutText("左開始")
            useCases.saveStartRightReadoutText("右開始")
            useCases.saveSustainedLeftReadoutText("左継続")
            useCases.saveSustainedRightReadoutText("右継続")

            verify(exactly = 1) { readoutTextRepository.observeStartLeftReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeStartRightReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeSustainedLeftReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeSustainedRightReadoutText() }
            coVerify(exactly = 1) { readoutTextRepository.saveStartLeftReadoutText("左開始") }
            coVerify(exactly = 1) { readoutTextRepository.saveStartRightReadoutText("右開始") }
            coVerify(exactly = 1) { readoutTextRepository.saveSustainedLeftReadoutText("左継続") }
            coVerify(exactly = 1) { readoutTextRepository.saveSustainedRightReadoutText("右継続") }
            confirmVerified(repository, readoutTextRepository)
        }
}
