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
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_ENGINE_WARNING_ENABLED_STATE_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsEngineWarningPreferencesRepository
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsEngineWarningPreferencesUseCasesTest {
    private val repository: IracingWindowsEngineWarningPreferencesRepository = mockk()

    @Test
    fun `有効状態は保存値を初期値に重ねて返し保存はRepositoryへ渡す`() =
        runTest {
            val key = IracingWindowsReadoutItemKey.EngineWarning.FuelPressure
            every { repository.observeEnabledStates() } returns flowOf(mapOf(key to false))
            coEvery { repository.saveEnabledState(key, false) } returns Unit

            val states = ObserveIracingWindowsEngineWarningEnabledStatesUseCase(repository)().first()
            SaveIracingWindowsEngineWarningEnabledStateUseCase(repository)(key, false)

            assertEquals(IRACING_WINDOWS_ENGINE_WARNING_ENABLED_STATE_DEFAULT + (key to false), states)
            verify(exactly = 1) { repository.observeEnabledStates() }
            coVerify(exactly = 1) { repository.saveEnabledState(key, false) }
            confirmVerified(repository)
        }

    @Test
    fun `文言を取得し前後の空白を除去して保存する`() =
        runTest {
            val type = IracingWindowsEngineWarningType.OIL_TEMPERATURE
            every { repository.observeReadoutText(type) } returns flowOf("油温")
            coEvery { repository.saveReadoutText(type, "油温注意") } returns Unit

            val text = ObserveIracingWindowsEngineWarningReadoutTextUseCase(repository)(type).first()
            SaveIracingWindowsEngineWarningReadoutTextUseCase(repository)(type, "  油温注意  ")

            assertEquals("油温", text)
            verify(exactly = 1) { repository.observeReadoutText(type) }
            coVerify(exactly = 1) { repository.saveReadoutText(type, "油温注意") }
            confirmVerified(repository)
        }
}
