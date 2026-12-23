package kurou.kodriver.feature.iracingwindowsnarrator

import kurou.kodriver.core.narrator.ELECTRONIC_NOISE_START_SOUND_PATH
import kurou.kodriver.core.narrator.FORMULA_RADIO_START_SOUND_PATH
import kurou.kodriver.core.narrator.NarratorEngine
import kurou.kodriver.core.narrator.WavResources
import kurou.kodriver.core.narrator.platformSoundModule
import kurou.kodriver.core.narrator.readStartSoundBytes
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutStartSoundEnabledUseCase
import kurou.kodriver.domain.model.ReadoutStartSoundType
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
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
 * iRacing 向けの読み上げ判定とアナウンス制御の Koin モジュール。
 *
 * 現時点では読み上げ判定を持たず、`named(Simulator.IracingWindows.id)` の音声再生系
 * （TextToSpeechEngine・PlayStartSoundForKeyUseCase・SpeakTextUseCase・CheckTextToSpeechAvailableUseCase）だけを提供する。
 * これがないと、開始音設定の試聴や手動読み上げセット詳細の依存解決が実行時に失敗する。
 * 消費: :core:data / :core:text-to-speech-data の Repository。
 */
public val iracingWindowsNarratorModule: org.koin.core.module.Module =
    module {
        val iracing = named(Simulator.IracingWindows.id)
        includes(platformSoundModule(iracing))
        single<TextToSpeechEngine>(iracing) {
            val reportSpeechPlaybackActive = ReportSpeechPlaybackActiveUseCase(get())
            IracingWindowsNarratorEngine(
                NarratorEngine(
                    soundPlayer = get(iracing),
                    resources =
                        WavResources(
                            startSoundTypeToFile =
                                mapOf(
                                    ReadoutStartSoundType.FORMULA_RADIO to FORMULA_RADIO_START_SOUND_PATH,
                                    ReadoutStartSoundType.ELECTRONIC_NOISE to ELECTRONIC_NOISE_START_SOUND_PATH,
                                ),
                            startSoundResourceLoader = ::readStartSoundBytes,
                        ),
                    // 本文の読み上げは後続の PR で実装する。それまでは開始音だけを扱う。
                    customSpeak = { _, _ -> },
                    eventToKey = { it.readoutItemKey },
                    defaultStartSoundType = ReadoutStartSoundType.FORMULA_RADIO,
                    volumeFlow = ObserveSoundVolumeUseCase(get())(),
                    startSoundTypeFlow = ObserveReadoutStartSoundTypeUseCase(get())(),
                    startSoundEnabledStatesFlow = ObserveReadoutStartSoundEnabledStatesUseCase(get())(),
                    manualStartSoundEnabledFlow = ObserveManualReadoutStartSoundEnabledUseCase(get())(),
                    onPlaybackActiveChanged = { active ->
                        reportSpeechPlaybackActive(Simulator.IracingWindows.id, active)
                    },
                ),
            )
        }
        factory(iracing) { PlayStartSoundForKeyUseCase(get(iracing)) }
        factory(iracing) { CheckTextToSpeechAvailableUseCase(get()) }
        factory(iracing) {
            SpeakTextUseCase(
                get(),
                ObserveVoiceUseCase(get()),
                ObserveVoiceSpeedUseCase(get()),
                ObserveVoicePitchUseCase(get()),
            )
        }
    }
