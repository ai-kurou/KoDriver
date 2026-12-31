package kurou.kodriver.feature.lmuwindowsautoreadout.flagdetail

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
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.ObserveVoicePitchUseCase
import kurou.kodriver.domain.usecase.ObserveVoiceSpeedUseCase
import kurou.kodriver.domain.usecase.ObserveVoiceUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * フラッグアナウンス詳細設定（lmu-windows-auto-readout-flag-detail feature）の Koin モジュール。
 *
 * 提供: LmuWindowsAutoReadoutFlagDetailViewModel と、それが使うドメイン UseCase。
 * 音声・速度・高さ設定監視用の ObserveVoiceUseCase・ObserveVoiceSpeedUseCase・ObserveVoicePitchUseCase を提供し、
 * VoicePreferencesRepository・VoiceSpeedPreferencesRepository・VoicePitchPreferencesRepository（:core:data）を消費する。
 * 消費（get で解決）: LmuWindowsFlagPreferencesRepository・
 *   LmuWindowsFlagReadoutTextPreferencesRepository・TextToSpeechRepository（:core:data /
 *   :core:text-to-speech-data）、試聴用の named(Simulator.LmuWindows.id) の
 *   PlayStartSoundForKeyUseCase（いずれも :feature:lmu-windows-narrator で登録）。
 */
public val lmuWindowsAutoReadoutFlagDetailModule: Module =
    module {
        // ViewModel（get(named(Simulator.LmuWindows.id)) は narrator モジュールの
        // PlayStartSoundForKeyUseCase を解決）
        viewModel {
            LmuWindowsAutoReadoutFlagDetailViewModel(
                get(),
                get(),
                get(named(Simulator.LmuWindows.id)),
                get(),
                get(),
            )
        }

        factory { ObserveVoiceUseCase(get()) }
        factory { ObserveVoiceSpeedUseCase(get()) }
        factory { ObserveVoicePitchUseCase(get()) }
        factory { FlagSettingsUseCases(get(), get(), get()) }
        factory { FlagReadoutTextUseCases(get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }

        // ドメイン UseCase（:core:domain。get() は :core:data の Preferences Repository を解決）
        factory { ObserveLmuWindowsFlagEnabledStatesUseCase(get()) }
        factory { SaveLmuWindowsFlagEnabledStateUseCase(get()) }
        factory { ObserveLmuWindowsSectorYellowFlagReadoutTextUseCase(get()) }
        factory { SaveLmuWindowsSectorYellowFlagReadoutTextUseCase(get()) }
        factory { ObserveLmuWindowsBlueFlagReadoutTextUseCase(get()) }
        factory { SaveLmuWindowsBlueFlagReadoutTextUseCase(get()) }
        factory { ObserveLmuWindowsFullCourseYellowFlagReadoutTextUseCase(get()) }
        factory { SaveLmuWindowsFullCourseYellowFlagReadoutTextUseCase(get()) }
        factory { ObserveLmuWindowsRedFlagReadoutTextUseCase(get()) }
        factory { SaveLmuWindowsRedFlagReadoutTextUseCase(get()) }
        factory { ObserveLmuWindowsCheckeredFlagReadoutTextUseCase(get()) }
        factory { SaveLmuWindowsCheckeredFlagReadoutTextUseCase(get()) }
        factory { ObserveSoundVolumeUseCase(get()) }
        factory { SpeakTextUseCase(get(), get(), get(), get()) }
        factory { CheckTextToSpeechAvailableUseCase(get()) }
    }
