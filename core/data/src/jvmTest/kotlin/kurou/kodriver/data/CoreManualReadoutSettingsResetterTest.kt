package kurou.kodriver.data

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutPlayButtonLayoutEnabledPreferencesRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutSetPreferencesRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutStartSoundEnabledPreferencesRepository
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class CoreManualReadoutSettingsResetterTest {
    private val lmuRepository: ManualReadoutSetPreferencesRepository = mockk()
    private val aceRepository: ManualReadoutSetPreferencesRepository = mockk()
    private val gt7Repository: ManualReadoutSetPreferencesRepository = mockk()
    private val playButtonRepository: ManualReadoutPlayButtonLayoutEnabledPreferencesRepository = mockk()
    private val startSoundRepository: ManualReadoutStartSoundEnabledPreferencesRepository = mockk()
    private val resetter =
        CoreManualReadoutSettingsResetter(
            manualReadoutSetPreferencesRepositories = listOf(lmuRepository, aceRepository, gt7Repository),
            manualReadoutPlayButtonLayoutEnabledPreferencesRepository = playButtonRepository,
            manualReadoutStartSoundEnabledPreferencesRepository = startSoundRepository,
        )

    @Test
    fun `対象のRepositoryをすべて一度ずつリセットする`() =
        runTest {
            coEvery { lmuRepository.resetToDefault() } returns Unit
            coEvery { aceRepository.resetToDefault() } returns Unit
            coEvery { gt7Repository.resetToDefault() } returns Unit
            coEvery { playButtonRepository.resetToDefault() } returns Unit
            coEvery { startSoundRepository.resetToDefault() } returns Unit

            resetter.resetToDefault()

            coVerify(exactly = 1) { lmuRepository.resetToDefault() }
            coVerify(exactly = 1) { aceRepository.resetToDefault() }
            coVerify(exactly = 1) { gt7Repository.resetToDefault() }
            coVerify(exactly = 1) { playButtonRepository.resetToDefault() }
            coVerify(exactly = 1) { startSoundRepository.resetToDefault() }
            confirmVerified(lmuRepository, aceRepository, gt7Repository, playButtonRepository, startSoundRepository)
        }

    @Test
    fun `途中で失敗したら例外を伝播し後続を実行しない`() =
        runTest {
            val failure = IllegalStateException("reset failed")
            coEvery { lmuRepository.resetToDefault() } returns Unit
            coEvery { aceRepository.resetToDefault() } throws failure

            assertSame(failure, assertFailsWith<IllegalStateException> { resetter.resetToDefault() })

            coVerify(exactly = 1) { lmuRepository.resetToDefault() }
            coVerify(exactly = 1) { aceRepository.resetToDefault() }
            coVerify(exactly = 0) { gt7Repository.resetToDefault() }
            coVerify(exactly = 0) { playButtonRepository.resetToDefault() }
            coVerify(exactly = 0) { startSoundRepository.resetToDefault() }
            confirmVerified(lmuRepository, aceRepository, gt7Repository, playButtonRepository, startSoundRepository)
        }
}
