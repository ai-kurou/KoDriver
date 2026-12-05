package kurou.kodriver.domain.usecase

import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.TextToSpeechUnavailableReason
import kurou.kodriver.domain.repository.TextToSpeechRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class CheckTextToSpeechUnavailableReasonUseCaseTest {
    private val repository: TextToSpeechRepository = mockk()

    @Test
    fun `Repositoryが返す利用不可の理由をそのまま返し利用可能ならnullを返す`() =
        runTest {
            listOf(
                null,
                TextToSpeechUnavailableReason.EngineMissing,
                TextToSpeechUnavailableReason.LanguageDataMissing,
            ).forEach { reason ->
                coEvery { repository.unavailableReason() } returns reason

                assertEquals(reason, CheckTextToSpeechUnavailableReasonUseCase(repository)(), "理由=$reason")
            }
        }
}
