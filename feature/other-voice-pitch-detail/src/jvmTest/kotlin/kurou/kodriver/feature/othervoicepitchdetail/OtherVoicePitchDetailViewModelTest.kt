package kurou.kodriver.feature.othervoicepitchdetail

import io.mockk.clearMocks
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
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.repository.VoicePitchPreferencesRepository
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.ObserveVoicePitchUseCase
import kurou.kodriver.domain.usecase.SaveVoicePitchUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import java.io.IOException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class OtherVoicePitchDetailViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    private val repository: VoicePitchPreferencesRepository = mockk()
    private val speakText: SpeakTextUseCase = mockk()
    private val observeSoundVolume: ObserveSoundVolumeUseCase = mockk()

    private val pitchFlow = MutableStateFlow(1.5f)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() =
        OtherVoicePitchDetailViewModel(
            observeVoicePitch = ObserveVoicePitchUseCase(repository),
            saveVoicePitch = SaveVoicePitchUseCase(repository),
            speakText = speakText,
            observeSoundVolume = observeSoundVolume,
        )

    @Test
    fun `購読前の初期状態はデフォルトの声の高さを返す`() =
        runTest {
            every { repository.voicePitch() } returns pitchFlow
            val viewModel = createViewModel()

            assertEquals(OtherVoicePitchDetailUiState(pitch = 1.0f), viewModel.uiState.value)
            verify(exactly = 1) { repository.voicePitch() }
            confirmVerified(repository)
        }

    @Test
    fun `保存済みの声の高さをUiStateで返す`() =
        runTest {
            every { repository.voicePitch() } returns pitchFlow
            val viewModel = createViewModel()

            assertEquals(OtherVoicePitchDetailUiState(pitch = 1.5f), viewModel.uiState.first())
            verify(exactly = 1) { repository.voicePitch() }
            confirmVerified(repository)
        }

    @Test
    fun `声の高さを変更するとUiStateが更新され、浮動小数点誤差を含む値は0点1刻みに丸めて保存する`() =
        runTest {
            val cases =
                listOf(
                    PitchCase(input = 0.7f, description = "通常の値"),
                    PitchCase(input = 0.70000005f, description = "スライダーの浮動小数点誤差を含む値"),
                )
            cases.forEach { case ->
                clearMocks(repository)
                every { repository.voicePitch() } returns pitchFlow
                coEvery { repository.saveVoicePitch(0.7f) } answers { pitchFlow.update { 0.7f } }
                val viewModel = createViewModel()

                viewModel.onPitchChanged(case.input)

                assertEquals(
                    OtherVoicePitchDetailUiState(pitch = 0.7f),
                    viewModel.uiState.first(),
                    "${case.description}（入力: ${case.input}）",
                )
                verify(exactly = 1) { repository.voicePitch() }
                coVerify(exactly = 1) { repository.saveVoicePitch(0.7f) }
                confirmVerified(repository)
            }
        }

    private data class PitchCase(
        val input: Float,
        val description: String,
    )

    @Test
    fun `試聴ボタンで保存済みの声の高さのまま音量付きで読み上げる`() =
        runTest {
            every { repository.voicePitch() } returns pitchFlow
            every { observeSoundVolume() } returns flowOf(42)
            val finish = CompletableDeferred<Unit>()
            coEvery { speakText("試聴", volume = 42) } coAnswers { finish.await() }
            val viewModel = createViewModel()
            val subscription = viewModel.uiState.launchIn(backgroundScope)
            runCurrent()

            viewModel.onPreviewClicked("試聴")
            runCurrent()
            assertTrue(viewModel.uiState.value.isPreviewing)
            finish.complete(Unit)
            runCurrent()
            assertFalse(viewModel.uiState.value.isPreviewing)

            subscription.cancel()
            verify(exactly = 1) { repository.voicePitch() }
            verify(exactly = 1) { observeSoundVolume() }
            coVerify(exactly = 1) { speakText("試聴", volume = 42) }
            confirmVerified(repository, observeSoundVolume, speakText)
        }

    @Test
    fun `試聴中に再度押すと停止する`() =
        runTest {
            every { repository.voicePitch() } returns pitchFlow
            every { observeSoundVolume() } returns flowOf(42)
            var speakJob: Job? = null
            coEvery { speakText("試聴", volume = 42) } coAnswers {
                speakJob = currentCoroutineContext()[Job]
                CompletableDeferred<Unit>().await()
            }
            val viewModel = createViewModel()
            val subscription = viewModel.uiState.launchIn(backgroundScope)
            runCurrent()

            viewModel.onPreviewClicked("試聴")
            runCurrent()
            assertTrue(viewModel.uiState.value.isPreviewing)
            viewModel.onPreviewClicked("試聴")
            runCurrent()

            assertFalse(viewModel.uiState.value.isPreviewing)
            assertTrue(requireNotNull(speakJob).isCancelled)
            subscription.cancel()
            verify(exactly = 1) { repository.voicePitch() }
            verify(exactly = 1) { observeSoundVolume() }
            coVerify(exactly = 1) { speakText("試聴", volume = 42) }
            confirmVerified(repository, observeSoundVolume, speakText)
        }

    @Test
    fun `音量が0以下なら試聴しない`() =
        runTest {
            every { repository.voicePitch() } returns pitchFlow
            every { observeSoundVolume() } returns flowOf(0)
            val viewModel = createViewModel()
            val subscription = viewModel.uiState.launchIn(backgroundScope)
            runCurrent()

            viewModel.onPreviewClicked("試聴")
            runCurrent()

            assertFalse(viewModel.uiState.value.isPreviewing)
            subscription.cancel()
            verify(exactly = 1) { repository.voicePitch() }
            verify(exactly = 1) { observeSoundVolume() }
            coVerify(exactly = 0) { speakText("試聴", volume = 0) }
            confirmVerified(repository, observeSoundVolume, speakText)
        }

    @Test
    fun `試聴の失敗は画面をクラッシュさせず試聴中を解除する`() =
        runTest {
            val error = IllegalStateException("試聴失敗")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            every { repository.voicePitch() } returns pitchFlow
            every { observeSoundVolume() } returns flowOf(42)
            coEvery { speakText("試聴", volume = 42) } throws error
            val viewModel = createViewModel()
            val subscription = viewModel.uiState.launchIn(backgroundScope)
            try {
                runCurrent()

                viewModel.onPreviewClicked("試聴")
                runCurrent()

                assertFalse(viewModel.uiState.value.isPreviewing)
                verify(exactly = 1) { captureError(error) }
                coEvery { speakText("試聴", volume = 42) } returns Unit
                viewModel.onPreviewClicked("試聴")
                runCurrent()
                assertFalse(viewModel.uiState.value.isPreviewing)
                verify(exactly = 1) { repository.voicePitch() }
                verify(exactly = 2) { observeSoundVolume() }
                coVerify(exactly = 2) { speakText("試聴", volume = 42) }
                confirmVerified(repository, observeSoundVolume, speakText, errorCapture)
            } finally {
                subscription.cancel()
                unmockkStatic(errorCapture)
            }
        }

    @Test
    fun `試聴のキャンセルは通常の失敗として扱わない`() =
        runTest {
            every { repository.voicePitch() } returns pitchFlow
            every { observeSoundVolume() } returns flowOf(42)
            val cancellation = CancellationException("キャンセル")
            var completionCause: Throwable? = null
            coEvery { speakText("試聴", volume = 42) } coAnswers {
                currentCoroutineContext()[Job]!!.invokeOnCompletion { completionCause = it }
                throw cancellation
            }
            val viewModel = createViewModel()

            viewModel.onPreviewClicked("試聴")
            runCurrent()

            assertEquals(cancellation, completionCause)
            verify(exactly = 1) { repository.voicePitch() }
            verify(exactly = 1) { observeSoundVolume() }
            coVerify(exactly = 1) { speakText("試聴", volume = 42) }
            confirmVerified(repository, observeSoundVolume, speakText)
        }

    @Test
    fun `停止した古い試聴が遅れて終了しても新しい試聴状態を消さない`() =
        runTest {
            every { repository.voicePitch() } returns pitchFlow
            every { observeSoundVolume() } returns flowOf(42)
            val oldFinish = CompletableDeferred<Unit>()
            val newFinish = CompletableDeferred<Unit>()
            var calls = 0
            coEvery { speakText("試聴", volume = 42) } coAnswers {
                if (++calls == 1) {
                    // キャンセルに協調しない外部処理が、停止と再開の後に終了する状況を再現する。
                    withContext(NonCancellable) { oldFinish.await() }
                } else {
                    newFinish.await()
                }
            }
            val viewModel = createViewModel()
            val subscription = viewModel.uiState.launchIn(backgroundScope)
            runCurrent()

            viewModel.onPreviewClicked("試聴")
            runCurrent()
            viewModel.onPreviewClicked("試聴")
            runCurrent()
            viewModel.onPreviewClicked("試聴")
            runCurrent()
            assertTrue(viewModel.uiState.value.isPreviewing)
            oldFinish.complete(Unit)
            runCurrent()
            assertTrue(viewModel.uiState.value.isPreviewing)
            newFinish.complete(Unit)
            runCurrent()
            assertFalse(viewModel.uiState.value.isPreviewing)

            subscription.cancel()
            verify(exactly = 1) { repository.voicePitch() }
            verify(exactly = 2) { observeSoundVolume() }
            coVerify(exactly = 2) { speakText("試聴", volume = 42) }
            confirmVerified(repository, observeSoundVolume, speakText)
        }

    @Test
    fun `スライダー操作の保存が終わってから試聴を始める`() =
        runTest {
            every { repository.voicePitch() } returns pitchFlow
            every { observeSoundVolume() } returns flowOf(42)
            val saveFinish = CompletableDeferred<Unit>()
            coEvery { repository.saveVoicePitch(1.2f) } coAnswers { saveFinish.await() }
            coEvery { speakText("試聴", volume = 42) } returns Unit
            val viewModel = createViewModel()

            viewModel.onPitchChanged(1.2f)
            viewModel.onPreviewClicked("試聴")
            runCurrent()
            coVerify(exactly = 0) { speakText("試聴", volume = 42) }
            saveFinish.complete(Unit)
            runCurrent()

            verify(exactly = 1) { repository.voicePitch() }
            coVerify(exactly = 1) { repository.saveVoicePitch(1.2f) }
            verify(exactly = 1) { observeSoundVolume() }
            coVerify(exactly = 1) { speakText("試聴", volume = 42) }
            confirmVerified(repository, observeSoundVolume, speakText)
        }

    @Test
    fun `ペインを離れると再生中の試聴を止める`() =
        runTest {
            every { repository.voicePitch() } returns pitchFlow
            every { observeSoundVolume() } returns flowOf(42)
            var speakJob: Job? = null
            coEvery { speakText("試聴", volume = 42) } coAnswers {
                speakJob = currentCoroutineContext()[Job]
                CompletableDeferred<Unit>().await()
            }
            val viewModel = createViewModel()
            val subscription = viewModel.uiState.launchIn(backgroundScope)
            runCurrent()
            viewModel.onPreviewClicked("試聴")
            runCurrent()
            assertTrue(viewModel.uiState.value.isPreviewing)

            viewModel.onPreviewStopped()
            runCurrent()

            assertFalse(viewModel.uiState.value.isPreviewing)
            assertTrue(requireNotNull(speakJob).isCancelled)
            subscription.cancel()
            verify(exactly = 1) { repository.voicePitch() }
            verify(exactly = 1) { observeSoundVolume() }
            coVerify(exactly = 1) { speakText("試聴", volume = 42) }
            confirmVerified(repository, observeSoundVolume, speakText)
        }

    @Test
    fun `試聴していないときにペインを離れても何も起きない`() =
        runTest {
            every { repository.voicePitch() } returns pitchFlow
            val viewModel = createViewModel()
            val subscription = viewModel.uiState.launchIn(backgroundScope)
            runCurrent()

            viewModel.onPreviewStopped()
            runCurrent()

            assertFalse(viewModel.uiState.value.isPreviewing)
            subscription.cancel()
            verify(exactly = 1) { repository.voicePitch() }
            confirmVerified(repository, observeSoundVolume, speakText)
        }

    @Test
    fun `声の高さの下限と上限とデフォルト値を保存する`() =
        runTest {
            every { repository.voicePitch() } returns pitchFlow
            coEvery { repository.saveVoicePitch(0.5f) } answers { pitchFlow.update { 0.5f } }
            coEvery { repository.saveVoicePitch(2.0f) } answers { pitchFlow.update { 2.0f } }
            coEvery { repository.saveVoicePitch(1.0f) } answers { pitchFlow.update { 1.0f } }
            val viewModel = createViewModel()

            viewModel.onPitchChanged(0.5f)
            assertEquals(OtherVoicePitchDetailUiState(pitch = 0.5f), viewModel.uiState.first())
            viewModel.onPitchChanged(2.0f)
            assertEquals(OtherVoicePitchDetailUiState(pitch = 2.0f), viewModel.uiState.first())
            viewModel.onPitchChanged(1.0f)
            assertEquals(OtherVoicePitchDetailUiState(pitch = 1.0f), viewModel.uiState.first())

            verify(exactly = 1) { repository.voicePitch() }
            coVerify(exactly = 1) { repository.saveVoicePitch(0.5f) }
            coVerify(exactly = 1) { repository.saveVoicePitch(2.0f) }
            coVerify(exactly = 1) { repository.saveVoicePitch(1.0f) }
            confirmVerified(repository)
        }

    @Test
    fun `声の高さの保存が失敗しても記録して例外を伝播させない`() =
        runTest {
            val error = IOException("fail")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            every { repository.voicePitch() } returns pitchFlow
            coEvery { repository.saveVoicePitch(0.7f) } throws error
            try {
                val viewModel = createViewModel()

                viewModel.onPitchChanged(0.7f)

                verify(exactly = 1) { captureError(error) }
                confirmVerified(errorCapture)
            } finally {
                unmockkStatic(errorCapture)
            }
            coVerify(exactly = 1) { repository.saveVoicePitch(0.7f) }
            verify(exactly = 1) { repository.voicePitch() }
            confirmVerified(repository)
        }
}
