package kurou.kodriver.domain.acewindows.usecase

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acewindows.model.AceWindowsMyBestLapData
import kurou.kodriver.domain.acewindows.repository.AceWindowsMyBestLapRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveAceWindowsMyBestLapUseCaseTest {
    private val repo: AceWindowsMyBestLapRepository = mockk()

    @Test
    fun `invoke はリポジトリの myBestLapStream を返す`() =
        runTest {
            val expected = AceWindowsMyBestLapData(bestLapTimeMs = 90_123)
            every { repo.myBestLapStream() } returns flowOf(expected)
            val useCase = ObserveAceWindowsMyBestLapUseCase(repo)

            val result = useCase().first()

            assertEquals(expected, result)
            verify(exactly = 1) { repo.myBestLapStream() }
            confirmVerified(repo)
        }

    @Test
    fun `複数のデータを順番通りに流す`() =
        runTest {
            val data1 = AceWindowsMyBestLapData(bestLapTimeMs = 95_000)
            val data2 = AceWindowsMyBestLapData(bestLapTimeMs = 92_500)
            val data3 = AceWindowsMyBestLapData(bestLapTimeMs = 91_800)
            every { repo.myBestLapStream() } returns flowOf(data1, data2, data3)
            val useCase = ObserveAceWindowsMyBestLapUseCase(repo)

            val results = buildList { useCase().collect { add(it) } }

            assertEquals(listOf(data1, data2, data3), results)
            verify(exactly = 1) { repo.myBestLapStream() }
            confirmVerified(repo)
        }
}
