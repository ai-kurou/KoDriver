package kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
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
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentPointTarget
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsIncidentPointPreferencesRepository
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsIncidentPointReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsIncidentPointTargetUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsIncidentPointReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsIncidentPointTargetUseCase
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import java.io.IOException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class IracingWindowsAutoReadoutIncidentPointDetailViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    private val repository: IracingWindowsIncidentPointPreferencesRepository = mockk()

    private val enabledRepository: AutoReadoutPreferencesRepository = mockk()

    private val speakText: SpeakTextUseCase = mockk()
    private val playStartSound: PlayStartSoundForKeyUseCase = mockk()
    private val checkAvailable: CheckTextToSpeechAvailableUseCase = mockk()
    private val observeVolume: ObserveSoundVolumeUseCase = mockk()
    private val targetFlow = MutableStateFlow(IracingWindowsIncidentPointTarget.TEAM)
    private val textFlow = MutableStateFlow(IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() =
        IracingWindowsAutoReadoutIncidentPointDetailViewModel(
            incidentPointUseCases =
                IncidentPointUseCases(
                    observeEnabledStates = ObserveAutoReadoutEnabledStatesUseCase(enabledRepository),
                    saveEnabledState = SaveAutoReadoutEnabledStateUseCase(enabledRepository),
                    observeTarget = ObserveIracingWindowsIncidentPointTargetUseCase(repository),
                    saveTarget = SaveIracingWindowsIncidentPointTargetUseCase(repository),
                ),
            readout =
                IncidentPointReadoutUseCases(
                    ObserveIracingWindowsIncidentPointReadoutTextUseCase(repository),
                    SaveIracingWindowsIncidentPointReadoutTextUseCase(repository),
                    speakText,
                    playStartSound,
                    checkAvailable,
                    observeVolume,
                ),
        )

    @Test
    fun `初期状態はデフォルト値のUiStateを返す`() =
        runTest {
            every { repository.observeReadoutText() } returns textFlow
            every { repository.observeTarget() } returns targetFlow
            coEvery { checkAvailable() } returns false
            every {
                enabledRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            } returns MutableStateFlow(emptyMap())
            val viewModel = createViewModel()

            assertEquals(IracingWindowsAutoReadoutIncidentPointDetailUiState(), viewModel.uiState.first())
            verify(exactly = 1) { enabledRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id) }
            verify(exactly = 1) { repository.observeReadoutText() }
            verify(exactly = 1) { repository.observeTarget() }
            confirmVerified(repository, enabledRepository)
        }

    @Test
    fun `onEnabledChangedを呼ぶとuiStateのenabledが更新される`() =
        runTest {
            every { repository.observeReadoutText() } returns textFlow
            every { repository.observeTarget() } returns targetFlow
            coEvery { checkAvailable() } returns false
            val enabledStatesFlow = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
            every { enabledRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id) } returns
                enabledStatesFlow
            coEvery {
                enabledRepository.saveAutoReadoutEnabledState(
                    Simulator.IracingWindows.id,
                    IracingWindowsReadoutItemKey.IncidentPoint.DetailEnabled,
                    false,
                )
            } answers {
                enabledStatesFlow.update { it + (IracingWindowsReadoutItemKey.IncidentPoint.DetailEnabled to false) }
            }
            val viewModel = createViewModel()

            viewModel.onEnabledChanged(false)

            assertEquals(false, viewModel.uiState.first().enabled)
            verify(exactly = 1) { enabledRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id) }
            coVerify(exactly = 1) {
                enabledRepository.saveAutoReadoutEnabledState(
                    Simulator.IracingWindows.id,
                    IracingWindowsReadoutItemKey.IncidentPoint.DetailEnabled,
                    false,
                )
            }
            verify(exactly = 1) { repository.observeReadoutText() }
            verify(exactly = 1) { repository.observeTarget() }
            confirmVerified(repository, enabledRepository)
        }

    @Test
    fun `文言の監視と保存をUiStateに反映する`() =
        runTest {
            every {
                enabledRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            } returns MutableStateFlow(emptyMap())
            every { repository.observeReadoutText() } returns textFlow
            every { repository.observeTarget() } returns targetFlow
            coEvery { checkAvailable() } returns true
            coEvery { repository.saveReadoutText("更新{points}") } answers
                { textFlow.update { "更新{points}" } }
            val viewModel = createViewModel()
            assertEquals(IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT, viewModel.uiState.first().readoutText)
            assertEquals(true, viewModel.uiState.first().isTextToSpeechAvailable)
            viewModel.onReadoutTextChanged(" 更新{points} ")
            assertEquals("更新{points}", viewModel.uiState.first().readoutText)
            verify(exactly = 1) { repository.observeReadoutText() }
            verify(exactly = 1) { repository.observeTarget() }
            coVerify(exactly = 1) { repository.saveReadoutText("更新{points}") }
            verify(exactly = 1) { enabledRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id) }
            confirmVerified(repository, enabledRepository)
        }

    @Test
    fun `サンプル値に置換して開始音の後に試聴する`() =
        runTest {
            every {
                enabledRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            } returns MutableStateFlow(emptyMap())
            every { repository.observeReadoutText() } returns textFlow
            every { repository.observeTarget() } returns targetFlow
            coEvery { checkAvailable() } returns true
            every { observeVolume() } returns MutableStateFlow(60)
            coEvery { playStartSound(IracingWindowsReadoutItemKey.IncidentPoint.Root) } returns Unit
            coEvery { speakText("更新4{unknown}", volume = 60) } returns Unit
            createViewModel().onReadoutTextPreviewClicked("更新{points}{unknown}")
            coVerify(exactly = 1) { playStartSound(IracingWindowsReadoutItemKey.IncidentPoint.Root) }
            coVerify(exactly = 1) { speakText("更新4{unknown}", volume = 60) }
            coVerifyOrder {
                playStartSound(IracingWindowsReadoutItemKey.IncidentPoint.Root)
                speakText("更新4{unknown}", volume = 60)
            }
            verify(exactly = 1) { observeVolume() }
            confirmVerified(playStartSound, speakText, observeVolume)
        }

    @Test
    fun `TTS利用不可を反映し試聴しない`() =
        runTest {
            every {
                enabledRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            } returns MutableStateFlow(emptyMap())
            every { repository.observeReadoutText() } returns textFlow
            every { repository.observeTarget() } returns targetFlow
            coEvery { checkAvailable() } returns false
            val viewModel = createViewModel()
            assertEquals(false, viewModel.uiState.first().isTextToSpeechAvailable)
            viewModel.onReadoutTextPreviewClicked("注意")
            verify(exactly = 0) { observeVolume() }
            coVerify(exactly = 0) { playStartSound(IracingWindowsReadoutItemKey.IncidentPoint.Root) }
            coVerify(exactly = 0) { speakText("注意", volume = 60) }
            confirmVerified(observeVolume, playStartSound, speakText)
        }

    @Test
    fun `ペインを離れると開始音待機中の試聴を停止する`() =
        runTest {
            every {
                enabledRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            } returns MutableStateFlow(emptyMap())
            every { repository.observeReadoutText() } returns textFlow
            every { repository.observeTarget() } returns targetFlow
            coEvery { checkAvailable() } returns true
            every { observeVolume() } returns MutableStateFlow(60)
            val viewModel = createViewModel()
            val pendingStartSound = CompletableDeferred<Unit>()
            coEvery { playStartSound(IracingWindowsReadoutItemKey.IncidentPoint.Root) } coAnswers
                { pendingStartSound.await() }
            viewModel.onReadoutTextPreviewClicked("更新{points}{unknown}")
            viewModel.onPreviewStopped()
            pendingStartSound.complete(Unit)
            coVerify(exactly = 1) { playStartSound(IracingWindowsReadoutItemKey.IncidentPoint.Root) }
            coVerify(exactly = 0) { speakText("更新4{unknown}", volume = 60) }
            verify(exactly = 1) { observeVolume() }
            confirmVerified(playStartSound, speakText, observeVolume)
        }

    @Test
    fun `onReadoutTextChangedで保存が失敗しても記録して例外を伝播させない`() =
        runTest {
            val error = IOException("fail")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            try {
                every {
                    enabledRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
                } returns MutableStateFlow(emptyMap())
                every { repository.observeReadoutText() } returns textFlow
                every { repository.observeTarget() } returns targetFlow
                coEvery { checkAvailable() } returns true
                coEvery { repository.saveReadoutText("更新{points}") } throws error
                val viewModel = createViewModel()
                viewModel.onReadoutTextChanged(" 更新{points} ")
                verify(exactly = 1) { repository.observeReadoutText() }
                verify(exactly = 1) { repository.observeTarget() }
                coVerify(exactly = 1) { repository.saveReadoutText("更新{points}") }
                verify(exactly = 1) { enabledRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id) }
                verify(exactly = 1) { captureError(error) }
                confirmVerified(errorCapture, repository, enabledRepository)
            } finally {
                unmockkStatic(errorCapture)
            }
        }

    @Test
    fun `対象を選ぶと保存してUiStateに反映する`() =
        runTest {
            val target = IracingWindowsIncidentPointTarget.MY
            every {
                enabledRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            } returns MutableStateFlow(emptyMap())
            every { repository.observeReadoutText() } returns textFlow
            every { repository.observeTarget() } returns targetFlow
            coEvery { checkAvailable() } returns false
            coEvery { repository.saveTarget(target) } answers { targetFlow.update { target } }
            val viewModel = createViewModel()

            viewModel.onTargetSelected(target)

            assertEquals(target, viewModel.uiState.first().target)
            verify(exactly = 1) { repository.observeReadoutText() }
            verify(exactly = 1) { repository.observeTarget() }
            coVerify(exactly = 1) { repository.saveTarget(target) }
            verify(exactly = 1) { enabledRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id) }
            confirmVerified(repository, enabledRepository)
        }
}
