package kurou.kodriver.domain.iracingwindows.usecase

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFfbClippingPreferencesRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsFfbClippingReadoutTextUseCasesTest {
    private val repository: IracingWindowsFfbClippingPreferencesRepository = mockk()

    @Test
    fun `ObserveはRepositoryの値を流しSaveは正規化した文言を保存する`() =
        runTest {
            every { repository.observeReadoutText() } returns flowOf("通知")
            coEvery { repository.saveReadoutText("保存") } returns Unit

            assertEquals("通知", ObserveIracingWindowsFfbClippingReadoutTextUseCase(repository)().first())
            SaveIracingWindowsFfbClippingReadoutTextUseCase(repository)("  保存  ")

            verify(exactly = 1) { repository.observeReadoutText() }
            coVerify(exactly = 1) { repository.saveReadoutText("保存") }
            confirmVerified(repository)
        }
}
