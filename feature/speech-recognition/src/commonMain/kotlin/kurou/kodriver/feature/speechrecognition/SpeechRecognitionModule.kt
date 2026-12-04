package kurou.kodriver.feature.speechrecognition

import kurou.kodriver.domain.manualreadout.usecase.RequestManualReadoutItemUseCase
import kurou.kodriver.domain.microphone.repository.AudioInputDeviceRepository
import kurou.kodriver.domain.microphone.repository.SelectedAudioInputDevicePreferencesRepository
import kurou.kodriver.domain.microphone.usecase.CheckRecordAudioPermissionGrantedUseCase
import kurou.kodriver.domain.microphone.usecase.GetAudioInputDevicesUseCase
import kurou.kodriver.domain.microphone.usecase.ObserveMicrophoneCutQuietSoundInCommandUseCase
import kurou.kodriver.domain.microphone.usecase.ObserveMicrophoneCutQuietSoundLevelUseCase
import kurou.kodriver.domain.microphone.usecase.ObserveSelectedAudioInputDeviceNameUseCase
import kurou.kodriver.domain.microphone.usecase.SaveSelectedAudioInputDeviceNameUseCase
import kurou.kodriver.domain.speechrecognition.usecase.ObserveSpeechRecognitionUseCase
import kurou.kodriver.domain.speechrecognition.usecase.ObserveWakeWordHotkeyPressesUseCase
import kurou.kodriver.domain.speechrecognition.usecase.PlaySpeechRecognitionChimeUseCase
import kurou.kodriver.domain.speechrecognition.usecase.ReportSpeechRecognitionEnabledUseCase
import kurou.kodriver.domain.speechrecognition.usecase.ReportSpeechRecognitionTranscriptUseCase
import kurou.kodriver.domain.speechrecognition.usecase.SetSpeechRecognitionModeUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kurou.kodriver.domain.usecase.ObserveSpeechPlaybackActiveUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * 音声認識（speech-recognition feature）の Koin モジュール。
 *
 * 提供: SpeechRecognitionViewModel と、それが使うドメイン UseCase・AudioInputDeviceSelector。
 * 消費（get で解決）: :core:data の各 Repository。入力デバイス関連の Repository
 *   （AudioInputDeviceRepository・SelectedAudioInputDevicePreferencesRepository）は、
 *   登録していない Android では getOrNull で null になる。
 */
public val speechRecognitionModule: Module =
    module {
        viewModel {
            // 入力デバイスを選べるのはデスクトップだけ。デバイス関連の Repository を登録していない Android では null にする
            val deviceRepository = getOrNull<AudioInputDeviceRepository>()
            val selectedDeviceRepository = getOrNull<SelectedAudioInputDevicePreferencesRepository>()
            SpeechRecognitionViewModel(
                observeSpeechRecognition = ObserveSpeechRecognitionUseCase(get()),
                checkRecordAudioPermissionGranted = CheckRecordAudioPermissionGrantedUseCase(get()),
                requestManualReadoutItem = RequestManualReadoutItemUseCase(get()),
                setSpeechRecognitionMode = SetSpeechRecognitionModeUseCase(get()),
                observeSpeechPlaybackActive = ObserveSpeechPlaybackActiveUseCase(get()),
                observeSelectedSimulator = ObserveSelectedSimulatorUseCase(get()),
                playChime = PlaySpeechRecognitionChimeUseCase(get()),
                reportSpeechRecognitionTranscript = ReportSpeechRecognitionTranscriptUseCase(get()),
                observeMicrophoneCutQuietSoundLevel = ObserveMicrophoneCutQuietSoundLevelUseCase(get()),
                observeMicrophoneCutQuietSoundInCommand = ObserveMicrophoneCutQuietSoundInCommandUseCase(get()),
                observeWakeWordHotkeyPresses = ObserveWakeWordHotkeyPressesUseCase(get()),
                reportSpeechRecognitionEnabled = ReportSpeechRecognitionEnabledUseCase(get()),
                audioInputDeviceSelector =
                    if (deviceRepository != null && selectedDeviceRepository != null) {
                        AudioInputDeviceSelector(
                            getAudioInputDevices = GetAudioInputDevicesUseCase(deviceRepository),
                            observeSelectedAudioInputDeviceName =
                                ObserveSelectedAudioInputDeviceNameUseCase(selectedDeviceRepository),
                            saveSelectedAudioInputDeviceName =
                                SaveSelectedAudioInputDeviceNameUseCase(selectedDeviceRepository),
                        )
                    } else {
                        null
                    },
            )
        }
    }
