package kurou.kodriver.domain.lmuwindows.usecase

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFfbClippingRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveLmuWindowsFfbClippingUseCaseTest {
    private val repo: LmuWindowsFfbClippingRepository = mockk()

    @Test
    fun `invoke はリポジトリの ffbClippingStream を順番通りに流す`() =
        runTest {
            val data = listOf(LmuWindowsFfbClippingData(0.5f), LmuWindowsFfbClippingData(1.0f))
            every { repo.ffbClippingStream() } returns flowOf(*data.toTypedArray())
            val useCase = ObserveLmuWindowsFfbClippingUseCase(repo)

            val results = buildList { useCase().collect { add(it) } }

            assertEquals(data, results)
            verify(exactly = 1) { repo.ffbClippingStream() }
            confirmVerified(repo)
        }
}
