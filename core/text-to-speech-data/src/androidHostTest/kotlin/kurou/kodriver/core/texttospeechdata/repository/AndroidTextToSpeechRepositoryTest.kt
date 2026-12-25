@file:Suppress("FunctionNaming", "TooManyFunctions")

package kurou.kodriver.core.texttospeechdata.repository

import android.media.AudioAttributes
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.AndroidAudioUsage
import kurou.kodriver.domain.model.SpeechOptions
import kurou.kodriver.domain.model.TextToSpeechUnavailableReason
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AndroidTextToSpeechRepositoryTest {
    @Test
    fun `保存済み用途をAndroidのAudioAttributes usageへ変換する`() {
        assertEquals(AudioAttributes.USAGE_MEDIA, androidAudioUsageToPlatformUsage(AndroidAudioUsage.MEDIA))
        assertEquals(
            AudioAttributes.USAGE_VOICE_COMMUNICATION,
            androidAudioUsageToPlatformUsage(AndroidAudioUsage.COMMUNICATION),
        )
        assertEquals(
            AudioAttributes.USAGE_NOTIFICATION_RINGTONE,
            androidAudioUsageToPlatformUsage(AndroidAudioUsage.RINGTONE),
        )
        assertEquals(
            AudioAttributes.USAGE_NOTIFICATION,
            androidAudioUsageToPlatformUsage(AndroidAudioUsage.NOTIFICATION),
        )
        assertEquals(AudioAttributes.USAGE_ALARM, androidAudioUsageToPlatformUsage(AndroidAudioUsage.ALARM))
        assertEquals(
            AudioAttributes.USAGE_ASSISTANT,
            androidAudioUsageToPlatformUsage(AndroidAudioUsage.ASSISTANT),
        )
    }

    private val voice: Voice = mockk()
    private val customVoice: Voice = mockk()
    private val englishVoice: Voice = mockk()
    private val textToSpeech: TextToSpeech = mockk(relaxUnitFun = true)
    private var factoryCallCount = 0
    private val listenerSlot = slot<UtteranceProgressListener>()
    private val params: Bundle = mockk()
    private val requestedVolumes = mutableListOf<Float>()
    private val volumeParamsFactory: (Float) -> Bundle = { volume ->
        requestedVolumes += volume
        params
    }
    private val audioAttributes: AudioAttributes = mockk()
    private val requestedAudioUsages = mutableListOf<AndroidAudioUsage>()
    private val audioAttributesFactory: (AndroidAudioUsage) -> AudioAttributes = { usage ->
        requestedAudioUsages += usage
        audioAttributes
    }

    private val reportedFailures = mutableListOf<String>()

    private val createRepository: (Int) -> AndroidTextToSpeechRepository = { initStatus ->
        AndroidTextToSpeechRepository(
            factory(initStatus),
            volumeParamsFactory = volumeParamsFactory,
            audioAttributesFactory = audioAttributesFactory,
            failureReporter = { reportedFailures += it },
        )
    }

    /** `OnInitListener` を同期的に [status] で呼び出してから [textToSpeech] を返すFakeのファクトリ。 */
    private fun factory(status: Int): (TextToSpeech.OnInitListener) -> TextToSpeech =
        { listener ->
            factoryCallCount++
            listener.onInit(status)
            textToSpeech
        }

    /** 発話要求を受け付け、直ちに完了通知を返す。 */
    private fun completeImmediately(utteranceId: String): Int {
        listenerSlot.captured.onDone(utteranceId)
        return TextToSpeech.SUCCESS
    }

    @Test
    fun `端末の既定が英語でも日本語の初期音声を保持し個別音声の指定で変えない`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns voice
            every { textToSpeech.defaultVoice } returns englishVoice
            every { voice.name } returns "japanese-default"
            every { customVoice.name } returns "custom"
            every { textToSpeech.voices } returns setOf(customVoice)
            every { textToSpeech.setVoice(customVoice) } answers {
                every { textToSpeech.voice } returns customVoice
                TextToSpeech.SUCCESS
            }
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            } answers { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)
            val voiceListRepository =
                AndroidVoiceListRepository(
                    engineProvider = { repository.engineOrNull() },
                    defaultVoiceIdProvider = { repository.defaultVoiceId },
                )

            assertNull(repository.defaultVoiceId)
            repository.engineOrNull()
            assertEquals("japanese-default", repository.defaultVoiceId)
            repository.speak("読み上げ", queue = true, options = SpeechOptions(voiceId = "custom"))
            assertEquals("japanese-default", repository.defaultVoiceId)
            // 再取得でも個別指定の音声を既定と誤認しない。
            every { customVoice.locale } returns Locale.JAPANESE
            every { customVoice.isNetworkConnectionRequired } returns false
            every { customVoice.features } returns emptySet()
            assertFalse(voiceListRepository.availableVoices().single().isDefault)

            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 0) { textToSpeech.defaultVoice }
            verify(exactly = 1) { voice.name }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 2) { textToSpeech.voices }
            verify(exactly = 1) { textToSpeech.setVoice(customVoice) }
            verify(exactly = 4) { customVoice.name }
            verify(exactly = 1) { customVoice.locale }
            verify(exactly = 1) { customVoice.isNetworkConnectionRequired }
            verify(exactly = 1) { customVoice.features }
            verify(exactly = 1) {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech, voice, customVoice, englishVoice)
        }

    @Test
    fun `初期音声の取得に失敗しても利用可能でIDは不明とする`() =
        runTest {
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } throws IllegalStateException("voice")
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            val repository = createRepository(TextToSpeech.SUCCESS)

            assertTrue(repository.isAvailable())
            assertNull(repository.defaultVoiceId)

            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `初期化待機中にキャンセルされた場合はエンジンを解放する`() =
        runTest {
            every { textToSpeech.shutdown() } returns Unit
            val initListeners = mutableListOf<TextToSpeech.OnInitListener>()
            val repository =
                AndroidTextToSpeechRepository(
                    textToSpeechFactory = { listener ->
                        factoryCallCount++
                        initListeners += listener
                        textToSpeech
                    },
                    volumeParamsFactory = volumeParamsFactory,
                )

            val job = launch { repository.isAvailable() }
            runCurrent()
            assertEquals(1, initListeners.size)
            assertFalse(job.isCompleted)

            job.cancel()
            job.join()

            assertTrue(job.isCancelled)
            assertEquals(1, factoryCallCount)
            verify(exactly = 1) { textToSpeech.shutdown() }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `初期化待機中のキャンセル後は次の呼び出しで再初期化する`() =
        runTest {
            every { textToSpeech.shutdown() } returns Unit
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            val initListeners = mutableListOf<TextToSpeech.OnInitListener>()
            val repository =
                AndroidTextToSpeechRepository(
                    textToSpeechFactory = { listener ->
                        factoryCallCount++
                        initListeners += listener
                        textToSpeech
                    },
                    volumeParamsFactory = volumeParamsFactory,
                )

            val cancelledJob = launch { repository.isAvailable() }
            runCurrent()
            assertEquals(1, factoryCallCount)
            cancelledJob.cancel()
            cancelledJob.join()

            var available = false
            val retryJob = launch { available = repository.isAvailable() }
            runCurrent()

            assertTrue(cancelledJob.isCancelled)
            assertEquals(2, factoryCallCount)
            assertFalse(retryJob.isCompleted)
            initListeners[1].onInit(TextToSpeech.SUCCESS)
            retryJob.join()

            assertTrue(available)
            verify(exactly = 1) { textToSpeech.shutdown() }
            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `初期音声の取得中のキャンセルは再スローする`() =
        runTest {
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } throws CancellationException("voice")
            val repository = createRepository(TextToSpeech.SUCCESS)

            assertFailsWith<CancellationException> { repository.isAvailable() }
            assertNull(repository.defaultVoiceId)

            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.voice }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `初期化に成功した場合はspeakでテキストを読み上げる`() =
        runTest {
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            val utteranceIdSlot = slot<String>()
            every {
                textToSpeech.speak("ベストラップ", TextToSpeech.QUEUE_ADD, params, capture(utteranceIdSlot))
            } answers {
                listenerSlot.captured.onDone(utteranceIdSlot.captured)
                TextToSpeech.SUCCESS
            }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("ベストラップ", queue = true, options = SpeechOptions(volume = 40))

            assertEquals(listOf(0.4f), requestedVolumes)
            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) {
                textToSpeech.speak("ベストラップ", TextToSpeech.QUEUE_ADD, params, utteranceIdSlot.captured)
            }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `完了通知までsuspendし重複とnullの通知を無視する`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            val utteranceIdSlot = slot<String>()
            every {
                textToSpeech.speak("ベストラップ", TextToSpeech.QUEUE_FLUSH, params, capture(utteranceIdSlot))
            } returns TextToSpeech.SUCCESS
            val repository = createRepository(TextToSpeech.SUCCESS)
            var completed = false

            val job =
                launch {
                    repository.speak("ベストラップ", queue = false)
                    completed = true
                }
            runCurrent()

            assertFalse(completed)

            listenerSlot.captured.onDone(utteranceIdSlot.captured)
            job.join()
            listenerSlot.captured.onDone(utteranceIdSlot.captured)
            listenerSlot.captured.onDone(null)

            assertTrue(completed)
            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) {
                textToSpeech.speak("ベストラップ", TextToSpeech.QUEUE_FLUSH, params, utteranceIdSlot.captured)
            }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `読み上げエラーでもspeakは完了する`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            val utteranceIdSlot = slot<String>()
            every {
                textToSpeech.speak("ベストラップ", TextToSpeech.QUEUE_FLUSH, params, capture(utteranceIdSlot))
            } returns TextToSpeech.SUCCESS
            val repository = createRepository(TextToSpeech.SUCCESS)
            var completed = false

            val job =
                launch {
                    repository.speak("ベストラップ", queue = false)
                    completed = true
                }
            runCurrent()

            @Suppress("DEPRECATION")
            listenerSlot.captured.onError(utteranceIdSlot.captured)
            job.join()

            assertTrue(completed)
            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) {
                textToSpeech.speak("ベストラップ", TextToSpeech.QUEUE_FLUSH, params, utteranceIdSlot.captured)
            }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `再生中にキャンセルされた場合は読み上げを停止する`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            val utteranceIdSlot = slot<String>()
            every {
                textToSpeech.speak("ベストラップ", TextToSpeech.QUEUE_FLUSH, params, capture(utteranceIdSlot))
            } returns TextToSpeech.SUCCESS
            every { textToSpeech.stop() } returns TextToSpeech.SUCCESS
            val repository = createRepository(TextToSpeech.SUCCESS)

            val job = launch { repository.speak("ベストラップ", queue = false) }
            runCurrent()
            listenerSlot.captured.onStart(utteranceIdSlot.captured)

            job.cancel()
            job.join()

            assertTrue(job.isCancelled)
            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) {
                textToSpeech.speak("ベストラップ", TextToSpeech.QUEUE_FLUSH, params, utteranceIdSlot.captured)
            }
            verify(exactly = 1) { textToSpeech.stop() }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `speak成功後の開始前に単独発話がキャンセルされた場合は読み上げを停止する`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            val utteranceIdSlot = slot<String>()
            every {
                textToSpeech.speak("ベストラップ", TextToSpeech.QUEUE_FLUSH, params, capture(utteranceIdSlot))
            } returns TextToSpeech.SUCCESS
            every { textToSpeech.stop() } returns TextToSpeech.SUCCESS
            val repository = createRepository(TextToSpeech.SUCCESS)

            val job = launch { repository.speak("ベストラップ", queue = false) }
            runCurrent()
            job.cancel()
            job.join()

            assertTrue(job.isCancelled)
            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) {
                textToSpeech.speak("ベストラップ", TextToSpeech.QUEUE_FLUSH, params, utteranceIdSlot.captured)
            }
            verify(exactly = 1) { textToSpeech.stop() }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `発話要求が拒否された場合はエンジンを作り直して設定を適用し直し再試行する`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.5f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.2f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.voices } returns setOf(voice)
            every { voice.name } returns "custom"
            every { textToSpeech.setVoice(voice) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.shutdown() } returns Unit
            every {
                textToSpeech.speak("ベストラップ", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1")
            } returns TextToSpeech.ERROR
            every {
                textToSpeech.speak("ベストラップ", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2")
            } answers { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("ベストラップ", options = SpeechOptions(voiceId = "custom", speed = 1.5f, pitch = 1.2f))

            assertEquals(2, factoryCallCount)
            assertEquals(emptyList(), reportedFailures)
            verify(exactly = 2) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 2) { textToSpeech.voice }
            verify(exactly = 2) { textToSpeech.voices }
            verify(exactly = 2) { voice.name }
            verify(exactly = 2) { textToSpeech.setVoice(voice) }
            verify(exactly = 2) { textToSpeech.setSpeechRate(1.5f) }
            verify(exactly = 2) { textToSpeech.setPitch(1.2f) }
            verify(exactly = 2) { textToSpeech.setAudioAttributes(audioAttributes) }
            verify(exactly = 2) { textToSpeech.setOnUtteranceProgressListener(ofType<UtteranceProgressListener>()) }
            verify(exactly = 1) { textToSpeech.shutdown() }
            verify(exactly = 1) {
                textToSpeech.speak("ベストラップ", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1")
            }
            verify(exactly = 1) {
                textToSpeech.speak("ベストラップ", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2")
            }
            confirmVerified(textToSpeech, voice)
        }

    @Test
    fun `作り直しに失敗した場合は理由を記録し次の読み上げで再び作り直す`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returnsMany
                listOf(
                    TextToSpeech.LANG_AVAILABLE,
                    TextToSpeech.LANG_NOT_SUPPORTED,
                    TextToSpeech.LANG_AVAILABLE,
                )
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.shutdown() } returns Unit
            every {
                textToSpeech.speak("失敗", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1")
            } returns TextToSpeech.ERROR
            every {
                textToSpeech.speak("復帰", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2")
            } answers { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("失敗")
            assertEquals(1, reportedFailures.size)
            repository.speak("復帰")

            assertEquals(3, factoryCallCount)
            verify(exactly = 3) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 2) { textToSpeech.voice }
            verify(exactly = 2) { textToSpeech.setOnUtteranceProgressListener(ofType<UtteranceProgressListener>()) }
            verify(exactly = 2) { textToSpeech.shutdown() }
            verify(exactly = 2) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 2) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 2) { textToSpeech.setAudioAttributes(audioAttributes) }
            verify(exactly = 1) { textToSpeech.speak("失敗", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1") }
            verify(exactly = 1) { textToSpeech.speak("復帰", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2") }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `再試行も拒否された場合は記録してエンジンを解放する`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.shutdown() } returns Unit
            every {
                textToSpeech.speak("失敗", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1")
            } returns TextToSpeech.ERROR
            every {
                textToSpeech.speak("失敗", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2")
            } returns TextToSpeech.ERROR
            every {
                textToSpeech.speak("復帰", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_3")
            } answers { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("失敗")

            assertEquals(2, factoryCallCount)
            assertEquals(1, reportedFailures.size)
            // 初期化できても拒否され続けている間は理由を返し、受け付けられたら消す。
            assertEquals(TextToSpeechUnavailableReason.EngineMissing, repository.unavailableReason())
            repository.speak("復帰")
            assertNull(repository.unavailableReason())
            assertEquals(3, factoryCallCount)
            verify(exactly = 3) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 3) { textToSpeech.voice }
            verify(exactly = 3) { textToSpeech.setOnUtteranceProgressListener(ofType<UtteranceProgressListener>()) }
            verify(exactly = 2) { textToSpeech.shutdown() }
            verify(exactly = 3) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 3) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 3) { textToSpeech.setAudioAttributes(audioAttributes) }
            verify(exactly = 1) { textToSpeech.speak("失敗", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1") }
            verify(exactly = 1) { textToSpeech.speak("失敗", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2") }
            verify(exactly = 1) { textToSpeech.speak("復帰", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_3") }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `完了通知が届かない場合は待ち時間を含む上限で打ち切りエンジンを解放する`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(0.5f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.shutdown() } returns Unit
            every {
                textToSpeech.speak("あいうえお", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            } returns TextToSpeech.SUCCESS
            every {
                textToSpeech.speak("かきくけこ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_2")
            } returns TextToSpeech.SUCCESS
            val repository = createRepository(TextToSpeech.SUCCESS)
            val options = SpeechOptions(speed = 0.5f)

            val first = launch { repository.speak("あいうえお", queue = true, options = options) }
            runCurrent()
            val second = launch { repository.speak("かきくけこ", queue = true, options = options) }
            runCurrent()

            // 1件の上限は 15秒 + 5文字 * 1秒 / 0.5倍 = 25秒。
            advanceTimeBy(24_999)
            assertTrue(first.isActive)
            advanceTimeBy(2)
            assertTrue(first.isCompleted)
            // 打ち切りでエンジンを解放するため、後ろに並んだ発話も完了する。
            assertTrue(second.isCompleted)

            assertEquals(1, reportedFailures.size)
            verify(exactly = 1) { textToSpeech.shutdown() }
            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.setSpeechRate(0.5f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            verify(exactly = 1) {
                textToSpeech.speak("あいうえお", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            }
            verify(exactly = 1) {
                textToSpeech.speak("かきくけこ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_2")
            }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `キャンセル後もキューに残る発話の上限を後ろの発話の待ち時間に含める`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(0.5f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.shutdown() } returns Unit
            every {
                textToSpeech.speak("あいうえお", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            } returns TextToSpeech.SUCCESS
            every {
                textToSpeech.speak("かきくけこ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_2")
            } returns TextToSpeech.SUCCESS
            val repository = createRepository(TextToSpeech.SUCCESS)
            val options = SpeechOptions(speed = 0.5f)

            val first = launch { repository.speak("あいうえお", queue = true, options = options) }
            runCurrent()
            val second = launch { repository.speak("かきくけこ", queue = true, options = options) }
            runCurrent()
            first.cancel()
            first.join()

            // 2件分の 25秒 + 25秒 を待つ。
            advanceTimeBy(49_999)
            assertTrue(second.isActive)
            advanceTimeBy(2)
            assertTrue(second.isCompleted)

            assertEquals(1, reportedFailures.size)
            verify(exactly = 1) { textToSpeech.shutdown() }
            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.setSpeechRate(0.5f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            verify(exactly = 1) {
                textToSpeech.speak("あいうえお", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            }
            verify(exactly = 1) {
                textToSpeech.speak("かきくけこ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_2")
            }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `別の呼び出しが作り直したエンジンは解放せずにそのまま使う`() =
        runTest {
            val recreated: TextToSpeech = mockk(relaxUnitFun = true)
            val engines = ArrayDeque(listOf(textToSpeech, recreated))
            val usageGate = CompletableDeferred<AndroidAudioUsage>()
            var resolveCount = 0
            listOf(textToSpeech, recreated).forEach { engine ->
                every { engine.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
                every { engine.voice } returns null
                every { engine.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
                every { engine.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
                every { engine.setPitch(1.0f) } returns TextToSpeech.SUCCESS
                every { engine.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            }
            every { textToSpeech.shutdown() } returns Unit
            every { textToSpeech.speak("後", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1") } returns
                TextToSpeech.ERROR
            every { recreated.speak("後", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2") } answers
                { completeImmediately(arg(3)) }
            every { recreated.setSpeechRate(1.5f) } returns TextToSpeech.SUCCESS
            every { recreated.speak("先", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_4") } answers
                { completeImmediately(arg(3)) }
            val repository =
                AndroidTextToSpeechRepository(
                    textToSpeechFactory = { listener ->
                        factoryCallCount++
                        listener.onInit(TextToSpeech.SUCCESS)
                        engines.removeFirst()
                    },
                    volumeParamsFactory = volumeParamsFactory,
                    audioUsageProvider = {
                        resolveCount++
                        if (resolveCount == 1) usageGate.await() else AndroidAudioUsage.MEDIA
                    },
                    audioAttributesFactory = audioAttributesFactory,
                    failureReporter = { reportedFailures += it },
                )

            // 「先」は古いエンジンを取得した状態で止まり、その間に「後」がエンジンを作り直す。
            val delayed = launch { repository.speak("先", options = SpeechOptions(speed = 1.5f)) }
            runCurrent()
            repository.speak("後")
            usageGate.complete(AndroidAudioUsage.MEDIA)
            delayed.join()

            assertEquals(2, factoryCallCount)
            assertEquals(emptyList(), reportedFailures)
            listOf(textToSpeech, recreated).forEach { engine ->
                verify(exactly = 1) { engine.setLanguage(Locale.JAPANESE) }
                verify(exactly = 1) { engine.voice }
                verify(exactly = 1) { engine.setOnUtteranceProgressListener(ofType<UtteranceProgressListener>()) }
            }
            verify(exactly = 1) { textToSpeech.shutdown() }
            verify(exactly = 1) { textToSpeech.speak("後", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1") }
            verify(exactly = 1) { recreated.speak("後", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2") }
            verify(exactly = 1) { recreated.setSpeechRate(1.5f) }
            verify(exactly = 1) { recreated.speak("先", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_4") }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            verify(exactly = 1) { recreated.setSpeechRate(1.0f) }
            verify(exactly = 1) { recreated.setPitch(1.0f) }
            verify(exactly = 1) { recreated.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech, recreated)
        }

    @Test
    fun `stopによる打ち切りでonStopが呼ばれた場合もspeakは完了する`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            val utteranceIdSlot = slot<String>()
            every {
                textToSpeech.speak("ベストラップ", TextToSpeech.QUEUE_FLUSH, params, capture(utteranceIdSlot))
            } returns TextToSpeech.SUCCESS
            val repository = createRepository(TextToSpeech.SUCCESS)
            var completed = false

            val job =
                launch {
                    repository.speak("ベストラップ", queue = false)
                    completed = true
                }
            runCurrent()

            listenerSlot.captured.onStop(utteranceIdSlot.captured, true)
            job.join()

            assertTrue(completed)
            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) {
                textToSpeech.speak("ベストラップ", TextToSpeech.QUEUE_FLUSH, params, utteranceIdSlot.captured)
            }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `新しい発話要求は打ち切られる古い発話をonStop等を待たず即座に完了させる`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            val utteranceIdSlot = slot<String>()
            every {
                textToSpeech.speak("古い発話", TextToSpeech.QUEUE_FLUSH, params, capture(utteranceIdSlot))
            } returns TextToSpeech.SUCCESS andThen TextToSpeech.SUCCESS
            val newUtteranceIdSlot = slot<String>()
            every {
                textToSpeech.speak("新しい発話", TextToSpeech.QUEUE_FLUSH, params, capture(newUtteranceIdSlot))
            } returns TextToSpeech.SUCCESS
            val repository = createRepository(TextToSpeech.SUCCESS)
            var oldCompleted = false

            val oldJob =
                launch {
                    repository.speak("古い発話", queue = false)
                    oldCompleted = true
                }
            runCurrent()
            assertFalse(oldCompleted)

            // 新しい発話要求（QUEUE_FLUSH）を出すと、onStop等の通知を待たず古い発話が即座に完了する。
            val newJob = launch { repository.speak("新しい発話", queue = false) }
            runCurrent()
            val newUtteranceId = newUtteranceIdSlot.captured

            assertTrue(oldCompleted)
            oldJob.join()

            listenerSlot.captured.onDone(newUtteranceId)
            newJob.join()

            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) {
                textToSpeech.speak("古い発話", TextToSpeech.QUEUE_FLUSH, params, utteranceIdSlot.captured)
            }
            verify(exactly = 1) {
                textToSpeech.speak("新しい発話", TextToSpeech.QUEUE_FLUSH, params, newUtteranceId)
            }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `再生開始前にキャンセルされた場合は再生中の別の発話を止めない`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            val utteranceIdSlot = slot<String>()
            every {
                textToSpeech.speak("A", TextToSpeech.QUEUE_FLUSH, params, capture(utteranceIdSlot))
            } returns TextToSpeech.SUCCESS andThen TextToSpeech.SUCCESS
            val utteranceIdBSlot = slot<String>()
            every {
                textToSpeech.speak("B", TextToSpeech.QUEUE_ADD, params, capture(utteranceIdBSlot))
            } returns TextToSpeech.SUCCESS
            val repository = createRepository(TextToSpeech.SUCCESS)

            // Aが実際に再生中（onStart済み）。
            val jobA = launch { repository.speak("A", queue = false) }
            runCurrent()
            val utteranceIdA = utteranceIdSlot.captured
            listenerSlot.captured.onStart(utteranceIdA)

            // BはAの後ろにキューイングされただけで、まだ再生開始（onStart）していない。
            val jobB = launch { repository.speak("B", queue = true) }
            runCurrent()

            // Bをキャンセルしても、まだ再生中のAを巻き添えで止めない。
            jobB.cancel()
            jobB.join()
            verify(exactly = 0) { textToSpeech.stop() }

            listenerSlot.captured.onDone(utteranceIdA)
            jobA.join()

            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) {
                textToSpeech.speak("A", TextToSpeech.QUEUE_FLUSH, params, utteranceIdA)
            }
            verify(exactly = 1) {
                textToSpeech.speak("B", TextToSpeech.QUEUE_ADD, params, utteranceIdBSlot.captured)
            }
            verify(exactly = 0) { textToSpeech.stop() }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `初期化は最初の1回のみ行う`() =
        runTest {
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            val repository = createRepository(TextToSpeech.SUCCESS)

            assertTrue(repository.isAvailable())
            assertTrue(repository.isAvailable())

            assertEquals(1, factoryCallCount)

            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `利用可能な場合はunavailableReasonがnullを返す`() =
        runTest {
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            val repository = createRepository(TextToSpeech.SUCCESS)

            assertNull(repository.unavailableReason())

            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `読み上げ言語が利用できない場合は利用不可としてエンジンを破棄しLanguageDataMissingを返す`() =
        runTest {
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_NOT_SUPPORTED
            val repository = createRepository(TextToSpeech.SUCCESS)

            assertEquals(TextToSpeechUnavailableReason.LanguageDataMissing, repository.unavailableReason())
            assertFalse(repository.isAvailable())
            repository.speak("ベストラップ", queue = false)

            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.shutdown() }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `初期化に失敗した場合は利用不可としてエンジンを破棄しEngineMissingを返す`() =
        runTest {
            val repository = createRepository(TextToSpeech.ERROR)

            assertEquals(TextToSpeechUnavailableReason.EngineMissing, repository.unavailableReason())
            assertFalse(repository.isAvailable())

            verify(exactly = 1) { textToSpeech.shutdown() }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `発話完了通知リスナーの登録に失敗した場合は利用不可としてエンジンを破棄しEngineMissingを返す`() =
        runTest {
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.ERROR
            val repository = createRepository(TextToSpeech.SUCCESS)

            assertEquals(TextToSpeechUnavailableReason.EngineMissing, repository.unavailableReason())
            assertFalse(repository.isAvailable())

            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.shutdown() }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `空白のみのテキストは読み上げず初期化も行わない`() =
        runTest {
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("  ", queue = false)

            assertEquals(0, factoryCallCount)
            confirmVerified(textToSpeech)
        }

    @Test
    fun `利用不可だった後にunavailableReasonを呼ぶと再初期化して利用可能になればnullを返す`() =
        runTest {
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returnsMany
                listOf(TextToSpeech.LANG_NOT_SUPPORTED, TextToSpeech.LANG_AVAILABLE)
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            val repository = createRepository(TextToSpeech.SUCCESS)

            assertEquals(TextToSpeechUnavailableReason.LanguageDataMissing, repository.unavailableReason())
            assertFalse(repository.isAvailable())
            assertNull(repository.unavailableReason())
            assertTrue(repository.isAvailable())

            assertEquals(2, factoryCallCount)
            verify(exactly = 2) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.shutdown() }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `利用不可の間はisAvailableとspeakでは再初期化しない`() =
        runTest {
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_NOT_SUPPORTED
            val repository = createRepository(TextToSpeech.SUCCESS)

            assertFalse(repository.isAvailable())
            assertFalse(repository.isAvailable())
            repository.speak("ベストラップ", queue = false)

            assertEquals(1, factoryCallCount)
            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.shutdown() }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `音声IDが見つからないと日本語へ戻す`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.voices } returns emptySet()
            every {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            } answers { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("読み上げ", queue = true, options = SpeechOptions(voiceId = "ja-jp-x-jab-local"))

            verify(exactly = 2) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.voices }
            verify(exactly = 1) {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `音声の適用が失敗すると日本語へ戻す`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.voices } returns setOf(voice)
            every { voice.name } returns "ja-jp-x-jab-local"
            every { textToSpeech.setVoice(voice) } returns TextToSpeech.ERROR
            every {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            } answers { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("読み上げ", queue = true, options = SpeechOptions(voiceId = "ja-jp-x-jab-local"))

            verify(exactly = 2) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.voices }
            verify(exactly = 1) { voice.name }
            verify(exactly = 1) { textToSpeech.setVoice(voice) }
            verify(exactly = 1) {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech, voice)
        }

    @Test
    fun `同じ音声IDは重複して適用しない`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.voices } returns setOf(voice)
            every { voice.name } returns "ja-jp-x-jab-local"
            every { textToSpeech.setVoice(voice) } returns TextToSpeech.SUCCESS
            every {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            } answers { completeImmediately(arg(3)) }
            every {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_2")
            } answers { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("読み上げ", queue = true, options = SpeechOptions(voiceId = "ja-jp-x-jab-local"))
            repository.speak("読み上げ", queue = true, options = SpeechOptions(voiceId = "ja-jp-x-jab-local"))

            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.voices }
            verify(exactly = 1) { voice.name }
            verify(exactly = 1) { textToSpeech.setVoice(voice) }
            verify(exactly = 1) {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            }
            verify(exactly = 1) {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_2")
            }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech, voice)
        }

    @Test
    fun `指定音声から空に戻すと日本語を再適用する`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.voices } returns setOf(voice)
            every { voice.name } returns "ja-jp-x-jab-local"
            every { textToSpeech.setVoice(voice) } returns TextToSpeech.SUCCESS
            every {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            } answers { completeImmediately(arg(3)) }
            every {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_2")
            } answers { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("読み上げ", queue = true, options = SpeechOptions(voiceId = "ja-jp-x-jab-local"))
            repository.speak("読み上げ", queue = true, options = SpeechOptions(voiceId = ""))

            verify(exactly = 2) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.voices }
            verify(exactly = 1) { voice.name }
            verify(exactly = 1) { textToSpeech.setVoice(voice) }
            verify(exactly = 1) {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            }
            verify(exactly = 1) {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_2")
            }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech, voice)
        }

    @Test
    fun `音声一覧がnullなら日本語へ戻す`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.voices } returns null
            every {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            } answers { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("読み上げ", queue = true, options = SpeechOptions(voiceId = "ja-jp-x-jab-local"))

            verify(exactly = 2) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.voices }
            verify(exactly = 1) {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `音声一覧の取得例外なら日本語へ戻す`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.voices } throws IllegalStateException("voices")
            every {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            } answers { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("読み上げ", queue = true, options = SpeechOptions(voiceId = "ja-jp-x-jab-local"))

            verify(exactly = 2) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.voices }
            verify(exactly = 1) {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `音声が見つからない場合は日本語へ戻し次の要求で再検索する`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.voices } returns setOf(voice)
            every { voice.name } returns "別の音声"
            every {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            } answers { completeImmediately(arg(3)) }
            every {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_2")
            } answers { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("読み上げ", queue = true, options = SpeechOptions(voiceId = "ja-jp-x-jab-local"))
            repository.speak("読み上げ", queue = true, options = SpeechOptions(voiceId = "ja-jp-x-jab-local"))

            verify(exactly = 3) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 2) { textToSpeech.voices }
            verify(exactly = 2) { voice.name }
            verify(exactly = 0) { textToSpeech.setVoice(voice) }
            verify(exactly = 1) {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1")
            }
            verify(exactly = 1) {
                textToSpeech.speak("読み上げ", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_2")
            }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech, voice)
        }

    @Test
    fun `engineOrNullは初期化成功時に同じエンジンを返す`() =
        runTest {
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            val repository = createRepository(TextToSpeech.SUCCESS)

            assertTrue(textToSpeech === repository.engineOrNull())
            assertTrue(textToSpeech === repository.engineOrNull())
            assertEquals(1, factoryCallCount)

            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `engineOrNullは初期化失敗時にnullを返す`() =
        runTest {
            val repository = createRepository(TextToSpeech.ERROR)

            assertNull(repository.engineOrNull())

            verify(exactly = 1) { textToSpeech.shutdown() }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `engineOrNullは再試行指定なしでは初期化失敗後に再初期化しない`() =
        runTest {
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_NOT_SUPPORTED
            val repository = createRepository(TextToSpeech.SUCCESS)

            assertNull(repository.engineOrNull())
            assertNull(repository.engineOrNull())

            assertEquals(1, factoryCallCount)
            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.shutdown() }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `engineOrNullは再試行指定ありで初期化失敗後に再初期化して成功すればエンジンを返す`() =
        runTest {
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returnsMany
                listOf(TextToSpeech.LANG_NOT_SUPPORTED, TextToSpeech.LANG_AVAILABLE)
            every { textToSpeech.voice } returns voice
            every { voice.name } returns "new-default"
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            val repository = createRepository(TextToSpeech.SUCCESS)

            assertNull(repository.engineOrNull(retryIfUnavailable = true))
            assertNull(repository.defaultVoiceId)
            assertTrue(textToSpeech === repository.engineOrNull(retryIfUnavailable = true))
            assertTrue(textToSpeech === repository.engineOrNull(retryIfUnavailable = true))

            assertEquals("new-default", repository.defaultVoiceId)
            assertEquals(2, factoryCallCount)
            verify(exactly = 2) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.shutdown() }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { voice.name }
            confirmVerified(textToSpeech, voice)
        }

    @Test
    fun `速度は変更時だけ適用し範囲外は上下限に丸める`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.5f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(0.5f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(2.0f) } returns TextToSpeech.SUCCESS
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1")
            } answers { completeImmediately(arg(3)) }
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2")
            } answers { completeImmediately(arg(3)) }
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_3")
            } answers { completeImmediately(arg(3)) }
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_4")
            } answers { completeImmediately(arg(3)) }
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_5")
            } answers { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("試聴", options = SpeechOptions(speed = 1.5f))
            repository.speak("試聴", options = SpeechOptions(speed = 1.5f))
            repository.speak("試聴", options = SpeechOptions(speed = 0.1f))
            repository.speak("試聴", options = SpeechOptions(speed = 3.0f))
            repository.speak("試聴", options = SpeechOptions(speed = 2.0f))

            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.5f) }
            verify(exactly = 1) { textToSpeech.setSpeechRate(0.5f) }
            verify(exactly = 1) { textToSpeech.setSpeechRate(2.0f) }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1")
            }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2")
            }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_3")
            }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_4")
            }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_5")
            }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `速度の適用失敗後は同じ値でも再試行する`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.5f) } returns TextToSpeech.ERROR andThen TextToSpeech.SUCCESS
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1")
            } answers { completeImmediately(arg(3)) }
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2")
            } answers { completeImmediately(arg(3)) }
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_3")
            } answers { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("試聴", options = SpeechOptions(speed = 1.5f))
            repository.speak("試聴", options = SpeechOptions(speed = 1.5f))
            repository.speak("試聴", options = SpeechOptions(speed = 1.5f))

            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 2) { textToSpeech.setSpeechRate(1.5f) }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1")
            }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2")
            }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_3")
            }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `利用不可から再初期化したエンジンにも指定速度を適用する`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returnsMany
                listOf(TextToSpeech.LANG_NOT_SUPPORTED, TextToSpeech.LANG_AVAILABLE)
            every { textToSpeech.shutdown() } returns Unit
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.5f) } returns TextToSpeech.SUCCESS
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1")
            } answers { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("試聴", options = SpeechOptions(speed = 1.5f))
            verify(exactly = 0) { textToSpeech.setSpeechRate(1.5f) }
            assertNull(repository.unavailableReason())
            repository.speak("試聴", options = SpeechOptions(speed = 1.5f))

            assertEquals(2, factoryCallCount)
            verify(exactly = 2) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.shutdown() }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.5f) }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1")
            }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `高さは変更時だけ適用し範囲外は上下限に丸める`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.5f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(0.5f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(2.0f) } returns TextToSpeech.SUCCESS
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1")
            } answers { completeImmediately(arg(3)) }
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2")
            } answers { completeImmediately(arg(3)) }
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_3")
            } answers { completeImmediately(arg(3)) }
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_4")
            } answers { completeImmediately(arg(3)) }
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_5")
            } answers { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("試聴", options = SpeechOptions(pitch = 1.5f))
            repository.speak("試聴", options = SpeechOptions(pitch = 1.5f))
            repository.speak("試聴", options = SpeechOptions(pitch = 0.1f))
            repository.speak("試聴", options = SpeechOptions(pitch = 3.0f))
            repository.speak("試聴", options = SpeechOptions(pitch = 2.0f))

            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.setPitch(1.5f) }
            verify(exactly = 1) { textToSpeech.setPitch(0.5f) }
            verify(exactly = 1) { textToSpeech.setPitch(2.0f) }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1")
            }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2")
            }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_3")
            }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_4")
            }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_5")
            }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `高さの適用失敗後は同じ値でも再試行する`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.5f) } returns TextToSpeech.ERROR andThen TextToSpeech.SUCCESS
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1")
            } answers { completeImmediately(arg(3)) }
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2")
            } answers { completeImmediately(arg(3)) }
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_3")
            } answers { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("試聴", options = SpeechOptions(pitch = 1.5f))
            repository.speak("試聴", options = SpeechOptions(pitch = 1.5f))
            repository.speak("試聴", options = SpeechOptions(pitch = 1.5f))

            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 2) { textToSpeech.setPitch(1.5f) }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1")
            }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2")
            }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_3")
            }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `利用不可から再初期化したエンジンにも指定高さを適用する`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returnsMany
                listOf(TextToSpeech.LANG_NOT_SUPPORTED, TextToSpeech.LANG_AVAILABLE)
            every { textToSpeech.shutdown() } returns Unit
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.5f) } returns TextToSpeech.SUCCESS
            every {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1")
            } answers { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("試聴", options = SpeechOptions(pitch = 1.5f))
            verify(exactly = 0) { textToSpeech.setPitch(1.5f) }
            assertNull(repository.unavailableReason())
            repository.speak("試聴", options = SpeechOptions(pitch = 1.5f))

            assertEquals(2, factoryCallCount)
            verify(exactly = 2) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.shutdown() }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.setPitch(1.5f) }
            verify(exactly = 1) {
                textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1")
            }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `保存済み用途と明示用途を適用し同じ値は省略して変更時は再適用する`() =
        runTest {
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1") } answers
                { completeImmediately(arg(3)) }
            every { textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2") } answers
                { completeImmediately(arg(3)) }
            every { textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_3") } answers
                { completeImmediately(arg(3)) }
            every { textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_4") } answers
                { completeImmediately(arg(3)) }
            var storedUsage = AndroidAudioUsage.MEDIA
            val repository =
                AndroidTextToSpeechRepository(
                    factory(TextToSpeech.SUCCESS),
                    volumeParamsFactory = volumeParamsFactory,
                    audioUsageProvider = { storedUsage },
                    audioAttributesFactory = audioAttributesFactory,
                )

            repository.speak("試聴")
            repository.speak("試聴")
            repository.speak("試聴", options = SpeechOptions(audioUsage = AndroidAudioUsage.ALARM))
            storedUsage = AndroidAudioUsage.COMMUNICATION
            repository.speak("試聴")

            assertEquals(
                listOf(
                    AndroidAudioUsage.MEDIA,
                    AndroidAudioUsage.MEDIA,
                    AndroidAudioUsage.ALARM,
                    AndroidAudioUsage.COMMUNICATION,
                ),
                requestedAudioUsages,
            )
            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1") }
            verify(exactly = 1) { textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2") }
            verify(exactly = 1) { textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_3") }
            verify(exactly = 1) { textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_4") }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 3) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `用途適用失敗後は再試行する`() =
        runTest {
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setAudioAttributes(audioAttributes) } returnsMany
                listOf(TextToSpeech.ERROR, TextToSpeech.SUCCESS)
            every { textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1") } answers
                { completeImmediately(arg(3)) }
            every { textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2") } answers
                { completeImmediately(arg(3)) }
            val repository = createRepository(TextToSpeech.SUCCESS)

            repository.speak("試聴", options = SpeechOptions(audioUsage = AndroidAudioUsage.ALARM))
            repository.speak("試聴", options = SpeechOptions(audioUsage = AndroidAudioUsage.ALARM))

            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_1") }
            verify(exactly = 1) { textToSpeech.speak("試聴", TextToSpeech.QUEUE_FLUSH, params, "kodriver_tts_2") }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 2) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }

    @Test
    fun `用途の解決中にキャンセルされても再生中の発話を完了扱いにしない`() =
        runTest {
            every { textToSpeech.setAudioAttributes(audioAttributes) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setSpeechRate(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setPitch(1.0f) } returns TextToSpeech.SUCCESS
            every { textToSpeech.setLanguage(Locale.JAPANESE) } returns TextToSpeech.LANG_AVAILABLE
            every { textToSpeech.voice } returns null
            every { textToSpeech.setOnUtteranceProgressListener(capture(listenerSlot)) } returns TextToSpeech.SUCCESS
            every { textToSpeech.speak("再生中", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1") } returns
                TextToSpeech.SUCCESS
            val usageGate = CompletableDeferred<AndroidAudioUsage>()
            var resolveCount = 0
            val repository =
                AndroidTextToSpeechRepository(
                    factory(TextToSpeech.SUCCESS),
                    volumeParamsFactory = volumeParamsFactory,
                    audioUsageProvider = {
                        resolveCount++
                        if (resolveCount == 1) AndroidAudioUsage.MEDIA else usageGate.await()
                    },
                    audioAttributesFactory = audioAttributesFactory,
                )

            val playing = launch { repository.speak("再生中", queue = true) }
            runCurrent()
            val interrupting = launch { repository.speak("割り込み", queue = false) }
            runCurrent()
            interrupting.cancel()
            interrupting.join()
            runCurrent()

            assertTrue(interrupting.isCancelled)
            assertTrue(playing.isActive)
            listenerSlot.captured.onDone("kodriver_tts_1")
            playing.join()
            assertTrue(playing.isCompleted)
            verify(exactly = 1) { textToSpeech.setLanguage(Locale.JAPANESE) }
            verify(exactly = 1) { textToSpeech.voice }
            verify(exactly = 1) { textToSpeech.setOnUtteranceProgressListener(listenerSlot.captured) }
            verify(exactly = 1) { textToSpeech.speak("再生中", TextToSpeech.QUEUE_ADD, params, "kodriver_tts_1") }
            verify(exactly = 1) { textToSpeech.setSpeechRate(1.0f) }
            verify(exactly = 1) { textToSpeech.setPitch(1.0f) }
            verify(exactly = 1) { textToSpeech.setAudioAttributes(audioAttributes) }
            confirmVerified(textToSpeech)
        }
}
