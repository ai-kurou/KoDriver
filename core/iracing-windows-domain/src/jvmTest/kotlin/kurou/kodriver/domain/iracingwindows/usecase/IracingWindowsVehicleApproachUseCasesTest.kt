package kurou.kodriver.domain.iracingwindows.usecase

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachReadoutTextPreferencesRepository
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsVehicleApproachUseCasesTest {
    private val statusRepository: IracingWindowsStatusRepository = mockk()
    private val repository: IracingWindowsVehicleApproachPreferencesRepository = mockk()
    private val textRepository: IracingWindowsVehicleApproachReadoutTextPreferencesRepository = mockk()

    @Test
    fun `並走車とコース上の状態を同じ値でも流す`() =
        runTest {
            val status =
                IracingWindowsStatusData(
                    isConnected = true,
                    tickCount = 1,
                    sessionState = IracingWindowsSessionState.RACING,
                    isOnTrack = true,
                    isInGarage = false,
                    onPitRoad = false,
                    sessionFlags = 0,
                    carLeftRight = IracingWindowsCarLeftRight.CAR_LEFT,
                )
            every { statusRepository.statusStream() } returns flowOf(status, status)

            val expected =
                IracingWindowsVehicleApproachData(
                    IracingWindowsCarLeftRight.CAR_LEFT,
                    isOnTrack = true,
                    sessionState = IracingWindowsSessionState.RACING,
                )
            assertEquals(
                listOf(expected, expected),
                ObserveIracingWindowsVehicleApproachUseCase(statusRepository)().toList(),
            )

            verify(exactly = 1) { statusRepository.statusStream() }
            confirmVerified(statusRepository)
        }

    @Test
    fun `有効状態は保存値を既定値に重ね継続秒数と文言を取得する`() =
        runTest {
            val sustained: ReadoutItemKey = IracingWindowsReadoutItemKey.VehicleApproach.Sustained
            every { repository.observeEnabledStates() } returns flowOf(mapOf(sustained to true))
            every { repository.observeSustainedDurationSeconds() } returns flowOf(5)
            every { repository.observeSkipFirstLap() } returns flowOf(false)
            every { textRepository.observeText(IracingWindowsVehicleApproachReadoutTextKey.LEFT) } returns flowOf("左")

            assertEquals(
                listOf(
                    mapOf(
                        IracingWindowsReadoutItemKey.VehicleApproach.StartReadout to true,
                        sustained to true,
                    ),
                ),
                ObserveIracingWindowsVehicleApproachEnabledStatesUseCase(repository)().toList(),
            )
            assertEquals(listOf(5), ObserveIracingWindowsVehicleApproachSustainedDurationUseCase(repository)().toList())
            assertEquals(listOf(false), ObserveIracingWindowsVehicleApproachSkipFirstLapUseCase(repository)().toList())
            assertEquals(
                listOf("左"),
                ObserveIracingWindowsVehicleApproachReadoutTextUseCase(textRepository)(
                    IracingWindowsVehicleApproachReadoutTextKey.LEFT,
                ).toList(),
            )

            verify(exactly = 1) { repository.observeEnabledStates() }
            verify(exactly = 1) { repository.observeSustainedDurationSeconds() }
            verify(exactly = 1) { repository.observeSkipFirstLap() }
            verify(exactly = 1) { textRepository.observeText(IracingWindowsVehicleApproachReadoutTextKey.LEFT) }
            confirmVerified(repository, textRepository)
        }

    @Test
    fun `設定を保存し文言は正規化する`() =
        runTest {
            val key = IracingWindowsReadoutItemKey.VehicleApproach.StartReadout
            coEvery { repository.saveEnabledState(key, false) } returns Unit
            coEvery { repository.saveSustainedDurationSeconds(8) } returns Unit
            coEvery { repository.saveSkipFirstLap(false) } returns Unit
            coEvery { textRepository.saveText(IracingWindowsVehicleApproachReadoutTextKey.RIGHT, "右") } returns Unit

            SaveIracingWindowsVehicleApproachEnabledStateUseCase(repository)(key, false)
            SaveIracingWindowsVehicleApproachSustainedDurationUseCase(repository)(8)
            SaveIracingWindowsVehicleApproachSkipFirstLapUseCase(repository)(false)
            SaveIracingWindowsVehicleApproachReadoutTextUseCase(textRepository)(
                IracingWindowsVehicleApproachReadoutTextKey.RIGHT,
                " 右 ",
            )

            coVerify(exactly = 1) { repository.saveEnabledState(key, false) }
            coVerify(exactly = 1) { repository.saveSustainedDurationSeconds(8) }
            coVerify(exactly = 1) { repository.saveSkipFirstLap(false) }
            coVerify(exactly = 1) { textRepository.saveText(IracingWindowsVehicleApproachReadoutTextKey.RIGHT, "右") }
            confirmVerified(repository, textRepository)
        }
}
