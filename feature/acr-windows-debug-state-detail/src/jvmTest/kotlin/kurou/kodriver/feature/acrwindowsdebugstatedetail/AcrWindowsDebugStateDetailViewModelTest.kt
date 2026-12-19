package kurou.kodriver.feature.acrwindowsdebugstatedetail

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsVehicleUseCase
import kurou.kodriver.domain.debug.usecase.DebugStateCardOrderUseCases
import kurou.kodriver.domain.debug.usecase.ObserveDebugStateCardOrderUseCase
import kurou.kodriver.domain.debug.usecase.ResolveDebugStateCardOrderUseCase
import kurou.kodriver.domain.debug.usecase.SaveDebugStateCardOrderUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AcrWindowsDebugStateDetailViewModelTest {
    private val vehicleRepository = FakeAcrWindowsVehicleRepository()
    private val stageProgressRepository = FakeAcrWindowsStageProgressRepository()
    private val cardOrderRepository = FakeCardOrderRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `車両の状態を受信したら車両関連のカードを有効にして値を反映する`() =
        runTest {
            val viewModel = createViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
            assertEquals(AcrWindowsDebugStateDetailUiState(), viewModel.uiState.value)

            val vehicle =
                AcrWindowsVehicleData(
                    isActive = true,
                    speedKmh = 80f,
                    engineRpm = 5000,
                    gear = 3,
                    brakeTemperatures = emptyMap(),
                    tyrePressures = emptyMap(),
                )
            vehicleRepository.vehicle.emit(vehicle)
            assertEquals(vehicle, viewModel.uiState.value.vehicle)
            assertEquals(
                AcrWindowsDebugStateCardKey.entries.toSet() - AcrWindowsDebugStateCardKey.STAGE_PROGRESS,
                viewModel.uiState.value.enabledCardKeys,
            )

            val stageProgress = AcrWindowsStageProgressData(distanceTraveledMeters = 1200f, stageLengthMeters = 5000f)
            stageProgressRepository.stageProgress.emit(stageProgress)
            assertEquals(stageProgress, viewModel.uiState.value.stageProgress)
            assertEquals(
                AcrWindowsDebugStateCardKey.entries.toSet(),
                viewModel.uiState.value.enabledCardKeys,
            )
        }

    @Test
    fun `カードを移動すると並び順を反映して保存する`() =
        runTest {
            val viewModel = createViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

            viewModel.moveCard(0, 1)

            val expected =
                listOf(
                    AcrWindowsDebugStateCardKey.VEHICLE,
                    AcrWindowsDebugStateCardKey.SIMULATOR,
                    AcrWindowsDebugStateCardKey.BRAKE_TEMPERATURE,
                    AcrWindowsDebugStateCardKey.TYRE_PRESSURE,
                    AcrWindowsDebugStateCardKey.STAGE_PROGRESS,
                )
            assertEquals(expected, viewModel.uiState.value.cardOrder)
            assertEquals(expected.map { it.name }, cardOrderRepository.order.value)
        }

    private fun createViewModel() =
        AcrWindowsDebugStateDetailViewModel(
            ObserveAcrWindowsVehicleUseCase(vehicleRepository),
            ObserveAcrWindowsStageProgressUseCase(stageProgressRepository),
            DebugStateCardOrderUseCases(
                AcrWindowsDebugStateCardKey.entries,
                ObserveDebugStateCardOrderUseCase(cardOrderRepository),
                ResolveDebugStateCardOrderUseCase(),
                SaveDebugStateCardOrderUseCase(cardOrderRepository),
            ),
        )
}
