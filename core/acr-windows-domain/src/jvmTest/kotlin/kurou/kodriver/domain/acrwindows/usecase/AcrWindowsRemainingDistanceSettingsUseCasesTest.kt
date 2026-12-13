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
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsRemainingDistanceSettingsUseCasesTest {
    private val repository: AcrWindowsRemainingDistancePreferencesRepository = mockk()

    @Test
    fun `読み上げ距離と等分数の観測と保存をRepositoryへ委譲する`() =
        runTest {
            every { repository.observeThresholdMeters() } returns flowOf(1500)
            coEvery { repository.saveThresholdMeters(2000) } returns Unit
            every { repository.observeProgressDivisions() } returns flowOf(3)
            coEvery { repository.saveProgressDivisions(4) } returns Unit

            assertEquals(1500, ObserveAcrWindowsRemainingDistanceThresholdUseCase(repository)().first())
            SaveAcrWindowsRemainingDistanceThresholdUseCase(repository)(2000)
            assertEquals(3, ObserveAcrWindowsStageProgressDivisionsUseCase(repository)().first())
            SaveAcrWindowsStageProgressDivisionsUseCase(repository)(4)

            verify(exactly = 1) { repository.observeThresholdMeters() }
            coVerify(exactly = 1) { repository.saveThresholdMeters(2000) }
            verify(exactly = 1) { repository.observeProgressDivisions() }
            coVerify(exactly = 1) { repository.saveProgressDivisions(4) }
            confirmVerified(repository)
        }

    @Test
    fun `読み上げ文言の観測は保存値を返し保存は正規化してRepositoryへ委譲する`() =
        runTest {
            every { repository.observeDistanceReadoutText() } returns flowOf("残り{distance}")
            coEvery { repository.saveDistanceReadoutText("あと{distance}") } returns Unit
            every { repository.observeProgressReadoutText() } returns flowOf("{progress}です")
            coEvery { repository.saveProgressReadoutText("") } returns Unit

            assertEquals("残り{distance}", ObserveAcrWindowsRemainingDistanceReadoutTextUseCase(repository)().first())
            SaveAcrWindowsRemainingDistanceReadoutTextUseCase(repository)("  あと{distance}  ")
            assertEquals("{progress}です", ObserveAcrWindowsStageProgressReadoutTextUseCase(repository)().first())
            SaveAcrWindowsStageProgressReadoutTextUseCase(repository)("   ")

            verify(exactly = 1) { repository.observeDistanceReadoutText() }
            coVerify(exactly = 1) { repository.saveDistanceReadoutText("あと{distance}") }
            verify(exactly = 1) { repository.observeProgressReadoutText() }
            coVerify(exactly = 1) { repository.saveProgressReadoutText("") }
            confirmVerified(repository)
        }
}
