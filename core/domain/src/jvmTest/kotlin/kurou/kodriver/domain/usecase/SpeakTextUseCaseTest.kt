package kurou.kodriver.domain.usecase

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.AndroidAudioUsage
import kurou.kodriver.domain.model.SpeechOptions
import kurou.kodriver.domain.model.VOICE_ID_UNSPECIFIED
import kurou.kodriver.domain.repository.TextToSpeechRepository
import kotlin.test.Test

class SpeakTextUseCaseTest {
    private val repository: TextToSpeechRepository = mockk()
    private val observeVoice: ObserveVoiceUseCase = mockk()
    private val observeVoiceSpeed: ObserveVoiceSpeedUseCase = mockk()
    private val observeVoicePitch: ObserveVoicePitchUseCase = mockk()

    @Test
    fun `明示した音声でも保存済み速度と高さをRepositoryへ渡す`() =
        runTest {
            every { observeVoiceSpeed() } returns flowOf(1.5f)
            every { observeVoicePitch() } returns flowOf(0.75f)
            coEvery { repository.speak("試聴", false, SpeechOptions(42, "voice-b", 1.5f, 0.75f, null)) } returns Unit
            coEvery {
                repository.speak(
                    "試聴",
                    false,
                    SpeechOptions(42, VOICE_ID_UNSPECIFIED, 1.5f, 0.75f, AndroidAudioUsage.ALARM),
                )
            } returns
                Unit

            val speakText = SpeakTextUseCase(repository, observeVoice, observeVoiceSpeed, observeVoicePitch)
            speakText("試聴", volume = 42, voiceId = "voice-b")
            speakText("試聴", volume = 42, voiceId = VOICE_ID_UNSPECIFIED, audioUsage = AndroidAudioUsage.ALARM)

            verify(exactly = 0) { observeVoice() }
            coVerify(exactly = 1) { repository.speak("試聴", false, SpeechOptions(42, "voice-b", 1.5f, 0.75f, null)) }
            coVerify(
                exactly = 1,
            ) {
                repository.speak(
                    "試聴",
                    false,
                    SpeechOptions(42, VOICE_ID_UNSPECIFIED, 1.5f, 0.75f, AndroidAudioUsage.ALARM),
                )
            }
            verify(exactly = 2) { observeVoiceSpeed() }
            verify(exactly = 2) { observeVoicePitch() }
            confirmVerified(repository, observeVoice, observeVoiceSpeed, observeVoicePitch)
        }

    @Test
    fun `保存済み音声とテキストとqueueと音量と保存済み速度と高さをRepositoryへ渡す`() =
        runTest {
            every { observeVoiceSpeed() } returns flowOf(1.5f)
            every { observeVoicePitch() } returns flowOf(0.75f)
            every { observeVoice() } returns flowOf("voice-a")
            coEvery { repository.speak("ベストラップ", true, SpeechOptions(30, "voice-a", 1.5f, 0.75f, null)) } returns Unit

            SpeakTextUseCase(repository, observeVoice, observeVoiceSpeed, observeVoicePitch)(
                "ベストラップ",
                queue = true,
                volume = 30,
            )

            verify(exactly = 1) { observeVoice() }
            coVerify(exactly = 1) { repository.speak("ベストラップ", true, SpeechOptions(30, "voice-a", 1.5f, 0.75f, null)) }
            verify(exactly = 1) { observeVoiceSpeed() }
            verify(exactly = 1) { observeVoicePitch() }
            confirmVerified(repository, observeVoice, observeVoiceSpeed, observeVoicePitch)
        }

    @Test
    fun `音声未指定の場合も既定の引数と音声IDをRepositoryへ渡す`() =
        runTest {
            every { observeVoiceSpeed() } returns flowOf(1.0f)
            every { observeVoicePitch() } returns flowOf(1.0f)
            every { observeVoice() } returns flowOf(VOICE_ID_UNSPECIFIED)
            coEvery {
                repository.speak(
                    "ベストラップ",
                    false,
                    SpeechOptions(100, VOICE_ID_UNSPECIFIED, 1.0f, 1.0f, null),
                )
            } returns
                Unit

            SpeakTextUseCase(repository, observeVoice, observeVoiceSpeed, observeVoicePitch)("ベストラップ")

            verify(exactly = 1) { observeVoice() }
            coVerify(
                exactly = 1,
            ) { repository.speak("ベストラップ", false, SpeechOptions(100, VOICE_ID_UNSPECIFIED, 1.0f, 1.0f, null)) }
            verify(exactly = 1) { observeVoiceSpeed() }
            verify(exactly = 1) { observeVoicePitch() }
            confirmVerified(repository, observeVoice, observeVoiceSpeed, observeVoicePitch)
        }

    @Test
    fun `空文字と空白のみのテキストは音声と速度と高さ設定を取得せず読み上げない`() =
        runTest {
            val speakText = SpeakTextUseCase(repository, observeVoice, observeVoiceSpeed, observeVoicePitch)
            speakText("")
            speakText("  ")

            verify(exactly = 0) { observeVoice() }
            coVerify(
                exactly = 0,
            ) { repository.speak("", false, SpeechOptions(100, VOICE_ID_UNSPECIFIED, 1.0f, 1.0f, null)) }
            coVerify(
                exactly = 0,
            ) { repository.speak("  ", false, SpeechOptions(100, VOICE_ID_UNSPECIFIED, 1.0f, 1.0f, null)) }
            verify(exactly = 0) { observeVoiceSpeed() }
            verify(exactly = 0) { observeVoicePitch() }
            confirmVerified(repository, observeVoice, observeVoiceSpeed, observeVoicePitch)
        }

    @Test
    fun `摂氏記号は必ずどと読めるテキストに置き換えてRepositoryへ渡す`() =
        runTest {
            every { observeVoiceSpeed() } returns flowOf(1.0f)
            every { observeVoicePitch() } returns flowOf(1.0f)
            every { observeVoice() } returns flowOf(VOICE_ID_UNSPECIFIED)
            coEvery {
                repository.speak(
                    "タイヤ温度は100ど、ブレーキ温度は800ど",
                    false,
                    SpeechOptions(100, VOICE_ID_UNSPECIFIED, 1.0f, 1.0f, null),
                )
            } returns Unit

            SpeakTextUseCase(repository, observeVoice, observeVoiceSpeed, observeVoicePitch)(
                "タイヤ温度は100\u2103、ブレーキ温度は800\u2103",
            )

            verify(exactly = 1) { observeVoice() }
            coVerify(exactly = 1) {
                repository.speak(
                    "タイヤ温度は100ど、ブレーキ温度は800ど",
                    false,
                    SpeechOptions(100, VOICE_ID_UNSPECIFIED, 1.0f, 1.0f, null),
                )
            }
            verify(exactly = 1) { observeVoiceSpeed() }
            verify(exactly = 1) { observeVoicePitch() }
            confirmVerified(repository, observeVoice, observeVoiceSpeed, observeVoicePitch)
        }
}
