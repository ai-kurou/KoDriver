package kurou.kodriver.feature.autoreadoutlist

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutPreferencesRepository
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.repository.QueuePreferencesRepository
import kurou.kodriver.domain.repository.ReadoutStartSoundEnabledPreferencesRepository
import kurou.kodriver.domain.repository.SimulatorPreferencesRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AutoReadoutListViewModelIracingWindowsTest {
    init {
        registerAllReadoutItemKeys()
    }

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
    fun `iracing_windowsはフラッグと車両接近とインシデントポイントと燃料残量と燃料残り周回数と自己ベストラップを表示してスイッチを保存し選択できる`() =
        runTest {
            val key = IracingWindowsReadoutItemKey.Flag.Root
            every { simulatorRepository.selectedSimulator() } returns
                MutableStateFlow<Simulator>(Simulator.IracingWindows)
            every { readoutRepository.observeAutoReadoutEnabledStates("iracing_windows") } returns
                MutableStateFlow(emptyMap())
            every { readoutRepository.observeAutoReadoutOrder("iracing_windows") } returns MutableStateFlow(emptyList())
            every { queueRepository.observeQueueEnabledStates() } returns MutableStateFlow(emptyMap())
            every { startSoundRepository.observeStartSoundEnabledStates() } returns MutableStateFlow(emptyMap())
            coEvery { readoutRepository.saveAutoReadoutEnabledState("iracing_windows", key, true) } returns Unit
            coEvery { startSoundRepository.saveStartSoundEnabledState(key, false) } returns Unit
            coEvery { queueRepository.saveQueueEnabledState(key, false) } returns Unit
            val viewModel =
                createViewModel(
                    simulatorRepository = simulatorRepository,
                    readoutRepository = readoutRepository,
                    queueRepository = queueRepository,
                    startSoundRepository = startSoundRepository,
                )

            assertEquals(
                listOf<ReadoutItemKey>(
                    key,
                    IracingWindowsReadoutItemKey.VehicleApproach.Root,
                    IracingWindowsReadoutItemKey.IncidentPoint.Root,
                    IracingWindowsReadoutItemKey.EngineWarning.Root,
                    IracingWindowsReadoutItemKey.RemainingFuel.Root,
                    IracingWindowsReadoutItemKey.RemainingFuelLaps.Root,
                    IracingWindowsReadoutItemKey.MyBestLap.Root,
                    IracingWindowsReadoutItemKey.FfbClipping.Root,
                    IracingWindowsReadoutItemKey.PitLimiter.Root,
                ),
                viewModel.uiState.first().items,
            )
            viewModel.onReadoutEnabledChanged(key, true)
            viewModel.onStartSoundEnabledChanged(key, false)
            viewModel.onQueueEnabledChanged(key, false)
            viewModel.onItemSelected(key)
            assertEquals(IracingWindowsAutoReadoutListItemType.Flag, viewModel.uiState.first().selectedItem)

            coVerify(exactly = 1) { readoutRepository.saveAutoReadoutEnabledState("iracing_windows", key, true) }
            coVerify(exactly = 1) { startSoundRepository.saveStartSoundEnabledState(key, false) }
            coVerify(exactly = 1) { queueRepository.saveQueueEnabledState(key, false) }
            verify(exactly = 1) { simulatorRepository.selectedSimulator() }
            verify(exactly = 1) { readoutRepository.observeAutoReadoutEnabledStates("iracing_windows") }
            verify(exactly = 1) { readoutRepository.observeAutoReadoutOrder("iracing_windows") }
            verify(exactly = 1) { queueRepository.observeQueueEnabledStates() }
            verify(exactly = 1) { startSoundRepository.observeStartSoundEnabledStates() }
            confirmVerified(simulatorRepository, readoutRepository, queueRepository, startSoundRepository)
        }
}
