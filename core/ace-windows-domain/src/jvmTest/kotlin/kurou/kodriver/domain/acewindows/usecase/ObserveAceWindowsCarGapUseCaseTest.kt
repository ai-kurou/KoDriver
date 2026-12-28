package kurou.kodriver.domain.acewindows.usecase

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData
import kurou.kodriver.domain.acewindows.repository.AceWindowsCarGapRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveAceWindowsCarGapUseCaseTest {
    private val repo: AceWindowsCarGapRepository = mockk()

    @Test
    fun `invoke はリポジトリの carGapStream を返す`() =
        runTest {
            val expected = AceWindowsCarGapData(gapAheadSeconds = 1.25f, gapBehindSeconds = -2.5f)
            every { repo.carGapStream() } returns flowOf(expected)
            val useCase = ObserveAceWindowsCarGapUseCase(repo)

            val result = useCase().first()

            assertEquals(expected, result)
            verify(exactly = 1) { repo.carGapStream() }
            confirmVerified(repo)
        }

    @Test
    fun `複数のデータを順番通りに流す`() =
        runTest {
            val data1 = AceWindowsCarGapData(gapAheadSeconds = 1.5f, gapBehindSeconds = 2.5f)
            val data2 = AceWindowsCarGapData(gapAheadSeconds = -1.25f, gapBehindSeconds = -3.5f)
            val data3 = AceWindowsCarGapData(gapAheadSeconds = 0f, gapBehindSeconds = 0f)
            every { repo.carGapStream() } returns flowOf(data1, data2, data3)
            val useCase = ObserveAceWindowsCarGapUseCase(repo)

            val results = buildList { useCase().collect { add(it) } }

            assertEquals(listOf(data1, data2, data3), results)
            verify(exactly = 1) { repo.carGapStream() }
            confirmVerified(repo)
        }
}
