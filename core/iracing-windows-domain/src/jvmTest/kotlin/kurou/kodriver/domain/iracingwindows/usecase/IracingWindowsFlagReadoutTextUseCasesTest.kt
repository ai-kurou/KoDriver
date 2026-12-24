package kurou.kodriver.domain.iracingwindows.usecase

import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagReadoutTextKey
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagReadoutTextPreferencesRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsFlagReadoutTextUseCasesTest {
    private val repository = mockk<IracingWindowsFlagReadoutTextPreferencesRepository>(relaxUnitFun = true)

    @Test
    fun `ObserveUseCaseは全フラッグのキーでRepositoryの値をそのまま流す`() =
        runTest {
            IracingWindowsFlagReadoutTextKey.entries.forEach { key ->
                every { repository.observeText(key) } returns flowOf("文言:${key.name}")
            }

            IracingWindowsFlagReadoutTextKey.entries.forEach { key ->
                assertEquals("文言:${key.name}", ObserveIracingWindowsFlagReadoutTextUseCase(repository)(key).first())
            }

            IracingWindowsFlagReadoutTextKey.entries.forEach { key ->
                verify(exactly = 1) { repository.observeText(key) }
            }
            confirmVerified(repository)
        }

    @Test
    fun `SaveUseCaseは全フラッグのキーで正規化した文言をRepositoryに保存する`() =
        runTest {
            IracingWindowsFlagReadoutTextKey.entries.forEach { key ->
                SaveIracingWindowsFlagReadoutTextUseCase(repository)(key, "  文言:${key.name}  ")
            }

            IracingWindowsFlagReadoutTextKey.entries.forEach { key ->
                coVerify(exactly = 1) { repository.saveText(key, "文言:${key.name}") }
            }
            confirmVerified(repository)
        }

    @Test
    fun `SaveUseCaseは空白のみの入力を空文字として保存する`() =
        runTest {
            SaveIracingWindowsFlagReadoutTextUseCase(repository)(IracingWindowsFlagReadoutTextKey.BLUE, "   ")

            coVerify(exactly = 1) { repository.saveText(IracingWindowsFlagReadoutTextKey.BLUE, "") }
            confirmVerified(repository)
        }
}
