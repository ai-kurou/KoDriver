@file:Suppress("TooManyFunctions")

package kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail

import io.mockk.clearMocks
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
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagReadoutTextKey
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagReadoutTextPreferencesRepository
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsFlagEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsFlagReadoutTextUseCase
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class IracingWindowsAutoReadoutFlagDetailCommonFlagViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    private val repository: IracingWindowsFlagPreferencesRepository = mockk()

    private val ttsEngine: TextToSpeechEngine = mockk()

    private val texts: IracingWindowsFlagReadoutTextPreferencesRepository = mockk()
    private val tts: TextToSpeechRepository = mockk()
    private val observeVoice: ObserveVoiceUseCase = mockk()
    private val observeVoiceSpeed: ObserveVoiceSpeedUseCase = mockk()
    private val observeVoicePitch: ObserveVoicePitchUseCase = mockk()
    private val volumes: SoundVolumePreferencesRepository = mockk()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() =
        IracingWindowsAutoReadoutFlagDetailViewModel(
            settingsUseCases =
                FlagSettingsUseCases(
                    ObserveIracingWindowsFlagEnabledStatesUseCase(repository),
                    SaveIracingWindowsFlagEnabledStateUseCase(repository),
                    FlagReadoutTextUseCases(
                        ObserveIracingWindowsFlagReadoutTextUseCase(texts),
                        SaveIracingWindowsFlagReadoutTextUseCase(texts),
                    ),
                ),
            speakText = SpeakTextUseCase(tts, observeVoice, observeVoiceSpeed, observeVoicePitch),
            playStartSoundForKey = PlayStartSoundForKeyUseCase(ttsEngine),
            checkTextToSpeechAvailable = CheckTextToSpeechAvailableUseCase(tts),
            observeSoundVolume = ObserveSoundVolumeUseCase(volumes),
        )

    @Test
    fun `各フラッグの文言を監視し空白保存とリセットを反映する`() =
        runTest {
            flagCases.forEach { case ->
                clearMocks(repository, texts, tts)
                assertFlagTextBehavior(case)
            }
        }

    private val flagCases = FlagReadoutItem.entries.map { FlagCase(it, it.textKey) }

    private data class FlagCase(
        val item: FlagReadoutItem,
        val key: IracingWindowsFlagReadoutTextKey,
    )

    private suspend fun assertFlagTextBehavior(case: FlagCase) {
        val (item, key) = case
        val name = item.toString()
        every { repository.observeFlagEnabledStates() } returns flowOf(emptyMap())
        val textFlow = MutableStateFlow("完走")
        flagCases.forEach { other ->
            every { texts.observeText(other.key) } returns
                if (other.key == key) textFlow else flowOf(other.item.defaultText)
        }
        coEvery { tts.isAvailable() } returns true
        coEvery { texts.saveText(key, "") } answers { textFlow.update { "" } }
        coEvery { texts.saveText(key, item.defaultText) } answers { textFlow.update { item.defaultText } }
        val vm = createViewModel()
        assertEquals(
            FlagReadoutItem.entries.associateWith { if (it == item) "完走" else it.defaultText },
            vm.uiState.first().flagTexts,
            name,
        )
        assertTrue(vm.uiState.first().isTextToSpeechAvailable, name)
        vm.onFlagTextChanged(item, "   ")
        assertEquals("", vm.uiState.first().flagText(item), name)
        vm.onFlagTextReset(item)
        assertEquals(item.defaultText, vm.uiState.first().flagText(item), name)
        coVerify(exactly = 1) { texts.saveText(key, "") }
        coVerify(exactly = 1) { texts.saveText(key, item.defaultText) }
        IracingWindowsFlagReadoutTextKey.entries.forEach { other ->
            verify(exactly = 1) { texts.observeText(other) }
        }
        confirmVerified(texts)
    }
}
