package kurou.kodriver.core.iracingwindowsdata

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagReadoutTextPreferencesRepository
import kotlin.test.Test
import kotlin.test.assertFailsWith

class IracingWindowsAutoReadoutSettingsResetterTest {
    private val flagPreferencesRepository: IracingWindowsFlagPreferencesRepository = mockk()
    private val flagReadoutTextPreferencesRepository: IracingWindowsFlagReadoutTextPreferencesRepository = mockk()
    private val resetter =
        IracingWindowsAutoReadoutSettingsResetter(
            flagPreferencesRepository = flagPreferencesRepository,
            flagReadoutTextPreferencesRepository = flagReadoutTextPreferencesRepository,
        )

    @Test
    fun `対象のRepositoryをすべて一度ずつリセットする`() =
        runTest {
            coEvery { flagPreferencesRepository.resetToDefault() } returns Unit
            coEvery { flagReadoutTextPreferencesRepository.resetToDefault() } returns Unit

            resetter.resetToDefault()

            coVerify(exactly = 1) { flagPreferencesRepository.resetToDefault() }
            coVerify(exactly = 1) { flagReadoutTextPreferencesRepository.resetToDefault() }
            confirmVerified(flagPreferencesRepository, flagReadoutTextPreferencesRepository)
        }

    @Test
    fun `途中で失敗したら例外を伝播し後続を実行しない`() =
        runTest {
            coEvery { flagPreferencesRepository.resetToDefault() } throws IllegalStateException("失敗")

            assertFailsWith<IllegalStateException> { resetter.resetToDefault() }

            coVerify(exactly = 1) { flagPreferencesRepository.resetToDefault() }
            confirmVerified(flagPreferencesRepository, flagReadoutTextPreferencesRepository)
        }
}
