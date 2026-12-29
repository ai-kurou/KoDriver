package kurou.kodriver.feature.iracingwindowsautoreadout.remainingfuellapsdetail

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
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutPreferencesRepository
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelLapsPreferencesRepository
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsThresholdLapsUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsRemainingFuelLapsReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsRemainingFuelLapsThresholdLapsUseCase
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
class IracingWindowsAutoReadoutRemainingFuelLapsDetailViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    private val repository: IracingWindowsRemainingFuelLapsPreferencesRepository = mockk()

    private val autoReadoutPreferencesRepository: AutoReadoutPreferencesRepository = mockk()

    private val speakText: SpeakTextUseCase = mockk()
    private val playStartSound: PlayStartSoundForKeyUseCase = mockk()
    private val checkAvailable: CheckTextToSpeechAvailableUseCase = mockk()
    private val observeVolume: ObserveSoundVolumeUseCase = mockk()
    private val textFlow = MutableStateFlow(IRACING_WINDOWS_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT)

    private val emptyTextFlow = MutableStateFlow(IRACING_WINDOWS_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT)

    private val enabledStatesFlow = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() =
        IracingWindowsAutoReadoutRemainingFuelLapsDetailViewModel(
            remainingFuelLapsUseCases =
                RemainingFuelLapsUseCases(
                    observeThreshold =
                        ObserveIracingWindowsRemainingFuelLapsThresholdLapsUseCase(repository),
                    saveThreshold =
                        SaveIracingWindowsRemainingFuelLapsThresholdLapsUseCase(repository),
                    observeAutoReadoutEnabledStates =
                        ObserveAutoReadoutEnabledStatesUseCase(autoReadoutPreferencesRepository),
                    saveAutoReadoutEnabledState =
                        SaveAutoReadoutEnabledStateUseCase(autoReadoutPreferencesRepository),
                ),
            readout =
                RemainingFuelLapsReadoutUseCases(
                    ObserveIracingWindowsRemainingFuelLapsReadoutTextUseCase(repository),
                    SaveIracingWindowsRemainingFuelLapsReadoutTextUseCase(repository),
                    ObserveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase(repository),
                    SaveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase(repository),
                    speakText,
                    playStartSound,
                    checkAvailable,
                    observeVolume,
                ),
        )

    @Test
    fun `初期状態はリポジトリのデフォルト値を反映したUiStateを返す`() =
        runTest {
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            } returns
                enabledStatesFlow
            every { repository.observeReadoutText() } returns textFlow
            every { repository.observeEmptyReadoutText() } returns emptyTextFlow
            coEvery { checkAvailable() } returns true
            every { repository.observeThresholdLaps() } returns MutableStateFlow(3)
            val viewModel = createViewModel()
            assertEquals(IracingWindowsAutoReadoutRemainingFuelLapsDetailUiState(), viewModel.uiState.value)

            assertEquals(
                IracingWindowsAutoReadoutRemainingFuelLapsDetailUiState(
                    remainingFuelLaps = 3,
                    enabled = true,
                    readoutText = IRACING_WINDOWS_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT,
                    isTextToSpeechAvailable = true,
                ),
                viewModel.uiState.first(),
            )
            verify(exactly = 1) { repository.observeReadoutText() }
            verify(exactly = 1) { repository.observeEmptyReadoutText() }
            verify(exactly = 1) { repository.observeThresholdLaps() }
            verify(exactly = 1) {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            }
            confirmVerified(repository, autoReadoutPreferencesRepository)
        }

    @Test
    fun `onRemainingFuelLapsChangedを呼ぶとuiStateのremainingFuelLapsが更新される`() =
        runTest {
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            } returns
                enabledStatesFlow
            every { repository.observeReadoutText() } returns textFlow
            every { repository.observeEmptyReadoutText() } returns emptyTextFlow
            coEvery { checkAvailable() } returns true
            val thresholdFlow = MutableStateFlow(4)
            every { repository.observeThresholdLaps() } returns thresholdFlow
            coEvery { repository.saveThresholdLaps(3) } answers { thresholdFlow.update { 3 } }
            val viewModel = createViewModel()

            viewModel.onRemainingFuelLapsChanged(3)

            assertEquals(3, viewModel.uiState.first().remainingFuelLaps)
            verify(exactly = 1) { repository.observeReadoutText() }
            verify(exactly = 1) { repository.observeEmptyReadoutText() }
            verify(exactly = 1) { repository.observeThresholdLaps() }
            verify(exactly = 1) {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            }
            coVerify(exactly = 1) { repository.saveThresholdLaps(3) }
            confirmVerified(repository, autoReadoutPreferencesRepository)
        }

    @Test
    fun `onResetRemainingFuelLapsを呼ぶとremainingFuelLapsがデフォルト値3に戻る`() =
        runTest {
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            } returns
                enabledStatesFlow
            every { repository.observeReadoutText() } returns textFlow
            every { repository.observeEmptyReadoutText() } returns emptyTextFlow
            coEvery { checkAvailable() } returns true
            val thresholdFlow = MutableStateFlow(4)
            every { repository.observeThresholdLaps() } returns thresholdFlow
            coEvery { repository.saveThresholdLaps(3) } answers { thresholdFlow.update { 3 } }
            val viewModel = createViewModel()

            viewModel.onResetRemainingFuelLaps()

            assertEquals(3, viewModel.uiState.first().remainingFuelLaps)
            verify(exactly = 1) { repository.observeReadoutText() }
            verify(exactly = 1) { repository.observeEmptyReadoutText() }
            verify(exactly = 1) { repository.observeThresholdLaps() }
            verify(exactly = 1) {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            }
            coVerify(exactly = 1) { repository.saveThresholdLaps(3) }
            confirmVerified(repository, autoReadoutPreferencesRepository)
        }

    @Test
    fun `onEnabledChangedにfalseを渡すとuiStateのenabledがfalseになる`() =
        runTest {
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            } returns
                enabledStatesFlow
            every { repository.observeReadoutText() } returns textFlow
            every { repository.observeEmptyReadoutText() } returns emptyTextFlow
            coEvery { checkAvailable() } returns true
            every { repository.observeThresholdLaps() } returns MutableStateFlow(3)
            coEvery {
                autoReadoutPreferencesRepository.saveAutoReadoutEnabledState(
                    Simulator.IracingWindows.id,
                    IracingWindowsReadoutItemKey.RemainingFuelLaps.DetailEnabled,
                    false,
                )
            } answers {
                enabledStatesFlow.update {
                    it + (IracingWindowsReadoutItemKey.RemainingFuelLaps.DetailEnabled to false)
                }
            }
            val viewModel = createViewModel()

            viewModel.onEnabledChanged(false)

            assertEquals(false, viewModel.uiState.first().enabled)
            verify(exactly = 1) { repository.observeReadoutText() }
            verify(exactly = 1) { repository.observeEmptyReadoutText() }
            verify(exactly = 1) { repository.observeThresholdLaps() }
            verify(exactly = 1) {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            }
            coVerify(exactly = 1) {
                autoReadoutPreferencesRepository.saveAutoReadoutEnabledState(
                    Simulator.IracingWindows.id,
                    IracingWindowsReadoutItemKey.RemainingFuelLaps.DetailEnabled,
                    false,
                )
            }
            confirmVerified(repository, autoReadoutPreferencesRepository)
        }

    @Test
    fun `文言の監視と保存をUiStateに反映する`() =
        runTest {
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            } returns
                enabledStatesFlow
            every { repository.observeReadoutText() } returns textFlow
            every { repository.observeEmptyReadoutText() } returns emptyTextFlow
            coEvery { checkAvailable() } returns true
            every { repository.observeThresholdLaps() } returns MutableStateFlow(4)
            coEvery { repository.saveReadoutText("残り{laps}周") } answers { textFlow.update { "残り{laps}周" } }
            val viewModel = createViewModel()
            assertEquals(
                IRACING_WINDOWS_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT,
                viewModel.uiState.first().readoutText,
            )
            viewModel.onReadoutTextChanged(" 残り{laps}周 ")
            assertEquals("残り{laps}周", viewModel.uiState.first().readoutText)
            verify(exactly = 1) { repository.observeReadoutText() }
            verify(exactly = 1) { repository.observeEmptyReadoutText() }
            verify(exactly = 1) { repository.observeThresholdLaps() }
            coVerify(exactly = 1) { repository.saveReadoutText("残り{laps}周") }
            confirmVerified(repository)
        }

    @Test
    fun `保存値と異なっても画面に表示中の閾値に置換して開始音の後に試聴する`() =
        runTest {
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            } returns
                enabledStatesFlow
            every { repository.observeReadoutText() } returns textFlow
            every { repository.observeEmptyReadoutText() } returns emptyTextFlow
            coEvery { checkAvailable() } returns true
            val threshold = MutableStateFlow(4)
            every { repository.observeThresholdLaps() } returns threshold
            every { observeVolume() } returns MutableStateFlow(60)
            coEvery { playStartSound(IracingWindowsReadoutItemKey.RemainingFuelLaps.Root) } returns Unit
            coEvery { speakText("残り4周", volume = 60) } returns Unit
            coEvery { speakText("残り5周", volume = 60) } returns Unit
            val viewModel = createViewModel()
            val collection =
                backgroundScope.launch(
                    UnconfinedTestDispatcher(testScheduler),
                ) { viewModel.uiState.collect {} }
            assertEquals(4, viewModel.uiState.first().remainingFuelLaps)
            viewModel.onReadoutTextPreviewClicked("残り{laps}周", 4)
            // 保存済みの閾値が4周のままでも、画面に表示中の5周で試聴する。
            viewModel.onReadoutTextPreviewClicked("残り{laps}周", 5)
            assertEquals(4, viewModel.uiState.first().remainingFuelLaps)
            coVerify(exactly = 2) { playStartSound(IracingWindowsReadoutItemKey.RemainingFuelLaps.Root) }
            coVerify(exactly = 1) { speakText("残り4周", volume = 60) }
            coVerify(exactly = 1) { speakText("残り5周", volume = 60) }
            coVerifyOrder {
                playStartSound(IracingWindowsReadoutItemKey.RemainingFuelLaps.Root)
                speakText("残り4周", volume = 60)
                playStartSound(IracingWindowsReadoutItemKey.RemainingFuelLaps.Root)
                speakText("残り5周", volume = 60)
            }
            verify(exactly = 2) { observeVolume() }
            confirmVerified(playStartSound, speakText, observeVolume)
            collection.cancel()
        }

    @Test
    fun `TTS利用不可を反映し試聴しない`() =
        runTest {
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            } returns
                enabledStatesFlow
            every { repository.observeReadoutText() } returns textFlow
            every { repository.observeEmptyReadoutText() } returns emptyTextFlow
            coEvery { checkAvailable() } returns false
            every { repository.observeThresholdLaps() } returns MutableStateFlow(4)
            val viewModel = createViewModel()
            assertEquals(false, viewModel.uiState.first().isTextToSpeechAvailable)
            viewModel.onReadoutTextPreviewClicked("注意", 4)
            viewModel.onEmptyReadoutTextPreviewClicked("注意")
            verify(exactly = 0) { observeVolume() }
            coVerify(exactly = 0) { playStartSound(IracingWindowsReadoutItemKey.RemainingFuelLaps.Root) }
            coVerify(exactly = 0) { speakText("注意", volume = 60) }
            confirmVerified(observeVolume, playStartSound, speakText)
        }

    @Test
    fun `燃料なし用の文言を保存して反映する`() =
        runTest {
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            } returns
                enabledStatesFlow
            every { repository.observeReadoutText() } returns textFlow
            every { repository.observeEmptyReadoutText() } returns emptyTextFlow
            coEvery { checkAvailable() } returns true
            every { repository.observeThresholdLaps() } returns MutableStateFlow(3)
            coEvery { repository.saveEmptyReadoutText("燃料切れ") } answers { emptyTextFlow.update { "燃料切れ" } }
            val viewModel = createViewModel()
            assertEquals("燃料は残り1周未満", viewModel.uiState.first().emptyReadoutText)
            viewModel.onEmptyReadoutTextChanged(" 燃料切れ ")
            assertEquals("燃料切れ", viewModel.uiState.first().emptyReadoutText)
            verify(exactly = 1) { repository.observeReadoutText() }
            verify(exactly = 1) { repository.observeEmptyReadoutText() }
            verify(exactly = 1) { repository.observeThresholdLaps() }
            coVerify(exactly = 1) { repository.saveEmptyReadoutText("燃料切れ") }
            confirmVerified(repository)
        }

    @Test
    fun `燃料なし用の文言は置換せず開始音の後に試聴する`() =
        runTest {
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            } returns
                enabledStatesFlow
            every { repository.observeReadoutText() } returns textFlow
            every { repository.observeEmptyReadoutText() } returns emptyTextFlow
            coEvery { checkAvailable() } returns true
            every { repository.observeThresholdLaps() } returns MutableStateFlow(3)
            every { observeVolume() } returns MutableStateFlow(60)
            coEvery { playStartSound(IracingWindowsReadoutItemKey.RemainingFuelLaps.Root) } returns Unit
            coEvery { speakText("燃料なし{laps}", volume = 60) } returns Unit
            createViewModel().onEmptyReadoutTextPreviewClicked("燃料なし{laps}")
            coVerify(exactly = 1) { playStartSound(IracingWindowsReadoutItemKey.RemainingFuelLaps.Root) }
            coVerify(exactly = 1) { speakText("燃料なし{laps}", volume = 60) }
            coVerifyOrder {
                playStartSound(IracingWindowsReadoutItemKey.RemainingFuelLaps.Root)
                speakText("燃料なし{laps}", volume = 60)
            }
            verify(exactly = 1) { observeVolume() }
            confirmVerified(playStartSound, speakText, observeVolume)
        }

    @Test
    fun `ペインを離れると開始音待機中の試聴を停止する`() =
        runTest {
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
            } returns
                enabledStatesFlow
            every { repository.observeReadoutText() } returns textFlow
            every { repository.observeEmptyReadoutText() } returns emptyTextFlow
            coEvery { checkAvailable() } returns true
            val threshold = MutableStateFlow(4)
            every { repository.observeThresholdLaps() } returns threshold
            every { observeVolume() } returns MutableStateFlow(60)
            val viewModel = createViewModel()
            val collection =
                backgroundScope.launch(
                    UnconfinedTestDispatcher(testScheduler),
                ) { viewModel.uiState.collect {} }
            assertEquals(4, viewModel.uiState.first().remainingFuelLaps)
            val pendingStartSound = CompletableDeferred<Unit>()
            coEvery { playStartSound(IracingWindowsReadoutItemKey.RemainingFuelLaps.Root) } coAnswers
                { pendingStartSound.await() }
            viewModel.onReadoutTextPreviewClicked("残り{laps}周", 4)
            viewModel.onPreviewStopped()
            pendingStartSound.complete(Unit)
            coVerify(exactly = 1) { playStartSound(IracingWindowsReadoutItemKey.RemainingFuelLaps.Root) }
            coVerify(exactly = 0) { speakText("残り4周", volume = 60) }
            verify(exactly = 1) { observeVolume() }
            confirmVerified(playStartSound, speakText, observeVolume)
            collection.cancel()
        }

    @Test
    fun `onRemainingFuelLapsChangedで保存が失敗しても記録して例外を伝播させない`() =
        runTest {
            val error = IOException("fail")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            try {
                every {
                    autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
                } returns enabledStatesFlow
                every { repository.observeReadoutText() } returns textFlow
                every { repository.observeEmptyReadoutText() } returns emptyTextFlow
                coEvery { checkAvailable() } returns true
                val thresholdFlow = MutableStateFlow(4)
                every { repository.observeThresholdLaps() } returns thresholdFlow
                coEvery { repository.saveThresholdLaps(3) } throws error
                val viewModel = createViewModel()

                viewModel.onRemainingFuelLapsChanged(3)

                verify(exactly = 1) { repository.observeReadoutText() }
                verify(exactly = 1) { repository.observeEmptyReadoutText() }
                verify(exactly = 1) { repository.observeThresholdLaps() }
                verify(exactly = 1) {
                    autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id)
                }
                coVerify(exactly = 1) { repository.saveThresholdLaps(3) }
                verify(exactly = 1) { captureError(error) }
                confirmVerified(errorCapture, repository, autoReadoutPreferencesRepository)
            } finally {
                unmockkStatic(errorCapture)
            }
        }
}
