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
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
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
class AutoReadoutListViewModelAcrWindowsTest {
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
    fun `acr_windowsはブレーキ温度とタイヤ空気圧を表示して3つのスイッチを保存する`() =
        runTest {
            val key = AcrWindowsReadoutItemKey.BrakeTemperature.Root
            every { simulatorRepository.selectedSimulator() } returns MutableStateFlow<Simulator>(Simulator.AcrWindows)
            every { readoutRepository.observeAutoReadoutEnabledStates("acr_windows") } returns
                MutableStateFlow(emptyMap())
            every { readoutRepository.observeAutoReadoutOrder("acr_windows") } returns MutableStateFlow(emptyList())
            every { queueRepository.observeQueueEnabledStates() } returns MutableStateFlow(emptyMap())
            every { startSoundRepository.observeStartSoundEnabledStates() } returns MutableStateFlow(emptyMap())
            coEvery { readoutRepository.saveAutoReadoutEnabledState("acr_windows", key, true) } returns Unit
            coEvery { startSoundRepository.saveStartSoundEnabledState(key, false) } returns Unit
            coEvery { queueRepository.saveQueueEnabledState(key, false) } returns Unit
            val viewModel =
                createViewModel(
                    simulatorRepository = simulatorRepository,
                    readoutRepository = readoutRepository,
                    queueRepository = queueRepository,
                    startSoundRepository = startSoundRepository,
                )

            val tyrePressure = AcrWindowsReadoutItemKey.TyrePressure.Root
            val remainingDistance = AcrWindowsReadoutItemKey.RemainingDistance.Root
            assertEquals(listOf<ReadoutItemKey>(key, tyrePressure, remainingDistance), viewModel.uiState.first().items)
            viewModel.onReadoutEnabledChanged(key, true)
            viewModel.onStartSoundEnabledChanged(key, false)
            viewModel.onQueueEnabledChanged(key, false)

            viewModel.onItemSelected(key)
            assertEquals(AcrWindowsAutoReadoutListItemType.BrakeTemperature, viewModel.uiState.first().selectedItem)
            viewModel.onItemSelected(tyrePressure)
            assertEquals(AcrWindowsAutoReadoutListItemType.TyrePressure, viewModel.uiState.first().selectedItem)
            viewModel.onItemSelected(remainingDistance)
            assertEquals(AcrWindowsAutoReadoutListItemType.RemainingDistance, viewModel.uiState.first().selectedItem)

            coVerify(exactly = 1) { readoutRepository.saveAutoReadoutEnabledState("acr_windows", key, true) }
            coVerify(exactly = 1) { startSoundRepository.saveStartSoundEnabledState(key, false) }
            coVerify(exactly = 1) { queueRepository.saveQueueEnabledState(key, false) }
            verify(exactly = 1) { simulatorRepository.selectedSimulator() }
            verify(exactly = 1) { readoutRepository.observeAutoReadoutEnabledStates("acr_windows") }
            verify(exactly = 1) { readoutRepository.observeAutoReadoutOrder("acr_windows") }
            verify(exactly = 1) { queueRepository.observeQueueEnabledStates() }
            verify(exactly = 1) { startSoundRepository.observeStartSoundEnabledStates() }
            confirmVerified(simulatorRepository, readoutRepository, queueRepository, startSoundRepository)
        }
}
