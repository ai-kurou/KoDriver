package kurou.kodriver.core.iracingwindowsdata

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsEngineWarningPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFfbClippingPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagReadoutTextPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsIncidentPointPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsMyBestLapPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsPitLimiterPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelLapsPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachReadoutTextPreferencesRepository
import kotlin.test.Test
import kotlin.test.assertFailsWith

class IracingWindowsAutoReadoutSettingsResetterTest {
    private val flagPreferencesRepository: IracingWindowsFlagPreferencesRepository = mockk()
    private val flagReadoutTextPreferencesRepository: IracingWindowsFlagReadoutTextPreferencesRepository = mockk()
    private val vehicleApproachPreferencesRepository: IracingWindowsVehicleApproachPreferencesRepository = mockk()
    private val vehicleApproachReadoutTextPreferencesRepository:
        IracingWindowsVehicleApproachReadoutTextPreferencesRepository = mockk()
    private val myBestLapPreferencesRepository: IracingWindowsMyBestLapPreferencesRepository = mockk()
    private val remainingFuelPreferencesRepository: IracingWindowsRemainingFuelPreferencesRepository = mockk()
    private val engineWarningPreferencesRepository: IracingWindowsEngineWarningPreferencesRepository = mockk()
    private val incidentPointPreferencesRepository: IracingWindowsIncidentPointPreferencesRepository = mockk()
    private val remainingFuelLapsPreferencesRepository: IracingWindowsRemainingFuelLapsPreferencesRepository = mockk()
    private val ffbClippingPreferencesRepository: IracingWindowsFfbClippingPreferencesRepository = mockk()
    private val pitLimiterPreferencesRepository: IracingWindowsPitLimiterPreferencesRepository = mockk()
    private val resetter =
        IracingWindowsAutoReadoutSettingsResetter(
            flagPreferencesRepository = flagPreferencesRepository,
            flagReadoutTextPreferencesRepository = flagReadoutTextPreferencesRepository,
            vehicleApproachPreferencesRepository = vehicleApproachPreferencesRepository,
            vehicleApproachReadoutTextPreferencesRepository = vehicleApproachReadoutTextPreferencesRepository,
            myBestLapPreferencesRepository = myBestLapPreferencesRepository,
            remainingFuelPreferencesRepository = remainingFuelPreferencesRepository,
            engineWarningPreferencesRepository = engineWarningPreferencesRepository,
            incidentPointPreferencesRepository = incidentPointPreferencesRepository,
            remainingFuelLapsPreferencesRepository = remainingFuelLapsPreferencesRepository,
            ffbClippingPreferencesRepository = ffbClippingPreferencesRepository,
            pitLimiterPreferencesRepository = pitLimiterPreferencesRepository,
        )

    @Test
    fun `対象のRepositoryをすべて一度ずつリセットする`() =
        runTest {
            coEvery { flagPreferencesRepository.resetToDefault() } returns Unit
            coEvery { flagReadoutTextPreferencesRepository.resetToDefault() } returns Unit
            coEvery { vehicleApproachPreferencesRepository.resetToDefault() } returns Unit
            coEvery { vehicleApproachReadoutTextPreferencesRepository.resetToDefault() } returns Unit
            coEvery { myBestLapPreferencesRepository.resetToDefault() } returns Unit
            coEvery { remainingFuelPreferencesRepository.resetToDefault() } returns Unit
            coEvery { engineWarningPreferencesRepository.resetToDefault() } returns Unit
            coEvery { incidentPointPreferencesRepository.resetToDefault() } returns Unit
            coEvery { remainingFuelLapsPreferencesRepository.resetToDefault() } returns Unit
            coEvery { ffbClippingPreferencesRepository.resetToDefault() } returns Unit
            coEvery { pitLimiterPreferencesRepository.resetToDefault() } returns Unit

            resetter.resetToDefault()

            coVerify(exactly = 1) { flagPreferencesRepository.resetToDefault() }
            coVerify(exactly = 1) { flagReadoutTextPreferencesRepository.resetToDefault() }
            coVerify(exactly = 1) { vehicleApproachPreferencesRepository.resetToDefault() }
            coVerify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.resetToDefault() }
            coVerify(exactly = 1) { myBestLapPreferencesRepository.resetToDefault() }
            coVerify(exactly = 1) { remainingFuelPreferencesRepository.resetToDefault() }
            coVerify(exactly = 1) { engineWarningPreferencesRepository.resetToDefault() }
            coVerify(exactly = 1) { incidentPointPreferencesRepository.resetToDefault() }
            coVerify(exactly = 1) { remainingFuelLapsPreferencesRepository.resetToDefault() }
            coVerify(exactly = 1) { ffbClippingPreferencesRepository.resetToDefault() }
            coVerify(exactly = 1) { pitLimiterPreferencesRepository.resetToDefault() }
            confirmVerified(
                flagPreferencesRepository,
                flagReadoutTextPreferencesRepository,
                vehicleApproachPreferencesRepository,
                vehicleApproachReadoutTextPreferencesRepository,
                myBestLapPreferencesRepository,
                remainingFuelPreferencesRepository,
                engineWarningPreferencesRepository,
                incidentPointPreferencesRepository,
                remainingFuelLapsPreferencesRepository,
                ffbClippingPreferencesRepository,
                pitLimiterPreferencesRepository,
            )
        }

    @Test
    fun `途中で失敗したら例外を伝播し後続を実行しない`() =
        runTest {
            coEvery { flagPreferencesRepository.resetToDefault() } throws IllegalStateException("失敗")

            assertFailsWith<IllegalStateException> { resetter.resetToDefault() }

            coVerify(exactly = 1) { flagPreferencesRepository.resetToDefault() }
            confirmVerified(
                flagPreferencesRepository,
                flagReadoutTextPreferencesRepository,
                vehicleApproachPreferencesRepository,
                vehicleApproachReadoutTextPreferencesRepository,
                myBestLapPreferencesRepository,
                remainingFuelPreferencesRepository,
                engineWarningPreferencesRepository,
                incidentPointPreferencesRepository,
                remainingFuelLapsPreferencesRepository,
                ffbClippingPreferencesRepository,
                pitLimiterPreferencesRepository,
            )
        }
}
