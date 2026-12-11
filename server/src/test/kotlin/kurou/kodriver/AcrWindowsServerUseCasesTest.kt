package kurou.kodriver

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStageProgressRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStatusRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsServerUseCasesTest {
    private val vehicleRepository: AcrWindowsVehicleRepository = mockk()
    private val statusRepository: AcrWindowsStatusRepository = mockk()
    private val stageProgressRepository: AcrWindowsStageProgressRepository = mockk()

    @Test
    fun `KoinのRepositoryから全UseCaseを組み立てる`() {
        every { vehicleRepository.vehicleStream() } returns emptyFlow()
        every { statusRepository.statusStream() } returns emptyFlow()
        every { stageProgressRepository.stageProgressStream() } returns emptyFlow()
        val application =
            koinApplication {
                modules(
                    module {
                        single<AcrWindowsVehicleRepository> { vehicleRepository }
                        single<AcrWindowsStatusRepository> { statusRepository }
                        single<AcrWindowsStageProgressRepository> { stageProgressRepository }
                    },
                )
            }

        val useCases = acrWindowsServerUseCasesFrom(application.koin)
        useCases.observeAcrWindowsVehicle()
        useCases.observeAcrWindowsStatus()
        useCases.observeAcrWindowsStageProgress()
        application.close()

        verify(exactly = 1) { vehicleRepository.vehicleStream() }
        verify(exactly = 1) { statusRepository.statusStream() }
        verify(exactly = 1) { stageProgressRepository.stageProgressStream() }
        confirmVerified(vehicleRepository, statusRepository, stageProgressRepository)
    }

    @Test
    fun `単体起動用のUseCaseは何も流さない`() =
        runTest {
            val useCases = emptyAcrWindowsServerUseCases()

            assertEquals(emptyList<AcrWindowsVehicleData>(), useCases.observeAcrWindowsVehicle().toList())
            assertEquals(emptyList<AcrWindowsStatusData>(), useCases.observeAcrWindowsStatus().toList())
            assertEquals(emptyList<AcrWindowsStageProgressData>(), useCases.observeAcrWindowsStageProgress().toList())
        }
}
