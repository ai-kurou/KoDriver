package kurou.kodriver.feature.lmuwindowsautoreadout.flagdetail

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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFlagPreferencesRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFlagReadoutTextPreferencesRepository
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsBlueFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsCheckeredFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsFlagEnabledStatesUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsFullCourseYellowFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsRedFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsSectorYellowFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsBlueFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsCheckeredFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsFlagEnabledStateUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsFullCourseYellowFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsRedFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsSectorYellowFlagReadoutTextUseCase
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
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
import java.io.IOException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LmuWindowsAutoReadoutFlagDetailViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val flags: LmuWindowsFlagPreferencesRepository = mockk()
    private val texts: LmuWindowsFlagReadoutTextPreferencesRepository = mockk()
    private val tts: TextToSpeechRepository = mockk()
    private val engine: TextToSpeechEngine = mockk()
    private val observeVoice: ObserveVoiceUseCase = mockk()
    private val observeVoiceSpeed: ObserveVoiceSpeedUseCase = mockk()
    private val observeVoicePitch: ObserveVoicePitchUseCase = mockk()
    private val volumes: SoundVolumePreferencesRepository = mockk()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun stubReadouts() {
        every { flags.observeFlagEnabledStates() } returns flowOf(emptyMap())
        every { texts.observeSectorYellowFlagText() } returns flowOf("黄旗")
        every { texts.observeBlueFlagText() } returns flowOf("青旗")
        every { texts.observeFullCourseYellowFlagText() } returns flowOf("減速")
        every { texts.observeRedFlagText() } returns flowOf("停止")
        every { texts.observeCheckeredFlagText() } returns flowOf("完走")
    }

    private fun createViewModel(volume: Int = 42): LmuWindowsAutoReadoutFlagDetailViewModel {
        every { volumes.volume() } returns flowOf(volume)
        return LmuWindowsAutoReadoutFlagDetailViewModel(
            FlagSettingsUseCases(
                ObserveLmuWindowsFlagEnabledStatesUseCase(flags),
                SaveLmuWindowsFlagEnabledStateUseCase(flags),
                FlagReadoutTextUseCases(
                    ObserveLmuWindowsSectorYellowFlagReadoutTextUseCase(texts),
                    ObserveLmuWindowsBlueFlagReadoutTextUseCase(texts),
                    ObserveLmuWindowsFullCourseYellowFlagReadoutTextUseCase(texts),
                    ObserveLmuWindowsRedFlagReadoutTextUseCase(texts),
                    ObserveLmuWindowsCheckeredFlagReadoutTextUseCase(texts),
                    SaveLmuWindowsSectorYellowFlagReadoutTextUseCase(texts),
                    SaveLmuWindowsBlueFlagReadoutTextUseCase(texts),
                    SaveLmuWindowsFullCourseYellowFlagReadoutTextUseCase(texts),
                    SaveLmuWindowsRedFlagReadoutTextUseCase(texts),
                    SaveLmuWindowsCheckeredFlagReadoutTextUseCase(texts),
                ),
            ),
            SpeakTextUseCase(tts, observeVoice, observeVoiceSpeed, observeVoicePitch),
            PlayStartSoundForKeyUseCase(engine),
            CheckTextToSpeechAvailableUseCase(tts),
            ObserveSoundVolumeUseCase(volumes),
        )
    }

    @Test
    fun `全フラッグの文言と有効状態を取得する`() =
        runTest {
            every { flags.observeFlagEnabledStates() } returns flowOf(emptyMap())
            every { texts.observeSectorYellowFlagText() } returns flowOf("黄旗")
            every { texts.observeBlueFlagText() } returns flowOf("青旗")
            every { texts.observeFullCourseYellowFlagText() } returns flowOf("減速")
            every { texts.observeRedFlagText() } returns flowOf("停止")
            every { texts.observeCheckeredFlagText() } returns flowOf("完走")
            coEvery { tts.isAvailable() } returns true
            val state = createViewModel().uiState.first()
            assertEquals(listOf("青旗", "黄旗", "減速", "停止", "完走"), FlagReadoutItem.entries.map(state::flagText))
            assertTrue(state.isTextToSpeechAvailable)
        }

    @Test
    fun `全フラッグは文言と空文字をそのまま保存する`() =
        runTest {
            coEvery { tts.isAvailable() } returns true
            coEvery { texts.saveSectorYellowFlagText("注意") } returns Unit
            coEvery { texts.saveBlueFlagText("注意") } returns Unit
            coEvery { texts.saveFullCourseYellowFlagText("注意") } returns Unit
            coEvery { texts.saveRedFlagText("注意") } returns Unit
            coEvery { texts.saveCheckeredFlagText("注意") } returns Unit
            coEvery { texts.saveSectorYellowFlagText("") } returns Unit
            coEvery { texts.saveBlueFlagText("") } returns Unit
            coEvery { texts.saveFullCourseYellowFlagText("") } returns Unit
            coEvery { texts.saveRedFlagText("") } returns Unit
            coEvery { texts.saveCheckeredFlagText("") } returns Unit
            stubReadouts()
            val vm = createViewModel()
            FlagReadoutItem.entries.forEach {
                vm.onFlagTextChanged(it, "注意")
                vm.onFlagTextChanged(it, "")
            }
            coVerify(exactly = 1) { texts.saveSectorYellowFlagText("注意") }
            coVerify(exactly = 1) { texts.saveBlueFlagText("注意") }
            coVerify(exactly = 1) { texts.saveFullCourseYellowFlagText("注意") }
            coVerify(exactly = 1) { texts.saveRedFlagText("注意") }
            coVerify(exactly = 1) { texts.saveCheckeredFlagText("注意") }
            coVerify(exactly = 1) { texts.saveSectorYellowFlagText("") }
            coVerify(exactly = 1) { texts.saveBlueFlagText("") }
            coVerify(exactly = 1) { texts.saveFullCourseYellowFlagText("") }
            coVerify(exactly = 1) { texts.saveRedFlagText("") }
            coVerify(exactly = 1) { texts.saveCheckeredFlagText("") }
            verify(exactly = 1) { texts.observeSectorYellowFlagText() }
            verify(exactly = 1) { texts.observeBlueFlagText() }
            verify(exactly = 1) { texts.observeFullCourseYellowFlagText() }
            verify(exactly = 1) { texts.observeRedFlagText() }
            verify(exactly = 1) { texts.observeCheckeredFlagText() }
            confirmVerified(texts)
        }

    @Test
    fun `リセットすると全5種それぞれの既定文言を保存する`() =
        runTest {
            coEvery { tts.isAvailable() } returns true
            coEvery { texts.saveBlueFlagText("ブルーフラッグ") } returns Unit
            coEvery { texts.saveSectorYellowFlagText("イエローフラッグ") } returns Unit
            coEvery { texts.saveFullCourseYellowFlagText("フルコースイエロー") } returns Unit
            coEvery { texts.saveRedFlagText("レッドフラッグ") } returns Unit
            coEvery { texts.saveCheckeredFlagText("チェッカーフラッグ") } returns Unit
            stubReadouts()
            val vm = createViewModel()

            FlagReadoutItem.entries.forEach { vm.onFlagTextReset(it) }

            coVerify(exactly = 1) { texts.saveBlueFlagText("ブルーフラッグ") }
            coVerify(exactly = 1) { texts.saveSectorYellowFlagText("イエローフラッグ") }
            coVerify(exactly = 1) { texts.saveFullCourseYellowFlagText("フルコースイエロー") }
            coVerify(exactly = 1) { texts.saveRedFlagText("レッドフラッグ") }
            coVerify(exactly = 1) { texts.saveCheckeredFlagText("チェッカーフラッグ") }
            verify(exactly = 1) { texts.observeBlueFlagText() }
            verify(exactly = 1) { texts.observeSectorYellowFlagText() }
            verify(exactly = 1) { texts.observeFullCourseYellowFlagText() }
            verify(exactly = 1) { texts.observeRedFlagText() }
            verify(exactly = 1) { texts.observeCheckeredFlagText() }
            confirmVerified(texts)
        }

    @Test
    fun `試聴は開始音の後に自由文字列を読み上げる`() =
        runTest {
            coEvery { tts.isAvailable() } returns true
            coEvery { engine.playStartSound(LmuWindowsReadoutItemKey.Flag.Root) } returns Unit
            every { observeVoiceSpeed() } returns flowOf(1.0f)
            every { observeVoicePitch() } returns flowOf(1.0f)
            every { observeVoice() } returns flowOf("voice-a")
            coEvery { tts.speak("注意", false, SpeechOptions(42, "voice-a", 1.0f, 1.0f)) } returns Unit
            stubReadouts()
            val vm = createViewModel()
            vm.onFlagTextPreviewClicked("注意")
            // 開始音の有効設定は個別フラッグではなくトップレベルの Flag.Root に保存される。
            coVerify(exactly = 1) { engine.playStartSound(LmuWindowsReadoutItemKey.Flag.Root) }
            coVerify(exactly = 1) { tts.speak("注意", false, SpeechOptions(42, "voice-a", 1.0f, 1.0f)) }
            coVerify(exactly = 1) { tts.isAvailable() }
            verify(exactly = 1) { observeVoice() }
            verify(exactly = 1) { observeVoiceSpeed() }
            verify(exactly = 1) { observeVoicePitch() }
            confirmVerified(engine, tts, observeVoice, observeVoiceSpeed, observeVoicePitch)
        }

    @Test
    fun `音量ゼロでは開始音も本文も試聴しない`() =
        runTest {
            coEvery { tts.isAvailable() } returns true
            stubReadouts()
            val vm = createViewModel(volume = 0)
            vm.onFlagTextPreviewClicked("注意")
            coVerify(exactly = 1) { tts.isAvailable() }
            verify(exactly = 1) { volumes.volume() }
            confirmVerified(tts, engine, volumes)
        }

    @Test
    fun `空文字と空白文言は試聴しない`() =
        runTest {
            coEvery { tts.isAvailable() } returns true
            stubReadouts()
            val vm = createViewModel()
            vm.onFlagTextPreviewClicked("")
            vm.onFlagTextPreviewClicked("  ")
            coVerify(exactly = 1) { tts.isAvailable() }
            confirmVerified(tts, engine)
        }

    @Test
    fun `TTS利用不可の場合は試聴しない`() =
        runTest {
            coEvery { tts.isAvailable() } returns false
            stubReadouts()
            val vm = createViewModel()
            vm.onFlagTextPreviewClicked("注意")
            coVerify(exactly = 1) { tts.isAvailable() }
            confirmVerified(tts, engine)
        }

    @Test
    fun `全フラッグの有効状態を保存する`() =
        runTest {
            coEvery { tts.isAvailable() } returns true
            FlagReadoutItem.entries.forEach { coEvery { flags.saveFlagEnabledState(it.key, false) } returns Unit }
            stubReadouts()
            val vm = createViewModel()
            FlagReadoutItem.entries.forEach { vm.onFlagEnabledChanged(it, false) }
            FlagReadoutItem.entries.forEach { coVerify(exactly = 1) { flags.saveFlagEnabledState(it.key, false) } }
            verify(exactly = 1) { flags.observeFlagEnabledStates() }
            confirmVerified(flags)
        }

    @Test
    fun `ペインを離れると開始音待機中の試聴を停止する`() =
        runTest {
            coEvery { tts.isAvailable() } returns true
            every { observeVoiceSpeed() } returns flowOf(1.0f)
            every { observeVoicePitch() } returns flowOf(1.0f)
            every { observeVoice() } returns flowOf("voice-a")
            stubReadouts()
            val vm = createViewModel()
            val pendingStartSound = CompletableDeferred<Unit>()
            coEvery { engine.playStartSound(LmuWindowsReadoutItemKey.Flag.Root) } coAnswers
                { pendingStartSound.await() }
            vm.onFlagTextPreviewClicked("注意")
            vm.onPreviewStopped()
            pendingStartSound.complete(Unit)
            coVerify(exactly = 1) { engine.playStartSound(LmuWindowsReadoutItemKey.Flag.Root) }
            coVerify(exactly = 0) { tts.speak("注意", false, SpeechOptions(42, "voice-a", 1.0f, 1.0f)) }
            coVerify(exactly = 1) { tts.isAvailable() }
            verify(exactly = 0) { observeVoice() }
            verify(exactly = 0) { observeVoiceSpeed() }
            verify(exactly = 0) { observeVoicePitch() }
            confirmVerified(engine, tts, observeVoice, observeVoiceSpeed, observeVoicePitch)
        }

    @Test
    fun `試聴中に再押しすると開始音待機中の試聴を停止する`() =
        runTest {
            coEvery { tts.isAvailable() } returns true
            every { observeVoiceSpeed() } returns flowOf(1.0f)
            every { observeVoicePitch() } returns flowOf(1.0f)
            every { observeVoice() } returns flowOf("voice-a")
            stubReadouts()
            val vm = createViewModel()
            val pendingStartSound = CompletableDeferred<Unit>()
            coEvery { engine.playStartSound(LmuWindowsReadoutItemKey.Flag.Root) } coAnswers
                { pendingStartSound.await() }
            vm.onFlagTextPreviewClicked("注意")
            vm.onFlagTextPreviewClicked("注意")
            pendingStartSound.complete(Unit)
            coVerify(exactly = 1) { engine.playStartSound(LmuWindowsReadoutItemKey.Flag.Root) }
            coVerify(exactly = 0) { tts.speak("注意", false, SpeechOptions(42, "voice-a", 1.0f, 1.0f)) }
            coVerify(exactly = 1) { tts.isAvailable() }
            verify(exactly = 0) { observeVoice() }
            verify(exactly = 0) { observeVoiceSpeed() }
            verify(exactly = 0) { observeVoicePitch() }
            confirmVerified(engine, tts, observeVoice, observeVoiceSpeed, observeVoicePitch)
        }

    @Test
    fun `onFlagTextChangedで保存が失敗しても記録して例外を伝播させない`() =
        runTest {
            val error = IOException("fail")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            try {
                coEvery { texts.saveBlueFlagText("注意") } throws error
                coEvery { tts.isAvailable() } returns true
                stubReadouts()
                val vm = createViewModel()

                vm.onFlagTextChanged(FlagReadoutItem.BlueFlag, "注意")

                coVerify(exactly = 1) { texts.saveBlueFlagText("注意") }
                verify(exactly = 1) { flags.observeFlagEnabledStates() }
                verify(exactly = 1) { texts.observeSectorYellowFlagText() }
                verify(exactly = 1) { texts.observeBlueFlagText() }
                verify(exactly = 1) { texts.observeFullCourseYellowFlagText() }
                verify(exactly = 1) { texts.observeRedFlagText() }
                verify(exactly = 1) { texts.observeCheckeredFlagText() }
                coVerify(exactly = 1) { tts.isAvailable() }
                verify(exactly = 1) { captureError(error) }
                confirmVerified(errorCapture, texts, flags, tts)
            } finally {
                unmockkStatic(errorCapture)
            }
        }
}
