package kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutPreferencesRepository
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFfbClippingPreferencesRepository
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class IracingWindowsAutoReadoutFfbClippingDetailViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()
    private val repository: IracingWindowsFfbClippingPreferencesRepository = mockk()
    private val enabledRepository: AutoReadoutPreferencesRepository = mockk()
    private val enabledFlow = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
    private val ttsEngine: TextToSpeechEngine = mockk()
    private val checkAvailable: CheckTextToSpeechAvailableUseCase = mockk()
    private val observeVolume: ObserveSoundVolumeUseCase = mockk()
    private val speakText: SpeakTextUseCase = mockk()
    private val textFlow = MutableStateFlow(IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        every { repository.observeReadoutText() } returns textFlow
        every { enabledRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id) } returns enabledFlow
        coEvery { checkAvailable() } returns true
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() =
        IracingWindowsAutoReadoutFfbClippingDetailViewModel(
            observeReadoutText = ObserveIracingWindowsFfbClippingReadoutTextUseCase(repository),
            saveReadoutText = SaveIracingWindowsFfbClippingReadoutTextUseCase(repository),
            speakText = speakText,
            playStartSoundForKey = PlayStartSoundForKeyUseCase(ttsEngine),
            checkTextToSpeechAvailable = checkAvailable,
            observeSoundVolume = observeVolume,
            enabledUseCases =
                FfbClippingEnabledUseCases(
                    ObserveAutoReadoutEnabledStatesUseCase(enabledRepository),
                    SaveAutoReadoutEnabledStateUseCase(enabledRepository),
                ),
        )

    private fun verifyObservers() {
        verify(exactly = 1) { repository.observeReadoutText() }
        verify(exactly = 1) { enabledRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id) }
        coVerify(exactly = 1) { checkAvailable() }
        confirmVerified(repository, enabledRepository, checkAvailable)
    }

    @Test
    fun `初期状態は既定文言とTTS可否を返す`() =
        runTest {
            val viewModel = createViewModel()

            assertEquals(
                IracingWindowsAutoReadoutFfbClippingDetailUiState(isTextToSpeechAvailable = true),
                viewModel.uiState.first(),
            )
            verifyObservers()
        }

    @Test
    fun `有効スイッチの変更をDetailEnabledへ保存し状態へ反映する`() =
        runTest {
            coEvery {
                enabledRepository.saveAutoReadoutEnabledState(
                    Simulator.IracingWindows.id,
                    IracingWindowsReadoutItemKey.FfbClipping.DetailEnabled,
                    false,
                )
            } answers { enabledFlow.update { it + (IracingWindowsReadoutItemKey.FfbClipping.DetailEnabled to false) } }
            val viewModel = createViewModel()
            assertEquals(true, viewModel.uiState.first().enabled)

            viewModel.onEnabledChanged(false)

            assertEquals(false, viewModel.uiState.first().enabled)
            coVerify(exactly = 1) {
                enabledRepository.saveAutoReadoutEnabledState(
                    Simulator.IracingWindows.id,
                    IracingWindowsReadoutItemKey.FfbClipping.DetailEnabled,
                    false,
                )
            }
            verifyObservers()
        }

    @Test
    fun `入力文言を正規化して保存し状態へ反映し既定へ戻せる`() =
        runTest {
            coEvery { repository.saveReadoutText("ステアリング限界") } answers { textFlow.update { "ステアリング限界" } }
            coEvery { repository.saveReadoutText(IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT) } answers {
                textFlow.update { IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT }
            }
            val viewModel = createViewModel()

            viewModel.onReadoutTextChanged("  ステアリング限界  ")
            assertEquals("ステアリング限界", viewModel.uiState.first().readoutText)
            viewModel.onReadoutTextReset()
            assertEquals(IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT, viewModel.uiState.first().readoutText)

            coVerify(exactly = 1) { repository.saveReadoutText("ステアリング限界") }
            coVerify(exactly = 1) { repository.saveReadoutText(IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT) }
            verifyObservers()
        }

    @Test
    fun `試聴はRoot開始音の完了後に入力文言を指定音量で読み上げる`() =
        runTest {
            val calls = mutableListOf<String>()
            every { observeVolume() } returns flowOf(42)
            coEvery { ttsEngine.playStartSound(IracingWindowsReadoutItemKey.FfbClipping.Root) } answers
                { calls += "start" }
            coEvery { speakText("ステアリング限界", volume = 42) } answers { calls += "text" }
            val viewModel = createViewModel()

            viewModel.onPreviewClicked("ステアリング限界")

            assertEquals(listOf("start", "text"), calls)
            verify(exactly = 1) { observeVolume() }
            coVerify(exactly = 1) { ttsEngine.playStartSound(IracingWindowsReadoutItemKey.FfbClipping.Root) }
            coVerify(exactly = 1) { speakText("ステアリング限界", volume = 42) }
            confirmVerified(observeVolume, ttsEngine, speakText)
            verifyObservers()
        }

    @Test
    fun `ペインを離れると開始音待機中の試聴を停止する`() =
        runTest {
            every { observeVolume() } returns flowOf(42)
            val viewModel = createViewModel()
            val pendingStartSound = CompletableDeferred<Unit>()
            coEvery { ttsEngine.playStartSound(IracingWindowsReadoutItemKey.FfbClipping.Root) } coAnswers
                { pendingStartSound.await() }

            viewModel.onPreviewClicked("ステアリング限界")
            viewModel.onPreviewStopped()
            pendingStartSound.complete(Unit)

            verify(exactly = 1) { observeVolume() }
            coVerify(exactly = 1) { ttsEngine.playStartSound(IracingWindowsReadoutItemKey.FfbClipping.Root) }
            coVerify(exactly = 0) { speakText("ステアリング限界", volume = 42) }
            confirmVerified(observeVolume, ttsEngine, speakText)
            verifyObservers()
        }
}
