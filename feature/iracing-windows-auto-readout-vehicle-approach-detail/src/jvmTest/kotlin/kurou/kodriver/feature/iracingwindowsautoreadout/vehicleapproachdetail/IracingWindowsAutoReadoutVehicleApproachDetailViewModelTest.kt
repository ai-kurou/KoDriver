package kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail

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
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachReadoutTextPreferencesRepository
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachSkipFirstLapUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachSustainedDurationUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsVehicleApproachEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsVehicleApproachReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsVehicleApproachSkipFirstLapUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsVehicleApproachSustainedDurationUseCase
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.SpeechOptions
import kurou.kodriver.domain.repository.SoundVolumePreferencesRepository
import kurou.kodriver.domain.repository.TextToSpeechRepository
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.ObserveVoicePitchUseCase
import kurou.kodriver.domain.usecase.ObserveVoiceSpeedUseCase
import kurou.kodriver.domain.usecase.ObserveVoiceUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class IracingWindowsAutoReadoutVehicleApproachDetailViewModelTest {
    private val repository: IracingWindowsVehicleApproachPreferencesRepository = mockk()
    private val texts: IracingWindowsVehicleApproachReadoutTextPreferencesRepository = mockk()
    private val ttsEngine: TextToSpeechEngine = mockk()
    private val tts: TextToSpeechRepository = mockk()
    private val observeVoice: ObserveVoiceUseCase = mockk()
    private val observeVoiceSpeed: ObserveVoiceSpeedUseCase = mockk()
    private val observeVoicePitch: ObserveVoicePitchUseCase = mockk()
    private val volumes: SoundVolumePreferencesRepository = mockk()
    private val root = IracingWindowsReadoutItemKey.VehicleApproach.Root

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() =
        IracingWindowsAutoReadoutVehicleApproachDetailViewModel(
            settings =
                VehicleApproachSettingsUseCases(
                    ObserveIracingWindowsVehicleApproachEnabledStatesUseCase(repository),
                    SaveIracingWindowsVehicleApproachEnabledStateUseCase(repository),
                    ObserveIracingWindowsVehicleApproachSustainedDurationUseCase(repository),
                    SaveIracingWindowsVehicleApproachSustainedDurationUseCase(repository),
                    ObserveIracingWindowsVehicleApproachSkipFirstLapUseCase(repository),
                    SaveIracingWindowsVehicleApproachSkipFirstLapUseCase(repository),
                ),
            readoutTexts =
                VehicleApproachReadoutTextUseCases(
                    ObserveIracingWindowsVehicleApproachReadoutTextUseCase(texts),
                    SaveIracingWindowsVehicleApproachReadoutTextUseCase(texts),
                ),
            speakText = SpeakTextUseCase(tts, observeVoice, observeVoiceSpeed, observeVoicePitch),
            playStartSoundForKey = PlayStartSoundForKeyUseCase(ttsEngine),
            checkTextToSpeechAvailable = CheckTextToSpeechAvailableUseCase(tts),
            observeSoundVolume = ObserveSoundVolumeUseCase(volumes),
        )

    private fun stubObservations() {
        every { repository.observeEnabledStates() } returns MutableStateFlow(emptyMap())
        every { repository.observeSustainedDurationSeconds() } returns flowOf(5)
        every { repository.observeSkipFirstLap() } returns flowOf(false)
        VehicleApproachReadoutItem.entries.forEach {
            every { texts.observeText(it.textKey) } returns flowOf(it.name)
        }
        coEvery { tts.isAvailable() } returns true
    }

    private fun verifyObservations() {
        verify(exactly = 1) { repository.observeEnabledStates() }
        verify(exactly = 1) { repository.observeSustainedDurationSeconds() }
        verify(exactly = 1) { repository.observeSkipFirstLap() }
        VehicleApproachReadoutItem.entries.forEach {
            verify(exactly = 1) { texts.observeText(it.textKey) }
        }
        coVerify(exactly = 1) { tts.isAvailable() }
    }

    @Test
    fun `保存済みの設定と文言を UiState に反映する`() =
        runTest {
            stubObservations()

            val state = createViewModel().uiState.first { it.isTextToSpeechAvailable }

            assertEquals(
                IracingWindowsAutoReadoutVehicleApproachDetailUiState(
                    sustainedDurationSeconds = 5,
                    skipFirstLap = false,
                    texts = VehicleApproachReadoutItem.entries.associateWith { it.name },
                    isTextToSpeechAvailable = true,
                ),
                state,
            )
            verifyObservations()
            confirmVerified(repository, texts, tts)
        }

    @Test
    fun `スイッチと秒数の操作を保存する`() =
        runTest {
            stubObservations()
            coEvery {
                repository.saveEnabledState(IracingWindowsReadoutItemKey.VehicleApproach.StartReadout, false)
            } returns Unit
            coEvery {
                repository.saveEnabledState(IracingWindowsReadoutItemKey.VehicleApproach.Sustained, true)
            } returns Unit
            coEvery { repository.saveSustainedDurationSeconds(9) } returns Unit
            coEvery { repository.saveSustainedDurationSeconds(7) } returns Unit
            coEvery { repository.saveSkipFirstLap(true) } returns Unit
            val viewModel = createViewModel()

            viewModel.onSkipFirstLapChanged(true)
            viewModel.onStartReadoutEnabledChanged(false)
            viewModel.onSustainedReadoutEnabledChanged(true)
            viewModel.onSustainedDurationSecondsChanged(9)
            viewModel.onSustainedDurationSecondsReset()

            coVerify(exactly = 1) {
                repository.saveEnabledState(IracingWindowsReadoutItemKey.VehicleApproach.StartReadout, false)
            }
            coVerify(exactly = 1) {
                repository.saveEnabledState(IracingWindowsReadoutItemKey.VehicleApproach.Sustained, true)
            }
            coVerify(exactly = 1) { repository.saveSkipFirstLap(true) }
            coVerify(exactly = 1) { repository.saveSustainedDurationSeconds(9) }
            coVerify(exactly = 1) { repository.saveSustainedDurationSeconds(7) }
            verifyObservations()
            confirmVerified(repository, texts, tts)
        }

    @Test
    fun `文言の変更とリセットを項目ごとのキーへ保存する`() =
        runTest {
            stubObservations()
            VehicleApproachReadoutItem.entries.forEach {
                coEvery { texts.saveText(it.textKey, "変更") } returns Unit
                coEvery { texts.saveText(it.textKey, it.defaultText) } returns Unit
            }
            val viewModel = createViewModel()

            VehicleApproachReadoutItem.entries.forEach {
                viewModel.onTextChanged(it, " 変更 ")
                viewModel.onTextReset(it)
            }

            VehicleApproachReadoutItem.entries.forEach {
                coVerify(exactly = 1) { texts.saveText(it.textKey, "変更") }
                coVerify(exactly = 1) { texts.saveText(it.textKey, it.defaultText) }
            }
            verifyObservations()
            confirmVerified(repository, texts, tts)
        }

    @Test
    fun `試聴は車両接近の開始音を鳴らしてから読み上げる`() =
        runTest {
            stubObservations()
            stubSpeechSettings()
            coEvery { ttsEngine.playStartSound(root) } returns Unit
            val options = SpeechOptions(42, "voice-a", 1.0f, 1.0f)
            coEvery { tts.speak("カーレフト", false, options) } returns Unit
            val viewModel = createViewModel()

            viewModel.onPreviewClicked("カーレフト")

            coVerify(exactly = 1) { ttsEngine.playStartSound(root) }
            coVerify(exactly = 1) { tts.speak("カーレフト", false, options) }
            verify(exactly = 1) { volumes.volume() }
            verify(exactly = 1) { observeVoice() }
            verify(exactly = 1) { observeVoiceSpeed() }
            verify(exactly = 1) { observeVoicePitch() }
            verifyObservations()
            confirmVerified(
                repository,
                texts,
                tts,
                ttsEngine,
                volumes,
                observeVoice,
                observeVoiceSpeed,
                observeVoicePitch,
            )
        }

    @Test
    fun `ペインを離れると開始音待機中の試聴を停止する`() =
        runTest {
            stubObservations()
            stubSpeechSettings()
            val pendingStartSound = CompletableDeferred<Unit>()
            coEvery { ttsEngine.playStartSound(root) } coAnswers { pendingStartSound.await() }
            val viewModel = createViewModel()

            viewModel.onPreviewClicked("カーレフト")
            viewModel.onPreviewStopped()
            pendingStartSound.complete(Unit)

            coVerify(exactly = 1) { ttsEngine.playStartSound(root) }
            verify(exactly = 1) { volumes.volume() }
            verify(exactly = 0) { observeVoice() }
            verify(exactly = 0) { observeVoiceSpeed() }
            verify(exactly = 0) { observeVoicePitch() }
            verifyObservations()
            confirmVerified(
                repository,
                texts,
                tts,
                ttsEngine,
                volumes,
                observeVoice,
                observeVoiceSpeed,
                observeVoicePitch,
            )
        }

    private fun stubSpeechSettings() {
        every { volumes.volume() } returns flowOf(42)
        every { observeVoice() } returns flowOf("voice-a")
        every { observeVoiceSpeed() } returns flowOf(1.0f)
        every { observeVoicePitch() } returns flowOf(1.0f)
    }
}
