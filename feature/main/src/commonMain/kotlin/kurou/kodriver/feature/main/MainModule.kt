package kurou.kodriver.feature.main

import kurou.kodriver.domain.acewindows.usecase.CheckAceWindowsConnectionUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsStatusUseCase
import kurou.kodriver.domain.gt7ps5.usecase.CheckGt7Ps5ConnectionUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5UseCase
import kurou.kodriver.domain.lmuwindows.usecase.CheckLmuWindowsConnectionUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsUseCase
import kurou.kodriver.domain.manualreadout.usecase.RequestManualReadoutItemUseCase
import kurou.kodriver.domain.microphone.repository.AudioInputDeviceRepository
import kurou.kodriver.domain.microphone.repository.SelectedAudioInputDevicePreferencesRepository
import kurou.kodriver.domain.microphone.usecase.CheckRecordAudioPermissionGrantedUseCase
import kurou.kodriver.domain.microphone.usecase.GetAudioInputDevicesUseCase
import kurou.kodriver.domain.microphone.usecase.ObserveMicrophoneCutQuietSoundInCommandUseCase
import kurou.kodriver.domain.microphone.usecase.ObserveMicrophoneCutQuietSoundLevelUseCase
import kurou.kodriver.domain.microphone.usecase.ObserveSelectedAudioInputDeviceNameUseCase
import kurou.kodriver.domain.microphone.usecase.SaveSelectedAudioInputDeviceNameUseCase
import kurou.kodriver.domain.serverconnection.usecase.CheckAccessLocalNetworkPermissionGrantedUseCase
import kurou.kodriver.domain.speechrecognition.usecase.ObserveSpeechRecognitionUseCase
import kurou.kodriver.domain.speechrecognition.usecase.ObserveWakeWordHotkeyPressesUseCase
import kurou.kodriver.domain.speechrecognition.usecase.PlaySpeechRecognitionChimeUseCase
import kurou.kodriver.domain.speechrecognition.usecase.ReportSpeechRecognitionEnabledUseCase
import kurou.kodriver.domain.speechrecognition.usecase.ReportSpeechRecognitionTranscriptUseCase
import kurou.kodriver.domain.speechrecognition.usecase.SetSpeechRecognitionModeUseCase
import kurou.kodriver.domain.usecase.CheckAppUpdateAvailableUseCase
import kurou.kodriver.domain.usecase.CheckHapticFeedbackAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveDeviceVolumeUseCase
import kurou.kodriver.domain.usecase.ObserveDynamicColorEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveEffectiveKeepScreenOnUseCase
import kurou.kodriver.domain.usecase.ObserveHapticFeedbackEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveKeepScreenOnEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveLowVolumeWarningUseCase
import kurou.kodriver.domain.usecase.ObserveMainWindowBoundsUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kurou.kodriver.domain.usecase.ObserveSilentOutputCauseUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.ObserveSpeechPlaybackActiveUseCase
import kurou.kodriver.domain.usecase.ObserveTelemetryReceivingUseCase
import kurou.kodriver.domain.usecase.SaveDynamicColorEnabledUseCase
import kurou.kodriver.domain.usecase.SaveHapticFeedbackEnabledUseCase
import kurou.kodriver.domain.usecase.SaveKeepScreenOnEnabledUseCase
import kurou.kodriver.domain.usecase.SaveMainWindowBoundsUseCase
import kurou.kodriver.domain.usecase.SaveSelectedSimulatorUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * アプリのメイン画面（main feature）の Koin モジュール。
 *
 * 提供: AppScreenViewModel・ConnectionBannerViewModel（接続確認 UseCase を含む）・LowVolumeWarningViewModel・SpeechRecognitionViewModel と、それらが使うドメイン UseCase。加えて、rememberMainWindowBounds / rememberMainWindowBoundsSaver が使う ObserveMainWindowBoundsUseCase・SaveMainWindowBoundsUseCase。
 * 消費（get で解決）: AppUpdateRepository・KeepScreenOnEnabledRepository・
 *   SimulatorPreferencesRepository（:core:data で登録）。アプリバージョンはビルド生成値を直接渡す。
 * プラットフォーム別の登録は [mainPlatformModule]（expect/actual）に分離している。
 */
public val mainModule: Module =
    module {
        // ViewModel
        viewModel { AppScreenViewModel(get(), currentAppVersion(), get(), get()) }
        viewModelOf(::ConnectionBannerViewModel)
        viewModelOf(::LowVolumeWarningViewModel)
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

        // ドメイン UseCase（:core:domain。get() は :core:data の Repository を解決）
        factory { CheckAppUpdateAvailableUseCase(get()) }
        factory { ObserveKeepScreenOnEnabledUseCase(get()) }
        factory { SaveKeepScreenOnEnabledUseCase(get()) }
        factory { ObserveDynamicColorEnabledUseCase(get()) }
        factory { SaveDynamicColorEnabledUseCase(get()) }
        factory { ObserveHapticFeedbackEnabledUseCase(get()) }
        factory { SaveHapticFeedbackEnabledUseCase(get()) }
        factory { CheckHapticFeedbackAvailableUseCase(get()) }
        factory { CheckAccessLocalNetworkPermissionGrantedUseCase(get()) }
        factory { ObserveSelectedSimulatorUseCase(get()) }
        factory { SaveSelectedSimulatorUseCase(get()) }
        // 接続状況バナー（ConnectionBannerViewModel・各 BannerConnectionChecker）が使う接続確認 UseCase
        factory { CheckLmuWindowsConnectionUseCase(get()) }
        factory { CheckAceWindowsConnectionUseCase(get()) }
        factory { CheckGt7Ps5ConnectionUseCase(get()) }
        factory { ObserveLmuWindowsUseCase(get()) }
        factory { ObserveGt7Ps5UseCase(get()) }
        factory { ObserveAceWindowsStatusUseCase(get()) }
        factory { ObserveDeviceVolumeUseCase(get()) }
        factory { ObserveSoundVolumeUseCase(get()) }
        factory { ObserveSilentOutputCauseUseCase(get()) }
        factory { ObserveLowVolumeWarningUseCase(get(), get(), get(), get()) }
        factory {
            val observeLmuWindows: ObserveLmuWindowsUseCase = get()
            val observeGt7Ps5: ObserveGt7Ps5UseCase = get()
            val observeAceWindowsStatus: ObserveAceWindowsStatusUseCase = get()
            ObserveTelemetryReceivingUseCase(get()) { simulator ->
                selectTelemetryStream(simulator, observeLmuWindows, observeGt7Ps5, observeAceWindowsStatus)
            }
        }
        factory { ObserveEffectiveKeepScreenOnUseCase(get(), get()) }
        factory { AppScreenSettingsUseCases(get(), get(), get(), get(), get()) }
        // デスクトップのメインウィンドウの位置・サイズ復元（rememberMainWindowBounds / rememberMainWindowBoundsSaver が使う）
        factory { ObserveMainWindowBoundsUseCase(get()) }
        factory { SaveMainWindowBoundsUseCase(get()) }
    }

public expect val mainPlatformModule: Module
