package kurou.kodriver.feature.iracingwindowsnarrator

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kurou.kodriver.core.narrator.SoundPlayer
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsEngineWarningPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFfbClippingPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagReadoutTextPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsIncidentPointPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsMyBestLapPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsPitLimiterPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelLapsPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachReadoutTextPreferencesRepository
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
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class IracingWindowsNarratorModuleTest {
    @Test
    fun `iRacingの名前付き依存を解決できる`() {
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
                    iracingWindowsNarratorModule,
                    module {
                        single { volume }
                        single<SpeechPlaybackStateRepository> { playbackState }
                        single<SoundPlayer>(named(Simulator.IracingWindows.id)) { soundPlayer }
                        single { startSound }
                        single { startSoundEnabled }
                        single { manualStartSound }
                        single<TextToSpeechRepository> { mockk() }
                        single<VoicePreferencesRepository> { mockk() }
                        single<VoiceSpeedPreferencesRepository> { mockk() }
                        single<VoicePitchPreferencesRepository> { mockk() }
                        single<IracingWindowsEngineWarningPreferencesRepository> { mockk() }
                        single<IracingWindowsFfbClippingPreferencesRepository> { mockk() }
                        single<IracingWindowsFlagReadoutTextPreferencesRepository> { mockk() }
                        single<IracingWindowsIncidentPointPreferencesRepository> { mockk() }
                        single<IracingWindowsMyBestLapPreferencesRepository> { mockk() }
                        single<IracingWindowsRemainingFuelPreferencesRepository> { mockk() }
                        single<IracingWindowsStatusRepository> { mockk() }
                        single<IracingWindowsPitLimiterPreferencesRepository> { mockk() }
                        single<IracingWindowsRemainingFuelLapsPreferencesRepository> { mockk() }
                        single<IracingWindowsVehicleApproachReadoutTextPreferencesRepository> { mockk() }
                    },
                )
            }
        try {
            val iracing = named(Simulator.IracingWindows.id)
            val engine = application.koin.get<TextToSpeechEngine>(iracing)
            // 開始音は非同期に読み込まれるため、再生状態が通知されるまで試聴を繰り返す。
            var attempts = 0
            while (playbackState.updates.size < 2 && attempts++ < 100) {
                engine.previewStartSound(ReadoutStartSoundType.FORMULA_RADIO)
                Thread.sleep(50)
            }
            assertEquals(
                listOf(Simulator.IracingWindows.id to true, Simulator.IracingWindows.id to false),
                playbackState.updates.take(2),
            )
            assertNotNull(application.koin.get<PlayStartSoundForKeyUseCase>(iracing))
            assertNotNull(application.koin.get<SpeakTextUseCase>(iracing))
            assertNotNull(application.koin.get<CheckTextToSpeechAvailableUseCase>(iracing))
            assertNotNull(application.koin.get<IracingWindowsReadoutTextSpeaker>())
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
