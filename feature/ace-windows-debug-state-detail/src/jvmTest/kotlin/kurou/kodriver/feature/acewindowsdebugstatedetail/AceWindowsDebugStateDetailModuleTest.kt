package kurou.kodriver.feature.acewindowsdebugstatedetail

import androidx.lifecycle.viewModelScope
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.acewindows.repository.AceWindowsBestLapTimeRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsBrakeTemperatureRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFfbClippingRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFlagRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFuelRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsGapRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsOverallPositionRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsRemainingFuelLapsRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsStatusRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsTyreCarcassTemperatureRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsVehicleApproachRepository
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBestLapTimeUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBrakeTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFfbClippingUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFlagUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFuelUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsGapUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsOverallPositionUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsStatusUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreCarcassTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsVehicleApproachUseCase
import kurou.kodriver.domain.debug.repository.DebugReadoutRequestRepository
import kurou.kodriver.domain.debug.repository.DebugStateCardOrderPreferencesRepository
import kurou.kodriver.domain.debug.usecase.DebugStateCardOrderUseCases
import kurou.kodriver.domain.debug.usecase.RequestDebugReadoutUseCase
import kurou.kodriver.domain.model.Simulator
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.assertNotNull

@OptIn(ExperimentalCoroutinesApi::class)
class AceWindowsDebugStateDetailModuleTest {
    private val debugRequestRepository: DebugReadoutRequestRepository = mockk()

    private val aceWindowsBestLapTimeRepository: AceWindowsBestLapTimeRepository = mockk()
    private val aceWindowsFlagRepository: AceWindowsFlagRepository = mockk()
    private val aceWindowsFuelRepository: AceWindowsFuelRepository = mockk()
    private val aceWindowsOverallPositionRepository: AceWindowsOverallPositionRepository = mockk()
    private val aceWindowsGapRepository: AceWindowsGapRepository = mockk()
    private val aceWindowsRemainingFuelLapsRepository: AceWindowsRemainingFuelLapsRepository = mockk()
    private val aceWindowsStatusRepository: AceWindowsStatusRepository = mockk()
    private val aceWindowsBrakeTemperatureRepository: AceWindowsBrakeTemperatureRepository = mockk()
    private val aceWindowsFfbClippingRepository: AceWindowsFfbClippingRepository = mockk()
    private val aceWindowsTyreCarcassTemperatureRepository: AceWindowsTyreCarcassTemperatureRepository = mockk()
    private val aceWindowsVehicleApproachRepository: AceWindowsVehicleApproachRepository = mockk()
    private val debugStateCardOrderPreferencesRepository: DebugStateCardOrderPreferencesRepository = mockk()
    private val otherDebugStateCardOrderPreferencesRepository: DebugStateCardOrderPreferencesRepository = mockk()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `ViewModelとすべてのUseCaseをRepositoryから解決できる`() {
        every { aceWindowsBestLapTimeRepository.bestLapTimeStream() } returns emptyFlow()
        every { aceWindowsFlagRepository.flagStream() } returns emptyFlow()
        every { aceWindowsFuelRepository.fuelStream() } returns emptyFlow()
        every { aceWindowsGapRepository.gapStream() } returns emptyFlow()
        every { aceWindowsOverallPositionRepository.overallPositionStream() } returns emptyFlow()
        every { aceWindowsRemainingFuelLapsRepository.remainingFuelLapsStream() } returns emptyFlow()
        every { aceWindowsStatusRepository.statusStream() } returns emptyFlow()
        every { aceWindowsBrakeTemperatureRepository.brakeTemperatureStream() } returns emptyFlow()
        every { aceWindowsFfbClippingRepository.ffbClippingStream() } returns emptyFlow()
        every { aceWindowsTyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns emptyFlow()
        every { aceWindowsVehicleApproachRepository.vehicleApproachStream() } returns emptyFlow()
        every { debugStateCardOrderPreferencesRepository.observeCardOrder() } returns emptyFlow()
        val koin =
            koinApplication {
                modules(
                    aceWindowsDebugStateDetailModule,
                    module {
                        single<DebugReadoutRequestRepository> { debugRequestRepository }
                        single<AceWindowsBestLapTimeRepository> { aceWindowsBestLapTimeRepository }
                        single<AceWindowsFlagRepository> { aceWindowsFlagRepository }
                        single<AceWindowsFuelRepository> { aceWindowsFuelRepository }
                        single<AceWindowsGapRepository> { aceWindowsGapRepository }
                        single<AceWindowsOverallPositionRepository> { aceWindowsOverallPositionRepository }
                        single<AceWindowsRemainingFuelLapsRepository> { aceWindowsRemainingFuelLapsRepository }
                        single<AceWindowsStatusRepository> { aceWindowsStatusRepository }
                        single<AceWindowsBrakeTemperatureRepository> { aceWindowsBrakeTemperatureRepository }
                        single<AceWindowsFfbClippingRepository> { aceWindowsFfbClippingRepository }
                        single<AceWindowsTyreCarcassTemperatureRepository> {
                            aceWindowsTyreCarcassTemperatureRepository
                        }
                        single<AceWindowsVehicleApproachRepository> { aceWindowsVehicleApproachRepository }
                        single<DebugStateCardOrderPreferencesRepository>(named(Simulator.AceWindows.id)) {
                            debugStateCardOrderPreferencesRepository
                        }
                    },
                )
            }.koin
        try {
            assertNotNull(koin.get<RequestDebugReadoutUseCase>())
            assertNotNull(
                koin.get<DebugStateCardOrderUseCases<AceWindowsDebugStateCardKey>>(named(Simulator.AceWindows.id)),
            )
            assertNotNull(koin.get<AceWindowsDebugStateUseCases>())
            assertNotNull(koin.get<ObserveAceWindowsFuelUseCase>())
            assertNotNull(koin.get<ObserveAceWindowsGapUseCase>())
            assertNotNull(koin.get<ObserveAceWindowsOverallPositionUseCase>())
            assertNotNull(koin.get<ObserveAceWindowsFlagUseCase>())
            assertNotNull(koin.get<ObserveAceWindowsStatusUseCase>())
            assertNotNull(koin.get<ObserveAceWindowsBrakeTemperatureUseCase>())
            assertNotNull(koin.get<ObserveAceWindowsFfbClippingUseCase>())
            assertNotNull(koin.get<ObserveAceWindowsTyreCarcassTemperatureUseCase>())
            assertNotNull(koin.get<ObserveAceWindowsVehicleApproachUseCase>())
            assertNotNull(koin.get<ObserveAceWindowsBestLapTimeUseCase>())
            assertNotNull(koin.get<ObserveAceWindowsRemainingFuelLapsUseCase>())
            val viewModel = koin.get<AceWindowsDebugStateDetailViewModel>()
            try {
                assertNotNull(viewModel)
            } finally {
                viewModel.viewModelScope.cancel()
            }
        } finally {
            koin.close()
        }
    }

    @Test
    fun `カード順序の保存はACE用Repositoryだけに届く`() =
        runTest {
            val order = listOf("SESSION", "SIMULATOR")
            coEvery { debugStateCardOrderPreferencesRepository.saveCardOrder(order) } returns Unit
            val koin =
                koinApplication {
                    modules(
                        aceWindowsDebugStateDetailModule,
                        module {
                            single<DebugStateCardOrderPreferencesRepository>(named(Simulator.AceWindows.id)) {
                                debugStateCardOrderPreferencesRepository
                            }
                            single<DebugStateCardOrderPreferencesRepository>(named(Simulator.LmuWindows.id)) {
                                otherDebugStateCardOrderPreferencesRepository
                            }
                        },
                    )
                }.koin
            try {
                koin
                    .get<DebugStateCardOrderUseCases<AceWindowsDebugStateCardKey>>(
                        named(Simulator.AceWindows.id),
                    ).saveCardOrder(order)
            } finally {
                koin.close()
            }

            coVerify(exactly = 1) { debugStateCardOrderPreferencesRepository.saveCardOrder(order) }
            coVerify(exactly = 0) { otherDebugStateCardOrderPreferencesRepository.saveCardOrder(order) }
            confirmVerified(debugStateCardOrderPreferencesRepository, otherDebugStateCardOrderPreferencesRepository)
        }
}
