package kurou.kodriver.domain.acrwindows.usecase

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStageProgressRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsStageProgressUseCaseTest {
    private val repository: AcrWindowsStageProgressRepository = mockk()

    @Test
    fun `ステージ進捗の UseCase はリポジトリの値を返す`() =
        runTest {
            val progress = AcrWindowsStageProgressData(distanceTraveledMeters = 1_200f, stageLengthMeters = 5_400f)
            every { repository.stageProgressStream() } returns flowOf(progress)

            assertEquals(progress, ObserveAcrWindowsStageProgressUseCase(repository).invoke().first())

            verify(exactly = 1) { repository.stageProgressStream() }
            confirmVerified(repository)
        }
}
