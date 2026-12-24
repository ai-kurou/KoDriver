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
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsMyBestLapPreferencesRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsMyBestLapReadoutTextUseCasesTest {
    private val repository: IracingWindowsMyBestLapPreferencesRepository = mockk()

    @Test
    fun `ObserveはRepositoryの値を流しSaveは正規化した文言を保存する`() =
        runTest {
            every { repository.observeReadoutText() } returns flowOf("更新{laptime}")
            coEvery { repository.saveReadoutText("保存{laptime}") } returns Unit

            assertEquals("更新{laptime}", ObserveIracingWindowsMyBestLapReadoutTextUseCase(repository)().first())
            SaveIracingWindowsMyBestLapReadoutTextUseCase(repository)("  保存{laptime}  ")

            verify(exactly = 1) { repository.observeReadoutText() }
            coVerify(exactly = 1) { repository.saveReadoutText("保存{laptime}") }
            confirmVerified(repository)
        }
}
