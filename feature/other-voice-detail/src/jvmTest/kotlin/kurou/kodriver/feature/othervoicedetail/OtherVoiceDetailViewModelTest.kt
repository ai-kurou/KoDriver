package kurou.kodriver.feature.othervoicedetail

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.model.TextToSpeechVoice
import kurou.kodriver.domain.model.VOICE_ID_UNSPECIFIED
import kurou.kodriver.domain.repository.VoiceListRepository
import kurou.kodriver.domain.repository.VoicePreferencesRepository
import kurou.kodriver.domain.usecase.GetAvailableVoicesUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.ObserveVoiceUseCase
import kurou.kodriver.domain.usecase.SaveVoiceUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class OtherVoiceDetailViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val voiceListRepository: VoiceListRepository = mockk()
    private val voicePreferencesRepository: VoicePreferencesRepository = mockk()
    private val speakText: SpeakTextUseCase = mockk()
    private val observeSoundVolume: ObserveSoundVolumeUseCase = mockk()
    private val voice = TextToSpeechVoice("voice-a", "音声A", "ja-JP")

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() =
        OtherVoiceDetailViewModel(
            GetAvailableVoicesUseCase(voiceListRepository),
            ObserveVoiceUseCase(voicePreferencesRepository),
            SaveVoiceUseCase(voicePreferencesRepository),
            speakText,
            observeSoundVolume,
        )

    @Test
    fun `購読すると取得中から音声一覧と保存済み選択を反映する`() =
        runTest {
            val result = CompletableDeferred<List<TextToSpeechVoice>>()
            every { voicePreferencesRepository.voiceId() } returns MutableStateFlow(voice.id)
            coEvery { voiceListRepository.availableVoices() } coAnswers { result.await() }
            val viewModel = createViewModel()
            assertTrue(viewModel.uiState.first().isLoading)
            val job = viewModel.uiState.launchIn(backgroundScope)
            runCurrent()
            assertTrue(viewModel.uiState.first().isLoading)
            assertFalse(viewModel.uiState.first().savedVoiceMissing)

            result.complete(listOf(voice))
            runCurrent()

            assertEquals(
                OtherVoiceDetailUiState(voices = listOf(voice), selectedVoiceId = voice.id, isLoading = false),
                viewModel.uiState.first { !it.isLoading },
            )
            job.cancel()
            verify(exactly = 1) { voicePreferencesRepository.voiceId() }
            coVerify(exactly = 1) { voiceListRepository.availableVoices() }
            confirmVerified(voicePreferencesRepository, voiceListRepository)
        }

    @Test
    fun `保存済みIDが不在の場合は保存値を維持し不在を通知する`() =
        runTest {
            every { voicePreferencesRepository.voiceId() } returns MutableStateFlow("missing")
            coEvery { voiceListRepository.availableVoices() } returns listOf(voice)
            val viewModel = createViewModel()
            val state = viewModel.uiState.first { !it.isLoading }

            assertEquals("missing", state.selectedVoiceId)
            assertTrue(state.savedVoiceMissing)
            coVerify(exactly = 0) { voicePreferencesRepository.saveVoiceId(VOICE_ID_UNSPECIFIED) }
            verify(exactly = 1) { voicePreferencesRepository.voiceId() }
            coVerify(exactly = 1) { voiceListRepository.availableVoices() }
            confirmVerified(voicePreferencesRepository, voiceListRepository)
        }

    @Test
    fun `音声選択は即時保存し設定監視から選択を更新する`() =
        runTest {
            val saved = MutableStateFlow(VOICE_ID_UNSPECIFIED)
            every { voicePreferencesRepository.voiceId() } returns saved
            coEvery { voiceListRepository.availableVoices() } returns listOf(voice)
            coEvery { voicePreferencesRepository.saveVoiceId(voice.id) } answers { saved.update { voice.id } }
            val viewModel = createViewModel()
            val job = viewModel.uiState.launchIn(backgroundScope)
            runCurrent()

            viewModel.onVoiceSelected(voice.id)
            runCurrent()

            assertEquals(voice.id, viewModel.uiState.first().selectedVoiceId)
            coVerify(exactly = 1) { voicePreferencesRepository.saveVoiceId(voice.id) }
            verify(exactly = 1) { voicePreferencesRepository.voiceId() }
            coVerify(exactly = 1) { voiceListRepository.availableVoices() }
            job.cancel()
            confirmVerified(voicePreferencesRepository, voiceListRepository)
        }

    @Test
    fun `再読み込みすると空の一覧から再取得して不在状態を解消する`() =
        runTest {
            val retryResult = CompletableDeferred<List<TextToSpeechVoice>>()
            every { voicePreferencesRepository.voiceId() } returns MutableStateFlow(voice.id)
            var calls = 0
            coEvery { voiceListRepository.availableVoices() } coAnswers {
                if (calls++ == 0) emptyList() else retryResult.await()
            }
            val viewModel = createViewModel()
            val job = viewModel.uiState.launchIn(backgroundScope)
            runCurrent()
            assertTrue(viewModel.uiState.first { !it.isLoading }.savedVoiceMissing)

            viewModel.onRetryClicked()
            runCurrent()
            assertTrue(viewModel.uiState.first().isLoading)
            retryResult.complete(listOf(voice))
            runCurrent()

            assertEquals(listOf(voice), viewModel.uiState.first { !it.isLoading }.voices)
            assertFalse(viewModel.uiState.first().savedVoiceMissing)
            coVerify(exactly = 2) { voiceListRepository.availableVoices() }
            verify(exactly = 1) { voicePreferencesRepository.voiceId() }
            job.cancel()
            confirmVerified(voiceListRepository, voicePreferencesRepository)
        }

    @Test
    fun `一覧の取得に失敗しても取得完了の空の一覧になり再読み込みで復帰できる`() =
        runTest {
            every { voicePreferencesRepository.voiceId() } returns MutableStateFlow(VOICE_ID_UNSPECIFIED)
            val failure = IllegalStateException("取得失敗")
            var calls = 0
            coEvery { voiceListRepository.availableVoices() } coAnswers {
                if (calls++ == 0) throw failure else listOf(voice)
            }
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(failure) } returns Unit
            try {
                val viewModel = createViewModel()
                val job = viewModel.uiState.launchIn(backgroundScope)
                runCurrent()

                val failed = viewModel.uiState.first { !it.isLoading }
                assertEquals(emptyList(), failed.voices)

                viewModel.onRetryClicked()
                runCurrent()

                assertEquals(listOf(voice), viewModel.uiState.first { !it.isLoading && it.voices.isNotEmpty() }.voices)
                verify(exactly = 1) { captureError(failure) }
                confirmVerified(errorCapture)
                coVerify(exactly = 2) { voiceListRepository.availableVoices() }
                verify(exactly = 1) { voicePreferencesRepository.voiceId() }
                job.cancel()
                confirmVerified(voiceListRepository, voicePreferencesRepository)
            } finally {
                unmockkStatic(errorCapture)
            }
        }

    @Test
    fun `音量が正なら試聴する`() =
        runTest {
            every { voicePreferencesRepository.voiceId() } returns flowOf(VOICE_ID_UNSPECIFIED)
            every { observeSoundVolume() } returns flowOf(42)
            coEvery { speakText("試聴", volume = 42, voiceId = voice.id) } returns Unit
            val viewModel = createViewModel()

            viewModel.onPreviewClicked(voice.id, "試聴")
            runCurrent()

            verify(exactly = 1) { voicePreferencesRepository.voiceId() }
            verify(exactly = 1) { observeSoundVolume() }
            coVerify(exactly = 1) { speakText("試聴", volume = 42, voiceId = voice.id) }
            confirmVerified(voicePreferencesRepository, observeSoundVolume, speakText)
        }

    @Test
    fun `試聴の失敗は画面をクラッシュさせずエラーを記録する`() =
        runTest {
            every { voicePreferencesRepository.voiceId() } returns flowOf(VOICE_ID_UNSPECIFIED)
            every { observeSoundVolume() } returns flowOf(42)
            val failure = IllegalStateException("試聴失敗")
            coEvery { speakText("試聴", volume = 42, voiceId = voice.id) } throws failure
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(failure) } returns Unit
            try {
                val viewModel = createViewModel()

                viewModel.onPreviewClicked(voice.id, "試聴")
                runCurrent()

                verify(exactly = 1) { captureError(failure) }
                confirmVerified(errorCapture)
                verify(exactly = 1) { voicePreferencesRepository.voiceId() }
                verify(exactly = 1) { observeSoundVolume() }
                coVerify(exactly = 1) { speakText("試聴", volume = 42, voiceId = voice.id) }
                confirmVerified(voicePreferencesRepository, observeSoundVolume, speakText)
            } finally {
                unmockkStatic(errorCapture)
            }
        }

    @Test
    fun `試聴のキャンセルは通常の失敗として扱わない`() =
        runTest {
            every { voicePreferencesRepository.voiceId() } returns flowOf(VOICE_ID_UNSPECIFIED)
            every { observeSoundVolume() } returns flowOf(42)
            val cancellation = CancellationException("キャンセル")
            var completionCause: Throwable? = null
            coEvery { speakText("試聴", volume = 42, voiceId = voice.id) } coAnswers {
                currentCoroutineContext()[Job]!!.invokeOnCompletion { completionCause = it }
                throw cancellation
            }
            val viewModel = createViewModel()

            viewModel.onPreviewClicked(voice.id, "試聴")
            runCurrent()

            assertSame(cancellation, completionCause)
            verify(exactly = 1) { voicePreferencesRepository.voiceId() }
            verify(exactly = 1) { observeSoundVolume() }
            coVerify(exactly = 1) { speakText("試聴", volume = 42, voiceId = voice.id) }
            confirmVerified(voicePreferencesRepository, observeSoundVolume, speakText)
        }

    @Test
    fun `音量が0以下なら試聴しない`() =
        runTest {
            every { voicePreferencesRepository.voiceId() } returns flowOf(VOICE_ID_UNSPECIFIED)
            every { observeSoundVolume() } returns flowOf(0)
            val viewModel = createViewModel()

            viewModel.onPreviewClicked(voice.id, "試聴")
            runCurrent()
            every { observeSoundVolume() } returns flowOf(-1)
            viewModel.onPreviewClicked(voice.id, "試聴")
            runCurrent()

            verify(exactly = 1) { voicePreferencesRepository.voiceId() }
            verify(exactly = 2) { observeSoundVolume() }
            coVerify(exactly = 0) { speakText("試聴", volume = 0, voiceId = voice.id) }
            confirmVerified(voicePreferencesRepository, observeSoundVolume, speakText)
        }

    @Test
    fun `試聴の開始と完了と失敗を状態に反映する`() =
        runTest {
            every { voicePreferencesRepository.voiceId() } returns flowOf(VOICE_ID_UNSPECIFIED)
            coEvery { voiceListRepository.availableVoices() } returns listOf(voice)
            every { observeSoundVolume() } returns flowOf(42)
            val finish = CompletableDeferred<Unit>()
            val failure = IllegalStateException("試聴失敗")
            coEvery { speakText("試聴", volume = 42, voiceId = voice.id) } coAnswers { finish.await() }
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(failure) } returns Unit
            try {
                val viewModel = createViewModel()
                val subscription = viewModel.uiState.launchIn(backgroundScope)
                runCurrent()

                viewModel.onPreviewClicked(voice.id, "試聴")
                runCurrent()
                assertEquals(voice.id, viewModel.uiState.first().previewingVoiceId)
                finish.complete(Unit)
                runCurrent()
                assertNull(viewModel.uiState.first().previewingVoiceId)

                coEvery { speakText("試聴", volume = 42, voiceId = voice.id) } throws failure
                viewModel.onPreviewClicked(voice.id, "試聴")
                runCurrent()
                assertNull(viewModel.uiState.first().previewingVoiceId)
                subscription.cancel()
                verify(exactly = 1) { captureError(failure) }
                confirmVerified(errorCapture)
                verify(exactly = 1) { voicePreferencesRepository.voiceId() }
                coVerify(exactly = 1) { voiceListRepository.availableVoices() }
                verify(exactly = 2) { observeSoundVolume() }
                coVerify(exactly = 2) { speakText("試聴", volume = 42, voiceId = voice.id) }
                confirmVerified(voicePreferencesRepository, voiceListRepository, observeSoundVolume, speakText)
            } finally {
                unmockkStatic(errorCapture)
            }
        }

    @Test
    fun `再タップで停止し切り替え後は古い終了処理で新しい試聴を消さない`() =
        runTest {
            every { voicePreferencesRepository.voiceId() } returns flowOf(VOICE_ID_UNSPECIFIED)
            coEvery { voiceListRepository.availableVoices() } returns listOf(voice)
            every { observeSoundVolume() } returns flowOf(42)
            val oldFinish = CompletableDeferred<Unit>()
            val newFinish = CompletableDeferred<Unit>()
            var oldJob: Job? = null
            var newJob: Job? = null
            coEvery { speakText("試聴", volume = 42, voiceId = voice.id) } coAnswers {
                oldJob = currentCoroutineContext()[Job]
                try {
                    CompletableDeferred<Unit>().await()
                } finally {
                    withContext(NonCancellable) { oldFinish.await() }
                }
            }
            coEvery { speakText("試聴", volume = 42, voiceId = VOICE_ID_UNSPECIFIED) } coAnswers {
                newJob = currentCoroutineContext()[Job]
                newFinish.await()
            }
            val viewModel = createViewModel()
            val subscription = viewModel.uiState.launchIn(backgroundScope)
            runCurrent()
            viewModel.onPreviewClicked(voice.id, "試聴")
            runCurrent()
            assertEquals(voice.id, viewModel.uiState.first().previewingVoiceId)
            viewModel.onPreviewClicked(VOICE_ID_UNSPECIFIED, "試聴")
            runCurrent()
            assertTrue(requireNotNull(oldJob).isCancelled)
            assertEquals(VOICE_ID_UNSPECIFIED, viewModel.uiState.first().previewingVoiceId)
            oldFinish.complete(Unit)
            runCurrent()
            assertEquals(VOICE_ID_UNSPECIFIED, viewModel.uiState.first().previewingVoiceId)
            viewModel.onPreviewClicked(VOICE_ID_UNSPECIFIED, "試聴")
            runCurrent()
            assertNull(viewModel.uiState.first().previewingVoiceId)
            assertTrue(requireNotNull(newJob).isCancelled)
            subscription.cancel()
            verify(exactly = 1) { voicePreferencesRepository.voiceId() }
            coVerify(exactly = 1) { voiceListRepository.availableVoices() }
            verify(exactly = 2) { observeSoundVolume() }
            coVerify(exactly = 1) { speakText("試聴", volume = 42, voiceId = voice.id) }
            coVerify(exactly = 1) { speakText("試聴", volume = 42, voiceId = VOICE_ID_UNSPECIFIED) }
            confirmVerified(voicePreferencesRepository, voiceListRepository, observeSoundVolume, speakText)
        }

    @Test
    fun `音量0では試聴中の状態を一度も通知しない`() =
        runTest {
            every { voicePreferencesRepository.voiceId() } returns flowOf(VOICE_ID_UNSPECIFIED)
            coEvery { voiceListRepository.availableVoices() } returns listOf(voice)
            every { observeSoundVolume() } returns flowOf(0)
            val viewModel = createViewModel()
            val states = mutableListOf<OtherVoiceDetailUiState>()
            val subscription = viewModel.uiState.onEach { states.add(it) }.launchIn(backgroundScope)
            runCurrent()
            viewModel.onPreviewClicked(voice.id, "試聴")
            runCurrent()
            assertTrue(states.isNotEmpty())
            assertTrue(states.all { it.previewingVoiceId == null })
            subscription.cancel()
            verify(exactly = 1) { voicePreferencesRepository.voiceId() }
            coVerify(exactly = 1) { voiceListRepository.availableVoices() }
            verify(exactly = 1) { observeSoundVolume() }
            coVerify(exactly = 0) { speakText("試聴", volume = 0, voiceId = voice.id) }
            confirmVerified(voicePreferencesRepository, voiceListRepository, observeSoundVolume, speakText)
        }

    @Test
    fun `一覧の取得キャンセルは空の一覧として扱わない`() =
        runTest {
            every { voicePreferencesRepository.voiceId() } returns flowOf(VOICE_ID_UNSPECIFIED)
            val result = CompletableDeferred<List<TextToSpeechVoice>>()
            var completionCause: Throwable? = null
            coEvery { voiceListRepository.availableVoices() } coAnswers {
                currentCoroutineContext()[Job]!!.invokeOnCompletion { completionCause = it }
                result.await()
            }
            val viewModel = createViewModel()
            val subscription = viewModel.uiState.launchIn(backgroundScope)
            runCurrent()
            val cancellation = CancellationException("取得キャンセル")
            result.cancel(cancellation)
            runCurrent()
            assertTrue(viewModel.uiState.first().isLoading)
            assertTrue(completionCause is CancellationException)
            assertEquals(cancellation.message, completionCause?.message)
            subscription.cancel()
            verify(exactly = 1) { voicePreferencesRepository.voiceId() }
            coVerify(exactly = 1) { voiceListRepository.availableVoices() }
            confirmVerified(voicePreferencesRepository, voiceListRepository)
        }

    @Test
    fun `ペインを離れると再生中の試聴を停止して表示を解除する`() =
        runTest {
            every { voicePreferencesRepository.voiceId() } returns flowOf(VOICE_ID_UNSPECIFIED)
            coEvery { voiceListRepository.availableVoices() } returns listOf(voice)
            every { observeSoundVolume() } returns flowOf(42)
            var speakJob: Job? = null
            coEvery { speakText("試聴", volume = 42, voiceId = voice.id) } coAnswers {
                speakJob = currentCoroutineContext()[Job]
                CompletableDeferred<Unit>().await()
            }
            val viewModel = createViewModel()
            val subscription = viewModel.uiState.launchIn(backgroundScope)
            runCurrent()
            viewModel.onPreviewStopped()
            assertNull(viewModel.uiState.first().previewingVoiceId)
            viewModel.onPreviewClicked(voice.id, "試聴")
            runCurrent()
            assertEquals(voice.id, viewModel.uiState.first().previewingVoiceId)

            viewModel.onPreviewStopped()
            runCurrent()

            assertNull(viewModel.uiState.first().previewingVoiceId)
            assertTrue(requireNotNull(speakJob).isCancelled)
            subscription.cancel()
            verify(exactly = 1) { voicePreferencesRepository.voiceId() }
            coVerify(exactly = 1) { voiceListRepository.availableVoices() }
            verify(exactly = 1) { observeSoundVolume() }
            coVerify(exactly = 1) { speakText("試聴", volume = 42, voiceId = voice.id) }
            confirmVerified(voicePreferencesRepository, voiceListRepository, observeSoundVolume, speakText)
        }

    @Test
    fun `ペインを離れると音量取得待ちの試聴を停止する`() =
        runTest {
            every { voicePreferencesRepository.voiceId() } returns flowOf(VOICE_ID_UNSPECIFIED)
            coEvery { voiceListRepository.availableVoices() } returns listOf(voice)
            val volume = CompletableDeferred<Int>()
            every { observeSoundVolume() } returns flow { emit(volume.await()) }
            val viewModel = createViewModel()
            val subscription = viewModel.uiState.launchIn(backgroundScope)
            runCurrent()
            viewModel.onPreviewClicked(voice.id, "試聴")
            runCurrent()

            viewModel.onPreviewStopped()
            volume.complete(42)
            runCurrent()

            assertNull(viewModel.uiState.first().previewingVoiceId)
            subscription.cancel()
            verify(exactly = 1) { voicePreferencesRepository.voiceId() }
            coVerify(exactly = 1) { voiceListRepository.availableVoices() }
            verify(exactly = 1) { observeSoundVolume() }
            coVerify(exactly = 0) { speakText("試聴", volume = 42, voiceId = voice.id) }
            confirmVerified(voicePreferencesRepository, voiceListRepository, observeSoundVolume, speakText)
        }
}
