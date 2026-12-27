package kurou.kodriver.feature.autoreadoutlist

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutPreferencesRepository
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ResolveAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutOrderUseCase
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.repository.QueuePreferencesRepository
import kurou.kodriver.domain.repository.ReadoutStartSoundEnabledPreferencesRepository
import kurou.kodriver.domain.repository.SimulatorPreferencesRepository
import kurou.kodriver.domain.usecase.ObserveQueueEnabledStatesUseCase
import kurou.kodriver.domain.usecase.ObserveReadoutStartSoundEnabledStatesUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kurou.kodriver.domain.usecase.SaveQueueEnabledStateUseCase
import kurou.kodriver.domain.usecase.SaveReadoutStartSoundEnabledStateUseCase
import java.io.IOException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal fun createViewModel(
    simulatorRepository: SimulatorPreferencesRepository,
    readoutRepository: AutoReadoutPreferencesRepository,
    queueRepository: QueuePreferencesRepository,
    startSoundRepository: ReadoutStartSoundEnabledPreferencesRepository,
) = AutoReadoutListViewModel(
    simulatorUseCases =
        SimulatorUseCases(
            observeSelectedSimulator = ObserveSelectedSimulatorUseCase(simulatorRepository),
        ),
    autoReadoutOrderUseCases =
        AutoReadoutOrderUseCases(
            observeAutoReadoutOrder = ObserveAutoReadoutOrderUseCase(readoutRepository),
            resolveAutoReadoutOrder = ResolveAutoReadoutOrderUseCase(),
            saveAutoReadoutOrder = SaveAutoReadoutOrderUseCase(readoutRepository),
        ),
    autoReadoutEnabledUseCases =
        AutoReadoutEnabledUseCases(
            observeAutoReadoutEnabledStates = ObserveAutoReadoutEnabledStatesUseCase(readoutRepository),
            saveAutoReadoutEnabledState = SaveAutoReadoutEnabledStateUseCase(readoutRepository),
        ),
    queueUseCases =
        QueueUseCases(
            observeQueueEnabledStates = ObserveQueueEnabledStatesUseCase(queueRepository),
            saveQueueEnabledState = SaveQueueEnabledStateUseCase(queueRepository),
        ),
    startSoundUseCases =
        StartSoundUseCases(
            observeReadoutStartSoundEnabledStates = ObserveReadoutStartSoundEnabledStatesUseCase(startSoundRepository),
            saveReadoutStartSoundEnabledState = SaveReadoutStartSoundEnabledStateUseCase(startSoundRepository),
        ),
)

@OptIn(ExperimentalCoroutinesApi::class)
class AutoReadoutListViewModelTest {
    init {
        registerAllReadoutItemKeys()
    }

    private val gt7DefaultOrder =
        listOf(
            Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
            Gt7Ps5ReadoutItemKey.RemainingFuel.Root,
            Gt7Ps5ReadoutItemKey.TyreTemperature.Root,
            Gt7Ps5ReadoutItemKey.MyBestLap.Root,
        )

    private val gt7MovedOrder =
        listOf(
            Gt7Ps5ReadoutItemKey.RemainingFuel.Root,
            Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
            Gt7Ps5ReadoutItemKey.TyreTemperature.Root,
            Gt7Ps5ReadoutItemKey.MyBestLap.Root,
        )

    private val testDispatcher = UnconfinedTestDispatcher()

    private val simulatorRepository: SimulatorPreferencesRepository = mockk()

    private val readoutRepository: AutoReadoutPreferencesRepository = mockk()

    private val queueRepository: QueuePreferencesRepository = mockk()

    private val startSoundRepository: ReadoutStartSoundEnabledPreferencesRepository = mockk()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `デフォルトのLmuWindowsが選択されアイテムが読み込まれる`() =
        runTest {
            val simulatorFlow = MutableStateFlow(Simulator.LmuWindows)
            val enabledStatesFlow = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
            val orderFlow = MutableStateFlow<List<ReadoutItemKey>>(emptyList())
            every { simulatorRepository.selectedSimulator() } returns simulatorFlow
            every { readoutRepository.observeAutoReadoutEnabledStates("lmu_windows") } returns enabledStatesFlow
            every { readoutRepository.observeAutoReadoutOrder("lmu_windows") } returns orderFlow
            every { queueRepository.observeQueueEnabledStates() } returns MutableStateFlow(emptyMap())
            every { startSoundRepository.observeStartSoundEnabledStates() } returns MutableStateFlow(emptyMap())
            val viewModel =
                createViewModel(simulatorRepository, readoutRepository, queueRepository, startSoundRepository)

            val state = viewModel.uiState.first()
            assertEquals(Simulator.LmuWindows, state.selectedSimulator)
            assertEquals(
                listOf(
                    LmuWindowsReadoutItemKey.Flag.Root,
                    LmuWindowsReadoutItemKey.VehicleApproach.Root,
                    LmuWindowsReadoutItemKey.PitTiming.Root,
                    LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                    LmuWindowsReadoutItemKey.RemainingFuel.Root,
                    LmuWindowsReadoutItemKey.TyreWear.Root,
                    LmuWindowsReadoutItemKey.TyreTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeWear.Root,
                    LmuWindowsReadoutItemKey.VehicleDamage.Root,
                    LmuWindowsReadoutItemKey.MyBestLap.Root,
                    LmuWindowsReadoutItemKey.FfbClipping.Root,
                ),
                state.items,
            )
            assertEquals(false, state.autoReadoutEnabledStates[LmuWindowsReadoutItemKey.VehicleDamage.Root])
            assertEquals(false, state.autoReadoutEnabledStates[LmuWindowsReadoutItemKey.BrakeWear.Root])
            assertEquals(true, state.queueEnabledStates[LmuWindowsReadoutItemKey.BrakeWear.Root])
            assertEquals(true, state.startSoundEnabledStates[LmuWindowsReadoutItemKey.BrakeWear.Root])
            assertEquals(false, state.autoReadoutEnabledStates[LmuWindowsReadoutItemKey.MyBestLap.Root])
            verify(exactly = 1) { simulatorRepository.selectedSimulator() }
            confirmVerified(simulatorRepository)
        }

    @Test
    fun `moveItemでアイテムの順序を変更できる`() =
        runTest {
            val simulatorFlow = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            every { simulatorRepository.selectedSimulator() } returns simulatorFlow
            every { readoutRepository.observeAutoReadoutEnabledStates("lmu_windows") } returns
                MutableStateFlow(emptyMap())
            every { readoutRepository.observeAutoReadoutOrder("lmu_windows") } returns MutableStateFlow(emptyList())
            val movedOrder =
                listOf(
                    LmuWindowsReadoutItemKey.VehicleApproach.Root,
                    LmuWindowsReadoutItemKey.Flag.Root,
                    LmuWindowsReadoutItemKey.PitTiming.Root,
                    LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                    LmuWindowsReadoutItemKey.RemainingFuel.Root,
                    LmuWindowsReadoutItemKey.TyreWear.Root,
                    LmuWindowsReadoutItemKey.TyreTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeWear.Root,
                    LmuWindowsReadoutItemKey.VehicleDamage.Root,
                    LmuWindowsReadoutItemKey.MyBestLap.Root,
                    LmuWindowsReadoutItemKey.FfbClipping.Root,
                )
            coEvery { readoutRepository.saveAutoReadoutOrder("lmu_windows", movedOrder) } returns Unit
            every { queueRepository.observeQueueEnabledStates() } returns MutableStateFlow(emptyMap())
            every { startSoundRepository.observeStartSoundEnabledStates() } returns MutableStateFlow(emptyMap())
            val viewModel =
                createViewModel(simulatorRepository, readoutRepository, queueRepository, startSoundRepository)

            simulatorFlow.update { Simulator.LmuWindows }
            viewModel.moveItem(0, 1)

            assertEquals(
                listOf(
                    LmuWindowsReadoutItemKey.VehicleApproach.Root,
                    LmuWindowsReadoutItemKey.Flag.Root,
                    LmuWindowsReadoutItemKey.PitTiming.Root,
                    LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                    LmuWindowsReadoutItemKey.RemainingFuel.Root,
                    LmuWindowsReadoutItemKey.TyreWear.Root,
                    LmuWindowsReadoutItemKey.TyreTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeWear.Root,
                    LmuWindowsReadoutItemKey.VehicleDamage.Root,
                    LmuWindowsReadoutItemKey.MyBestLap.Root,
                    LmuWindowsReadoutItemKey.FfbClipping.Root,
                ),
                viewModel.uiState.first().items,
            )
            coVerify(exactly = 1) {
                readoutRepository.saveAutoReadoutOrder(
                    "lmu_windows",
                    listOf(
                        LmuWindowsReadoutItemKey.VehicleApproach.Root,
                        LmuWindowsReadoutItemKey.Flag.Root,
                        LmuWindowsReadoutItemKey.PitTiming.Root,
                        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                        LmuWindowsReadoutItemKey.RemainingFuel.Root,
                        LmuWindowsReadoutItemKey.TyreWear.Root,
                        LmuWindowsReadoutItemKey.TyreTemperature.Root,
                        LmuWindowsReadoutItemKey.BrakeTemperature.Root,
                        LmuWindowsReadoutItemKey.BrakeWear.Root,
                        LmuWindowsReadoutItemKey.VehicleDamage.Root,
                        LmuWindowsReadoutItemKey.MyBestLap.Root,
                        LmuWindowsReadoutItemKey.FfbClipping.Root,
                    ),
                )
            }
            verify(exactly = 1) { simulatorRepository.selectedSimulator() }
            verify(exactly = 1) { readoutRepository.observeAutoReadoutEnabledStates("lmu_windows") }
            verify(exactly = 1) { readoutRepository.observeAutoReadoutOrder("lmu_windows") }
            coVerify(exactly = 1) { readoutRepository.saveAutoReadoutOrder("lmu_windows", movedOrder) }
            verify(exactly = 1) { queueRepository.observeQueueEnabledStates() }
            verify(exactly = 1) { startSoundRepository.observeStartSoundEnabledStates() }
            confirmVerified(readoutRepository, simulatorRepository, queueRepository, startSoundRepository)
        }

    @Test
    fun `onReadoutEnabledChangedでON_OFF状態がRepositoryに保存される`() =
        runTest {
            val simulatorFlow = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val enabledStatesFlow = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
            every { simulatorRepository.selectedSimulator() } returns simulatorFlow
            every { readoutRepository.observeAutoReadoutEnabledStates("lmu_windows") } returns enabledStatesFlow
            every { readoutRepository.observeAutoReadoutOrder("lmu_windows") } returns MutableStateFlow(emptyList())
            coEvery {
                readoutRepository.saveAutoReadoutEnabledState(
                    "lmu_windows",
                    LmuWindowsReadoutItemKey.VehicleApproach.Root,
                    false,
                )
            } answers {
                enabledStatesFlow.update { it + (LmuWindowsReadoutItemKey.VehicleApproach.Root to false) }
            }
            every { queueRepository.observeQueueEnabledStates() } returns MutableStateFlow(emptyMap())
            every { startSoundRepository.observeStartSoundEnabledStates() } returns MutableStateFlow(emptyMap())
            val viewModel =
                createViewModel(simulatorRepository, readoutRepository, queueRepository, startSoundRepository)

            simulatorFlow.update { Simulator.LmuWindows }
            viewModel.onReadoutEnabledChanged(LmuWindowsReadoutItemKey.VehicleApproach.Root, false)

            assertEquals(
                false,
                viewModel.uiState.first().autoReadoutEnabledStates[LmuWindowsReadoutItemKey.VehicleApproach.Root],
            )
            coVerify(exactly = 1) {
                readoutRepository.saveAutoReadoutEnabledState(
                    "lmu_windows",
                    LmuWindowsReadoutItemKey.VehicleApproach.Root,
                    false,
                )
            }
            verify(exactly = 1) { simulatorRepository.selectedSimulator() }
            verify(exactly = 1) { readoutRepository.observeAutoReadoutEnabledStates("lmu_windows") }
            verify(exactly = 1) { readoutRepository.observeAutoReadoutOrder("lmu_windows") }
            verify(exactly = 1) { queueRepository.observeQueueEnabledStates() }
            verify(exactly = 1) { startSoundRepository.observeStartSoundEnabledStates() }
            confirmVerified(readoutRepository, simulatorRepository, queueRepository, startSoundRepository)
        }

    @Test
    fun `シミュレーターを選択するとRepositoryから永続化済みのON_OFF状態が読み込まれる`() =
        runTest {
            val simulatorFlow = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            every { simulatorRepository.selectedSimulator() } returns simulatorFlow
            every { readoutRepository.observeAutoReadoutEnabledStates("lmu_windows") } returns
                MutableStateFlow(mapOf(LmuWindowsReadoutItemKey.Flag.Root to false))
            every { readoutRepository.observeAutoReadoutOrder("lmu_windows") } returns MutableStateFlow(emptyList())
            every { queueRepository.observeQueueEnabledStates() } returns MutableStateFlow(emptyMap())
            every { startSoundRepository.observeStartSoundEnabledStates() } returns MutableStateFlow(emptyMap())
            val viewModel =
                createViewModel(simulatorRepository, readoutRepository, queueRepository, startSoundRepository)

            simulatorFlow.update { Simulator.LmuWindows }

            assertEquals(false, viewModel.uiState.first().autoReadoutEnabledStates[LmuWindowsReadoutItemKey.Flag.Root])
        }

    @Test
    fun `シミュレーターを選択するとRepositoryから永続化済みの順序が読み込まれる`() =
        runTest {
            val simulatorFlow = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            every { simulatorRepository.selectedSimulator() } returns simulatorFlow
            every { readoutRepository.observeAutoReadoutEnabledStates("lmu_windows") } returns
                MutableStateFlow(emptyMap())
            every { readoutRepository.observeAutoReadoutOrder("lmu_windows") } returns
                MutableStateFlow(
                    listOf(LmuWindowsReadoutItemKey.Flag.Root, LmuWindowsReadoutItemKey.VehicleApproach.Root),
                )
            every { queueRepository.observeQueueEnabledStates() } returns MutableStateFlow(emptyMap())
            every { startSoundRepository.observeStartSoundEnabledStates() } returns MutableStateFlow(emptyMap())
            val viewModel =
                createViewModel(simulatorRepository, readoutRepository, queueRepository, startSoundRepository)

            simulatorFlow.update { Simulator.LmuWindows }

            assertEquals(
                listOf(
                    LmuWindowsReadoutItemKey.Flag.Root,
                    LmuWindowsReadoutItemKey.VehicleApproach.Root,
                    LmuWindowsReadoutItemKey.PitTiming.Root,
                    LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                    LmuWindowsReadoutItemKey.RemainingFuel.Root,
                    LmuWindowsReadoutItemKey.TyreWear.Root,
                    LmuWindowsReadoutItemKey.TyreTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeWear.Root,
                    LmuWindowsReadoutItemKey.VehicleDamage.Root,
                    LmuWindowsReadoutItemKey.MyBestLap.Root,
                    LmuWindowsReadoutItemKey.FfbClipping.Root,
                ),
                viewModel.uiState.first().items,
            )
        }

    @Test
    fun `moveItemで変更した順序がRepositoryに保存される`() =
        runTest {
            val simulatorFlow = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val orderFlow = MutableStateFlow<List<ReadoutItemKey>>(emptyList())
            every { simulatorRepository.selectedSimulator() } returns simulatorFlow
            every { readoutRepository.observeAutoReadoutEnabledStates("lmu_windows") } returns
                MutableStateFlow(emptyMap())
            every { readoutRepository.observeAutoReadoutOrder("lmu_windows") } returns orderFlow
            val movedOrder =
                listOf(
                    LmuWindowsReadoutItemKey.VehicleApproach.Root,
                    LmuWindowsReadoutItemKey.Flag.Root,
                    LmuWindowsReadoutItemKey.PitTiming.Root,
                    LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                    LmuWindowsReadoutItemKey.RemainingFuel.Root,
                    LmuWindowsReadoutItemKey.TyreWear.Root,
                    LmuWindowsReadoutItemKey.TyreTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeWear.Root,
                    LmuWindowsReadoutItemKey.VehicleDamage.Root,
                    LmuWindowsReadoutItemKey.MyBestLap.Root,
                    LmuWindowsReadoutItemKey.FfbClipping.Root,
                )
            coEvery { readoutRepository.saveAutoReadoutOrder("lmu_windows", movedOrder) } answers {
                orderFlow.update { movedOrder }
            }
            every { queueRepository.observeQueueEnabledStates() } returns MutableStateFlow(emptyMap())
            every { startSoundRepository.observeStartSoundEnabledStates() } returns MutableStateFlow(emptyMap())
            val viewModel =
                createViewModel(simulatorRepository, readoutRepository, queueRepository, startSoundRepository)

            simulatorFlow.update { Simulator.LmuWindows }
            viewModel.moveItem(0, 1)

            assertEquals(
                listOf(
                    LmuWindowsReadoutItemKey.VehicleApproach.Root,
                    LmuWindowsReadoutItemKey.Flag.Root,
                    LmuWindowsReadoutItemKey.PitTiming.Root,
                    LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                    LmuWindowsReadoutItemKey.RemainingFuel.Root,
                    LmuWindowsReadoutItemKey.TyreWear.Root,
                    LmuWindowsReadoutItemKey.TyreTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeWear.Root,
                    LmuWindowsReadoutItemKey.VehicleDamage.Root,
                    LmuWindowsReadoutItemKey.MyBestLap.Root,
                    LmuWindowsReadoutItemKey.FfbClipping.Root,
                ),
                orderFlow.value,
            )
        }

    @Test
    fun `連続moveItemではRepository更新より最後のmoveItem結果を優先して表示する`() =
        runTest {
            val simulatorFlow = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            every { simulatorRepository.selectedSimulator() } returns simulatorFlow
            every { readoutRepository.observeAutoReadoutEnabledStates("lmu_windows") } returns
                MutableStateFlow(emptyMap())
            every { readoutRepository.observeAutoReadoutOrder("lmu_windows") } returns MutableStateFlow(emptyList())
            val firstMovedOrder =
                listOf(
                    LmuWindowsReadoutItemKey.VehicleApproach.Root,
                    LmuWindowsReadoutItemKey.Flag.Root,
                    LmuWindowsReadoutItemKey.PitTiming.Root,
                    LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                    LmuWindowsReadoutItemKey.RemainingFuel.Root,
                    LmuWindowsReadoutItemKey.TyreWear.Root,
                    LmuWindowsReadoutItemKey.TyreTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeWear.Root,
                    LmuWindowsReadoutItemKey.VehicleDamage.Root,
                    LmuWindowsReadoutItemKey.MyBestLap.Root,
                    LmuWindowsReadoutItemKey.FfbClipping.Root,
                )
            val secondMovedOrder =
                listOf(
                    LmuWindowsReadoutItemKey.Flag.Root,
                    LmuWindowsReadoutItemKey.VehicleApproach.Root,
                    LmuWindowsReadoutItemKey.PitTiming.Root,
                    LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                    LmuWindowsReadoutItemKey.RemainingFuel.Root,
                    LmuWindowsReadoutItemKey.TyreWear.Root,
                    LmuWindowsReadoutItemKey.TyreTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeWear.Root,
                    LmuWindowsReadoutItemKey.VehicleDamage.Root,
                    LmuWindowsReadoutItemKey.MyBestLap.Root,
                    LmuWindowsReadoutItemKey.FfbClipping.Root,
                )
            coEvery { readoutRepository.saveAutoReadoutOrder("lmu_windows", firstMovedOrder) } returns Unit
            coEvery { readoutRepository.saveAutoReadoutOrder("lmu_windows", secondMovedOrder) } returns Unit
            every { queueRepository.observeQueueEnabledStates() } returns MutableStateFlow(emptyMap())
            every { startSoundRepository.observeStartSoundEnabledStates() } returns MutableStateFlow(emptyMap())
            val viewModel =
                createViewModel(simulatorRepository, readoutRepository, queueRepository, startSoundRepository)

            simulatorFlow.update { Simulator.LmuWindows }
            viewModel.moveItem(0, 1) // [tyre_temperature, flag, vehicle_approach, vehicle_damage, my_best_lap]
            viewModel.moveItem(0, 1) // [flag, tyre_temperature, vehicle_approach, vehicle_damage, my_best_lap]（初期順序に戻る）

            assertEquals(
                listOf(
                    LmuWindowsReadoutItemKey.Flag.Root,
                    LmuWindowsReadoutItemKey.VehicleApproach.Root,
                    LmuWindowsReadoutItemKey.PitTiming.Root,
                    LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                    LmuWindowsReadoutItemKey.RemainingFuel.Root,
                    LmuWindowsReadoutItemKey.TyreWear.Root,
                    LmuWindowsReadoutItemKey.TyreTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeTemperature.Root,
                    LmuWindowsReadoutItemKey.BrakeWear.Root,
                    LmuWindowsReadoutItemKey.VehicleDamage.Root,
                    LmuWindowsReadoutItemKey.MyBestLap.Root,
                    LmuWindowsReadoutItemKey.FfbClipping.Root,
                ),
                viewModel.uiState.first().items,
            )
        }

    @Test
    fun `並べ替えが保存された後のリセットでは既定の順序を表示する`() =
        runTest {
            val orderFlow = MutableStateFlow<List<ReadoutItemKey>>(emptyList())
            every { simulatorRepository.selectedSimulator() } returns MutableStateFlow(Simulator.Gt7Ps5)
            every { readoutRepository.observeAutoReadoutEnabledStates("gt7_ps5") } returns MutableStateFlow(emptyMap())
            every { readoutRepository.observeAutoReadoutOrder("gt7_ps5") } returns orderFlow
            coEvery { readoutRepository.saveAutoReadoutOrder("gt7_ps5", gt7MovedOrder) } returns Unit
            every { queueRepository.observeQueueEnabledStates() } returns MutableStateFlow(emptyMap())
            every { startSoundRepository.observeStartSoundEnabledStates() } returns MutableStateFlow(emptyMap())
            val viewModel =
                createViewModel(simulatorRepository, readoutRepository, queueRepository, startSoundRepository)

            viewModel.moveItem(0, 1)
            orderFlow.value = gt7MovedOrder
            orderFlow.value = emptyList()

            assertEquals(gt7DefaultOrder, viewModel.uiState.value.items)
        }

    @Test
    fun `並べ替えの保存に失敗した場合は保存済みの順序を表示する`() =
        runTest {
            val error = IOException("fail")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            try {
                every { simulatorRepository.selectedSimulator() } returns MutableStateFlow(Simulator.Gt7Ps5)
                every { readoutRepository.observeAutoReadoutEnabledStates("gt7_ps5") } returns
                    MutableStateFlow(emptyMap())
                every { readoutRepository.observeAutoReadoutOrder("gt7_ps5") } returns MutableStateFlow(emptyList())
                coEvery { readoutRepository.saveAutoReadoutOrder("gt7_ps5", gt7MovedOrder) } throws error
                every { queueRepository.observeQueueEnabledStates() } returns MutableStateFlow(emptyMap())
                every { startSoundRepository.observeStartSoundEnabledStates() } returns MutableStateFlow(emptyMap())
                val viewModel =
                    createViewModel(simulatorRepository, readoutRepository, queueRepository, startSoundRepository)

                viewModel.moveItem(0, 1)

                assertEquals(gt7DefaultOrder, viewModel.uiState.value.items)
                verify(exactly = 1) { captureError(error) }
                confirmVerified(errorCapture)
            } finally {
                unmockkStatic(errorCapture)
            }
        }

    @Test
    fun `先の並べ替えの保存が完了しても後の並べ替え結果を表示し続ける`() =
        runTest {
            val orderFlow = MutableStateFlow<List<ReadoutItemKey>>(emptyList())
            val firstSave = CompletableDeferred<Unit>()
            val secondSave = CompletableDeferred<Unit>()
            val secondOrder = listOf(gt7MovedOrder[0], gt7MovedOrder[2], gt7MovedOrder[1], gt7MovedOrder[3])
            every { simulatorRepository.selectedSimulator() } returns MutableStateFlow(Simulator.Gt7Ps5)
            every { readoutRepository.observeAutoReadoutEnabledStates("gt7_ps5") } returns MutableStateFlow(emptyMap())
            every { readoutRepository.observeAutoReadoutOrder("gt7_ps5") } returns orderFlow
            coEvery { readoutRepository.saveAutoReadoutOrder("gt7_ps5", gt7MovedOrder) } coAnswers
                { firstSave.await() }
            coEvery { readoutRepository.saveAutoReadoutOrder("gt7_ps5", secondOrder) } coAnswers
                { secondSave.await() }
            every { queueRepository.observeQueueEnabledStates() } returns MutableStateFlow(emptyMap())
            every { startSoundRepository.observeStartSoundEnabledStates() } returns MutableStateFlow(emptyMap())
            val viewModel =
                createViewModel(simulatorRepository, readoutRepository, queueRepository, startSoundRepository)

            viewModel.moveItem(0, 1)
            viewModel.moveItem(1, 2)
            orderFlow.value = gt7MovedOrder
            firstSave.complete(Unit)

            assertEquals(secondOrder, viewModel.uiState.value.items)

            orderFlow.value = secondOrder
            secondSave.complete(Unit)
            orderFlow.value = emptyList()

            assertEquals(gt7DefaultOrder, viewModel.uiState.value.items)
        }

    @Test
    fun `gt7_ps5を選択するとGT7用の読み上げアイテムが表示される`() =
        runTest {
            val simulatorFlow = MutableStateFlow<Simulator>(Simulator.Gt7Ps5)
            every { simulatorRepository.selectedSimulator() } returns simulatorFlow
            every { readoutRepository.observeAutoReadoutEnabledStates("gt7_ps5") } returns MutableStateFlow(emptyMap())
            every { readoutRepository.observeAutoReadoutOrder("gt7_ps5") } returns MutableStateFlow(emptyList())
            every { queueRepository.observeQueueEnabledStates() } returns MutableStateFlow(emptyMap())
            every { startSoundRepository.observeStartSoundEnabledStates() } returns MutableStateFlow(emptyMap())
            val viewModel =
                createViewModel(simulatorRepository, readoutRepository, queueRepository, startSoundRepository)

            val state = viewModel.uiState.first()
            assertEquals(Simulator.Gt7Ps5, state.selectedSimulator)
            assertEquals(
                listOf(
                    Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                    Gt7Ps5ReadoutItemKey.RemainingFuel.Root,
                    Gt7Ps5ReadoutItemKey.TyreTemperature.Root,
                    Gt7Ps5ReadoutItemKey.MyBestLap.Root,
                ),
                state.items,
            )
        }

    @Test
    fun `gt7_ps5を選択すると共通Repositoryから燃料残り周回数の保存済みON_OFF状態が表示される`() =
        runTest {
            val simulatorFlow = MutableStateFlow<Simulator>(Simulator.Gt7Ps5)
            every { simulatorRepository.selectedSimulator() } returns simulatorFlow
            every { readoutRepository.observeAutoReadoutEnabledStates("gt7_ps5") } returns
                MutableStateFlow(mapOf(Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root to false))
            every { readoutRepository.observeAutoReadoutOrder("gt7_ps5") } returns MutableStateFlow(emptyList())
            every { queueRepository.observeQueueEnabledStates() } returns MutableStateFlow(emptyMap())
            every { startSoundRepository.observeStartSoundEnabledStates() } returns MutableStateFlow(emptyMap())
            val viewModel =
                createViewModel(simulatorRepository, readoutRepository, queueRepository, startSoundRepository)

            assertEquals(
                false,
                viewModel.uiState.first().autoReadoutEnabledStates[Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root],
            )
        }

    @Test
    fun `ON_OFF状態はシミュレーターと項目ごとに共通Repositoryへ保存される`() =
        runTest {
            val simulatorFlow = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val gt7EnabledFlow = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
            val lmuEnabledFlow = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
            every { simulatorRepository.selectedSimulator() } returns simulatorFlow
            every { readoutRepository.observeAutoReadoutEnabledStates("gt7_ps5") } returns gt7EnabledFlow
            every { readoutRepository.observeAutoReadoutEnabledStates("lmu_windows") } returns lmuEnabledFlow
            every { readoutRepository.observeAutoReadoutOrder("gt7_ps5") } returns MutableStateFlow(emptyList())
            every { readoutRepository.observeAutoReadoutOrder("lmu_windows") } returns MutableStateFlow(emptyList())
            coEvery {
                readoutRepository.saveAutoReadoutEnabledState(
                    "gt7_ps5",
                    Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                    false,
                )
            } answers {
                gt7EnabledFlow.update { it + (Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root to false) }
            }
            coEvery {
                readoutRepository.saveAutoReadoutEnabledState(
                    "lmu_windows",
                    LmuWindowsReadoutItemKey.MyBestLap.Root,
                    true,
                )
            } answers {
                lmuEnabledFlow.update { it + (LmuWindowsReadoutItemKey.MyBestLap.Root to true) }
            }
            every { queueRepository.observeQueueEnabledStates() } returns MutableStateFlow(emptyMap())
            every { startSoundRepository.observeStartSoundEnabledStates() } returns MutableStateFlow(emptyMap())
            val viewModel =
                createViewModel(simulatorRepository, readoutRepository, queueRepository, startSoundRepository)

            simulatorFlow.update { Simulator.Gt7Ps5 }
            viewModel.onReadoutEnabledChanged(Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root, false)

            assertEquals(false, gt7EnabledFlow.value[Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root])

            simulatorFlow.update { Simulator.LmuWindows }
            viewModel.onReadoutEnabledChanged(LmuWindowsReadoutItemKey.MyBestLap.Root, true)

            assertEquals(true, lmuEnabledFlow.value[LmuWindowsReadoutItemKey.MyBestLap.Root])
        }

    @Test
    fun `onReadoutEnabledChangedで保存が失敗しても記録して例外を伝播させない`() =
        runTest {
            val error = IOException("fail")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            try {
                val simulatorFlow = MutableStateFlow<Simulator>(Simulator.LmuWindows)
                val enabledStatesFlow = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
                every { simulatorRepository.selectedSimulator() } returns simulatorFlow
                every { readoutRepository.observeAutoReadoutEnabledStates("lmu_windows") } returns enabledStatesFlow
                every { readoutRepository.observeAutoReadoutOrder("lmu_windows") } returns MutableStateFlow(emptyList())
                coEvery {
                    readoutRepository.saveAutoReadoutEnabledState(
                        "lmu_windows",
                        LmuWindowsReadoutItemKey.VehicleApproach.Root,
                        false,
                    )
                } throws error
                every { queueRepository.observeQueueEnabledStates() } returns MutableStateFlow(emptyMap())
                every { startSoundRepository.observeStartSoundEnabledStates() } returns MutableStateFlow(emptyMap())
                val viewModel =
                    createViewModel(simulatorRepository, readoutRepository, queueRepository, startSoundRepository)

                simulatorFlow.update { Simulator.LmuWindows }
                viewModel.onReadoutEnabledChanged(LmuWindowsReadoutItemKey.VehicleApproach.Root, false)

                coVerify(exactly = 1) {
                    readoutRepository.saveAutoReadoutEnabledState(
                        "lmu_windows",
                        LmuWindowsReadoutItemKey.VehicleApproach.Root,
                        false,
                    )
                }
                verify(exactly = 1) { simulatorRepository.selectedSimulator() }
                verify(exactly = 1) { readoutRepository.observeAutoReadoutEnabledStates("lmu_windows") }
                verify(exactly = 1) { readoutRepository.observeAutoReadoutOrder("lmu_windows") }
                verify(exactly = 1) { queueRepository.observeQueueEnabledStates() }
                verify(exactly = 1) { startSoundRepository.observeStartSoundEnabledStates() }
                verify(exactly = 1) { captureError(error) }
                confirmVerified(
                    errorCapture,
                    readoutRepository,
                    simulatorRepository,
                    queueRepository,
                    startSoundRepository,
                )
            } finally {
                unmockkStatic(errorCapture)
            }
        }
}
