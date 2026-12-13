package kurou.kodriver.feature.acrwindowsnarrator

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kurou.kodriver.core.narrator.SoundPlayer
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressureReadoutTextPreferencesRepository
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutStartSoundEnabledPreferencesRepository
import kurou.kodriver.domain.model.ReadoutStartSoundType
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.repository.ReadoutStartSoundEnabledPreferencesRepository
import kurou.kodriver.domain.repository.ReadoutStartSoundPreferencesRepository
import kurou.kodriver.domain.repository.SoundVolumePreferencesRepository
import kurou.kodriver.domain.repository.SpeechPlaybackStateRepository
import kurou.kodriver.domain.repository.TextToSpeechRepository
import kurou.kodriver.domain.repository.VoicePitchPreferencesRepository
import kurou.kodriver.domain.repository.VoicePreferencesRepository
import kurou.kodriver.domain.repository.VoiceSpeedPreferencesRepository
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class AcrWindowsNarratorModuleTest {
    @Test
    fun `ACRの名前付き依存を解決できる`() {
        val volume: SoundVolumePreferencesRepository = mockk()
        val startSound: ReadoutStartSoundPreferencesRepository = mockk()
        val startSoundEnabled: ReadoutStartSoundEnabledPreferencesRepository = mockk()
        val manualStartSound: ManualReadoutStartSoundEnabledPreferencesRepository = mockk()
        every { manualStartSound.observeManualReadoutStartSoundEnabled() } returns flowOf(false)
        every { volume.volume() } returns flowOf(100)
        every { startSound.observeType() } returns flowOf(ReadoutStartSoundType.FORMULA_RADIO)
        every { startSoundEnabled.observeStartSoundEnabledStates() } returns flowOf(emptyMap())
        val playbackState = RecordingSpeechPlaybackStateRepository()
        val soundPlayer =
            object : SoundPlayer {
                override suspend fun play(
                    bytes: ByteArray,
                    volume: Int,
                ) = Unit
            }
        val application =
            koinApplication {
                modules(
                    acrWindowsNarratorModule,
                    module {
                        single { volume }
                        single<SpeechPlaybackStateRepository> { playbackState }
                        single<SoundPlayer>(named(Simulator.AcrWindows.id)) { soundPlayer }
                        single { startSound }
                        single { startSoundEnabled }
                        single { manualStartSound }
                        single<TextToSpeechRepository> { mockk() }
                        single<AcrWindowsBrakeTemperaturePreferencesRepository> { mockk() }
                        single<AcrWindowsTyrePressureReadoutTextPreferencesRepository> { mockk() }
                        single<AcrWindowsRemainingDistancePreferencesRepository> { mockk() }
                        single<VoicePreferencesRepository> { mockk() }
                        single<VoiceSpeedPreferencesRepository> { mockk() }
                        single<VoicePitchPreferencesRepository> { mockk() }
                    },
                )
            }
        try {
            val acr = named(Simulator.AcrWindows.id)
            val engine = application.koin.get<TextToSpeechEngine>(acr)
            // 開始音は非同期に読み込まれるため、再生状態が通知されるまで試聴を繰り返す。
            var attempts = 0
            while (playbackState.updates.size < 2 && attempts++ < 100) {
                engine.previewStartSound(ReadoutStartSoundType.FORMULA_RADIO)
                Thread.sleep(50)
            }
            assertEquals(
                listOf(Simulator.AcrWindows.id to true, Simulator.AcrWindows.id to false),
                playbackState.updates.take(2),
            )
            assertNotNull(application.koin.get<PlayStartSoundForKeyUseCase>(acr))
            assertNotNull(application.koin.get<SpeakTextUseCase>(acr))
            verify(exactly = 1) { volume.volume() }
            verify(exactly = 1) { startSound.observeType() }
            verify(exactly = 1) { startSoundEnabled.observeStartSoundEnabledStates() }
            verify(exactly = 1) { manualStartSound.observeManualReadoutStartSoundEnabled() }
            confirmVerified(volume, startSound, startSoundEnabled, manualStartSound)
        } finally {
            application.close()
        }
    }
}

private class RecordingSpeechPlaybackStateRepository : SpeechPlaybackStateRepository {
    val updates = CopyOnWriteArrayList<Pair<String, Boolean>>()
    override val isActive = MutableStateFlow(false)

    override fun update(
        sourceId: String,
        active: Boolean,
    ) {
        updates += sourceId to active
    }
}
