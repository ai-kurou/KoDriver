package kurou.kodriver.domain.acrwindows.usecase

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusType
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStatusRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsTelemetryUseCasesTest {
    private val vehicleRepository: AcrWindowsVehicleRepository = mockk()
    private val statusRepository: AcrWindowsStatusRepository = mockk()

    @Test
    fun `各 UseCase はリポジトリの値を返す`() =
        runTest {
            val vehicle =
                AcrWindowsVehicleData(
                    isActive = true,
                    speedKmh = 100f,
                    engineRpm = 6_000,
                    gear = 3,
                    brakeTemperatures = emptyMap(),
                    tyrePressures = emptyMap(),
                )
            val status = AcrWindowsStatusData(AcrWindowsStatusType.LIVE)
            every { vehicleRepository.vehicleStream() } returns flowOf(vehicle)
            every { statusRepository.statusStream() } returns flowOf(status)
            coEvery { vehicleRepository.isConnected() } returns true

            assertEquals(vehicle, ObserveAcrWindowsVehicleUseCase(vehicleRepository)().first())
            assertEquals(status, ObserveAcrWindowsStatusUseCase(statusRepository)().first())
            assertEquals(true, CheckAcrWindowsConnectionUseCase(vehicleRepository)())

            verify(exactly = 1) { vehicleRepository.vehicleStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            coVerify(exactly = 1) { vehicleRepository.isConnected() }
            confirmVerified(vehicleRepository, statusRepository)
        }
}
