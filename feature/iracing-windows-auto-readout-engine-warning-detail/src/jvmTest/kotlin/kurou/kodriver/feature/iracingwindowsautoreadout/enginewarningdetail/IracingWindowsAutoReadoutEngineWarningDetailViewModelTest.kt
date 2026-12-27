package kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsEngineWarningPreferencesRepository
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsEngineWarningEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsEngineWarningReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsEngineWarningEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsEngineWarningReadoutTextUseCase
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
class IracingWindowsAutoReadoutEngineWarningDetailViewModelTest {
    private val repository: IracingWindowsEngineWarningPreferencesRepository = mockk()
    private val tts: TextToSpeechRepository = mockk()
    private val ttsEngine: TextToSpeechEngine = mockk()
    private val volumes: SoundVolumePreferencesRepository = mockk()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `保存値をUiStateへ反映しスイッチと文言の保存とリセットをRepositoryへ渡す`() =
        runTest {
            val key = IracingWindowsReadoutItemKey.EngineWarning.OilPressure
            val type = IracingWindowsEngineWarningType.OIL_PRESSURE
            every { repository.observeEnabledStates() } returns flowOf(mapOf(key to false))
            every { repository.observeReadoutText(IracingWindowsEngineWarningType.WATER_TEMPERATURE) } returns
                flowOf("水温")
            every { repository.observeReadoutText(IracingWindowsEngineWarningType.FUEL_PRESSURE) } returns flowOf("燃圧")
            every { repository.observeReadoutText(type) } returns flowOf("油圧")
            every { repository.observeReadoutText(IracingWindowsEngineWarningType.OIL_TEMPERATURE) } returns
                flowOf("油温")
            coEvery { repository.saveEnabledState(key, true) } returns Unit
            coEvery { repository.saveReadoutText(type, "油圧注意") } returns Unit
            coEvery { repository.saveReadoutText(type, "油圧警告") } returns Unit
            coEvery { tts.isAvailable() } returns true
            val viewModel = createViewModel(SpeakTextUseCase(tts, mockk(), mockk(), mockk()))

            val state = viewModel.uiState.first { it.isTextToSpeechAvailable }
            viewModel.onWarningEnabledChanged(EngineWarningReadoutItem.OilPressure, true)
            viewModel.onWarningTextChanged(EngineWarningReadoutItem.OilPressure, "油圧注意")
            viewModel.onWarningTextReset(EngineWarningReadoutItem.OilPressure)
            viewModel.onPreviewStopped()

            assertEquals(false, state.enabledStates[key])
            assertEquals(listOf("水温", "燃圧", "油圧", "油温"), EngineWarningReadoutItem.entries.map(state::warningText))
            verify(exactly = 1) { repository.observeEnabledStates() }
            IracingWindowsEngineWarningType.entries.forEach {
                verify(exactly = 1) { repository.observeReadoutText(it) }
            }
            coVerify(exactly = 1) { repository.saveEnabledState(key, true) }
            coVerify(exactly = 1) { repository.saveReadoutText(type, "油圧注意") }
            coVerify(exactly = 1) { repository.saveReadoutText(type, "油圧警告") }
            confirmVerified(repository)
        }

    @Test
    fun `試聴はEngineWarningRootの開始音の後に読み上げる`() =
        runTest {
            val observeVoice: ObserveVoiceUseCase = mockk()
            val observeVoiceSpeed: ObserveVoiceSpeedUseCase = mockk()
            val observeVoicePitch: ObserveVoicePitchUseCase = mockk()
            val options = SpeechOptions(42, "voice-a", 1.0f, 1.0f)
            every { repository.observeEnabledStates() } returns flowOf(emptyMap())
            IracingWindowsEngineWarningType.entries.forEach {
                every { repository.observeReadoutText(it) } returns flowOf("警告")
            }
            coEvery { tts.isAvailable() } returns true
            every { volumes.volume() } returns flowOf(42)
            every { observeVoice() } returns flowOf("voice-a")
            every { observeVoiceSpeed() } returns flowOf(1.0f)
            every { observeVoicePitch() } returns flowOf(1.0f)
            coEvery { ttsEngine.playStartSound(IracingWindowsReadoutItemKey.EngineWarning.Root) } returns Unit
            coEvery { tts.speak("水温注意", false, options) } returns Unit
            val viewModel = createViewModel(SpeakTextUseCase(tts, observeVoice, observeVoiceSpeed, observeVoicePitch))

            viewModel.onWarningTextPreviewClicked("水温注意")

            coVerify(exactly = 1) { ttsEngine.playStartSound(IracingWindowsReadoutItemKey.EngineWarning.Root) }
            coVerify(exactly = 1) { tts.speak("水温注意", false, options) }
            coVerify(exactly = 1) { tts.isAvailable() }
            confirmVerified(ttsEngine, tts)
        }

    private fun createViewModel(speakText: SpeakTextUseCase) =
        IracingWindowsAutoReadoutEngineWarningDetailViewModel(
            settingsUseCases =
                EngineWarningSettingsUseCases(
                    ObserveIracingWindowsEngineWarningEnabledStatesUseCase(repository),
                    SaveIracingWindowsEngineWarningEnabledStateUseCase(repository),
                    ObserveIracingWindowsEngineWarningReadoutTextUseCase(repository),
                    SaveIracingWindowsEngineWarningReadoutTextUseCase(repository),
                ),
            speakText = speakText,
            playStartSoundForKey = PlayStartSoundForKeyUseCase(ttsEngine),
            checkTextToSpeechAvailable = CheckTextToSpeechAvailableUseCase(tts),
            observeSoundVolume = ObserveSoundVolumeUseCase(volumes),
        )
}
