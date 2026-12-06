package kurou.kodriver.domain.acewindows.usecase

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import kurou.kodriver.domain.acewindows.repository.AceWindowsFfbClippingRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveAceWindowsFfbClippingUseCaseTest {
    private val repo: AceWindowsFfbClippingRepository = mockk()

    @Test
    fun `invoke はリポジトリの ffbClippingStream を順番通りに流す`() =
        runTest {
            val first = AceWindowsFfbClippingData(0.2f)
            val second = AceWindowsFfbClippingData(1.0f)
            every { repo.ffbClippingStream() } returns flowOf(first, second)
            val useCase = ObserveAceWindowsFfbClippingUseCase(repo)

            val results = buildList { useCase().collect { add(it) } }

            assertEquals(listOf(first, second), results)
            verify(exactly = 1) { repo.ffbClippingStream() }
            confirmVerified(repo)
        }
}
