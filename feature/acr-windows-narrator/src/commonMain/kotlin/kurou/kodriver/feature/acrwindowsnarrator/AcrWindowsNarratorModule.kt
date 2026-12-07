package kurou.kodriver.feature.acrwindowsnarrator

import kurou.kodriver.core.narrator.ELECTRONIC_NOISE_START_SOUND_PATH
import kurou.kodriver.core.narrator.FORMULA_RADIO_START_SOUND_PATH
import kurou.kodriver.core.narrator.NarratorEngine
import kurou.kodriver.core.narrator.WavResources
import kurou.kodriver.core.narrator.platformSoundModule
import kurou.kodriver.core.narrator.readStartSoundBytes
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.model.ReadoutStartSoundType
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.ObserveReadoutStartSoundEnabledStatesUseCase
import kurou.kodriver.domain.usecase.ObserveReadoutStartSoundTypeUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.ObserveVoicePitchUseCase
import kurou.kodriver.domain.usecase.ObserveVoiceSpeedUseCase
import kurou.kodriver.domain.usecase.ObserveVoiceUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.ReportSpeechPlaybackActiveUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * ACR 向けの読み上げ依存。読み上げ判定は未実装で、設定画面の試聴に使う開始音と TTS だけを登録する
 * （`named(simulatorId)` で解決する画面が、ACR 選択中に解決に失敗しないようにする）。
 */
public val acrWindowsNarratorModule: org.koin.core.module.Module =
    module {
        val acr = named(Simulator.AcrWindows.id)
        includes(platformSoundModule(acr))
        single<TextToSpeechEngine>(acr) {
            val reportSpeechPlaybackActive = ReportSpeechPlaybackActiveUseCase(get())
            AcrWindowsNarratorEngine(
                NarratorEngine(
                    soundPlayer = get(acr),
                    resources =
                        WavResources(
                            startSoundTypeToFile =
                                mapOf(
                                    ReadoutStartSoundType.FORMULA_RADIO to FORMULA_RADIO_START_SOUND_PATH,
                                    ReadoutStartSoundType.ELECTRONIC_NOISE to ELECTRONIC_NOISE_START_SOUND_PATH,
                                ),
                            startSoundResourceLoader = ::readStartSoundBytes,
                        ),
                    // 読み上げ対象のイベントがまだないため、本文は読み上げない。
                    customSpeak = { _, _ -> },
                    eventToKey = { it.readoutItemKey },
                    defaultStartSoundType = ReadoutStartSoundType.FORMULA_RADIO,
                    volumeFlow = ObserveSoundVolumeUseCase(get())(),
                    startSoundTypeFlow = ObserveReadoutStartSoundTypeUseCase(get())(),
                    startSoundEnabledStatesFlow = ObserveReadoutStartSoundEnabledStatesUseCase(get())(),
                    onPlaybackActiveChanged = { active -> reportSpeechPlaybackActive(Simulator.AcrWindows.id, active) },
                ),
            )
        }
        factory(acr) { PlayStartSoundForKeyUseCase(get(acr)) }
        factory(acr) {
            SpeakTextUseCase(
                get(),
                ObserveVoiceUseCase(get()),
                ObserveVoiceSpeedUseCase(get()),
                ObserveVoicePitchUseCase(get()),
            )
        }
    }
