package kurou.kodriver.feature.otherlist

import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutSettingsResetter
import kurou.kodriver.domain.autoreadout.usecase.ResetAutoReadoutSettingsUseCase
import kurou.kodriver.domain.gt7ps5.repository.Gt7Ps5UdpPortPreferencesRepository
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5UdpPortUseCase
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutSettingsResetter
import kurou.kodriver.domain.manualreadout.usecase.ResetManualReadoutSettingsUseCase
import kurou.kodriver.domain.microphone.model.MICROPHONE_CUT_QUIET_SOUND_LEVEL_DEFAULT
import kurou.kodriver.domain.microphone.repository.MicrophoneCutQuietSoundPreferencesRepository
import kurou.kodriver.domain.microphone.repository.RecordAudioPermissionRepository
import kurou.kodriver.domain.microphone.usecase.CheckRecordAudioPermissionGrantedUseCase
import kurou.kodriver.domain.microphone.usecase.ObserveMicrophoneCutQuietSoundLevelUseCase
import kurou.kodriver.domain.model.ANDROID_AUDIO_USAGE_DEFAULT
import kurou.kodriver.domain.model.HotkeyRegistrationState
import kurou.kodriver.domain.model.READOUT_START_SOUND_TYPE_DEFAULT
import kurou.kodriver.domain.model.SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT
import kurou.kodriver.domain.model.THEME_MODE_DEFAULT
import kurou.kodriver.domain.model.VOICE_PITCH_DEFAULT
import kurou.kodriver.domain.model.VOICE_SPEED_DEFAULT
import kurou.kodriver.domain.overlay.model.OVERLAY_BACKGROUND_OPACITY_DEFAULT
import kurou.kodriver.domain.overlay.model.OVERLAY_TEXT_COLOR_DEFAULT
import kurou.kodriver.domain.overlay.model.OVERLAY_TEXT_SIZE_DEFAULT
import kurou.kodriver.domain.overlay.repository.OverlayBackgroundOpacityPreferencesRepository
import kurou.kodriver.domain.overlay.repository.OverlayTextColorPreferencesRepository
import kurou.kodriver.domain.overlay.repository.OverlayTextSizePreferencesRepository
import kurou.kodriver.domain.overlay.repository.OverlayVisiblePreferencesRepository
import kurou.kodriver.domain.overlay.usecase.ObserveOverlayBackgroundOpacityUseCase
import kurou.kodriver.domain.overlay.usecase.ObserveOverlayTextColorUseCase
import kurou.kodriver.domain.overlay.usecase.ObserveOverlayTextSizeUseCase
import kurou.kodriver.domain.overlay.usecase.ObserveOverlayVisibleUseCase
import kurou.kodriver.domain.overlay.usecase.SaveOverlayVisibleUseCase
import kurou.kodriver.domain.repository.AndroidAudioUsagePreferencesRepository
import kurou.kodriver.domain.repository.AppInstaller
import kurou.kodriver.domain.repository.AppUpdateDownloader
import kurou.kodriver.domain.repository.AppUpdateRepository
import kurou.kodriver.domain.repository.AutoSwitchSimulatorEnabledPreferencesRepository
import kurou.kodriver.domain.repository.DeviceVolumeRepository
import kurou.kodriver.domain.repository.DynamicColorEnabledRepository
import kurou.kodriver.domain.repository.HapticFeedbackAvailabilityRepository
import kurou.kodriver.domain.repository.HapticFeedbackEnabledRepository
import kurou.kodriver.domain.repository.KeepScreenOnEnabledRepository
import kurou.kodriver.domain.repository.ReadoutStartSoundPreferencesRepository
import kurou.kodriver.domain.repository.SharedMemoryPollingIntervalPreferencesRepository
import kurou.kodriver.domain.repository.SoundVolumePreferencesRepository
import kurou.kodriver.domain.repository.SpeechSettingsSenderRepository
import kurou.kodriver.domain.repository.StartupEnabledRepository
import kurou.kodriver.domain.repository.TextToSpeechRepository
import kurou.kodriver.domain.repository.ThemePreferencesRepository
import kurou.kodriver.domain.repository.VoicePitchPreferencesRepository
import kurou.kodriver.domain.repository.VoicePreferencesRepository
import kurou.kodriver.domain.repository.VoiceSpeedPreferencesRepository
import kurou.kodriver.domain.serverconnection.repository.AccessLocalNetworkPermissionRepository
import kurou.kodriver.domain.serverconnection.repository.ConsoleAddressPreferencesRepository
import kurou.kodriver.domain.serverconnection.repository.ServerIpPreferencesRepository
import kurou.kodriver.domain.serverconnection.usecase.CheckAccessLocalNetworkPermissionGrantedUseCase
import kurou.kodriver.domain.serverconnection.usecase.ObserveConsoleAddressUseCase
import kurou.kodriver.domain.serverconnection.usecase.ObserveServerIpUseCase
import kurou.kodriver.domain.speechrecognition.repository.WakeWordHotkeyRepository
import kurou.kodriver.domain.speechrecognition.usecase.ObserveWakeWordHotkeyRegistrationStateUseCase
import kurou.kodriver.domain.telemetrylog.repository.TelemetryLogRepository
import kurou.kodriver.domain.telemetrylog.usecase.ResetTelemetryLogDatabaseUseCase
import kurou.kodriver.domain.usecase.CheckAppUpdateAvailableUseCase
import kurou.kodriver.domain.usecase.CheckHapticFeedbackAvailableUseCase
import kurou.kodriver.domain.usecase.CheckTextToSpeechUnavailableReasonUseCase
import kurou.kodriver.domain.usecase.DownloadAppUpdateUseCase
import kurou.kodriver.domain.usecase.GetDeviceVolumeUseCase
import kurou.kodriver.domain.usecase.InstallAppUpdateUseCase
import kurou.kodriver.domain.usecase.ObserveAndroidAudioUsageUseCase
import kurou.kodriver.domain.usecase.ObserveAutoSwitchSimulatorEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveDynamicColorEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveHapticFeedbackEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveKeepScreenOnEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveReadoutStartSoundTypeUseCase
import kurou.kodriver.domain.usecase.ObserveSharedMemoryPollingIntervalUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.ObserveThemeModeUseCase
import kurou.kodriver.domain.usecase.ObserveVoicePitchUseCase
import kurou.kodriver.domain.usecase.ObserveVoiceSpeedUseCase
import kurou.kodriver.domain.usecase.ObserveVoiceUseCase
import kurou.kodriver.domain.usecase.OpenWindowsSpeechSettingsUseCase
import kurou.kodriver.domain.usecase.SaveAutoSwitchSimulatorEnabledUseCase
import kurou.kodriver.domain.usecase.SaveDynamicColorEnabledUseCase
import kurou.kodriver.domain.usecase.SaveHapticFeedbackEnabledUseCase
import kurou.kodriver.domain.usecase.SaveKeepScreenOnEnabledUseCase
import kurou.kodriver.domain.usecase.StartupRegistrationUseCases
import kotlin.test.AfterTest
import kotlin.test.BeforeTest

/**
 * 分割したテスト間で Repository のモック、Flow、UseCase の構築を共有する。
 */
@OptIn(ExperimentalCoroutinesApi::class)
@Suppress("LargeClass")
abstract class OtherListViewModelTestFixture {
    protected val autoReadoutSettingsResetter: AutoReadoutSettingsResetter = mockk()
    protected val manualReadoutSettingsResetter: ManualReadoutSettingsResetter = mockk()

    protected val telemetryLogRepository: TelemetryLogRepository = mockk()

    protected val dispatcher = UnconfinedTestDispatcher()

    protected val appUpdateRepository: AppUpdateRepository = mockk()
    protected val appUpdateDownloader: AppUpdateDownloader = mockk()
    protected val appInstaller: AppInstaller = mockk()

    protected val overlayTextSizeRepository: OverlayTextSizePreferencesRepository = mockk()
    protected val overlayBackgroundOpacityRepository: OverlayBackgroundOpacityPreferencesRepository = mockk()
    protected val overlayTextColorRepository: OverlayTextColorPreferencesRepository = mockk()
    protected val overlayTextSizeFlow = MutableStateFlow(OVERLAY_TEXT_SIZE_DEFAULT)
    protected val overlayBackgroundOpacityFlow = MutableStateFlow(OVERLAY_BACKGROUND_OPACITY_DEFAULT)
    protected val overlayTextColorFlow = MutableStateFlow(OVERLAY_TEXT_COLOR_DEFAULT)

    protected val overlayVisibleRepository: OverlayVisiblePreferencesRepository = mockk()

    protected val keepScreenOnRepository: KeepScreenOnEnabledRepository = mockk()

    protected val dynamicColorRepository: DynamicColorEnabledRepository = mockk()

    protected val hapticFeedbackEnabledRepository: HapticFeedbackEnabledRepository = mockk()
    protected val autoSwitchSimulatorEnabledRepository: AutoSwitchSimulatorEnabledPreferencesRepository = mockk()

    protected val hapticFeedbackAvailabilityRepository: HapticFeedbackAvailabilityRepository = mockk()

    protected val startupRegistrationRepository: StartupEnabledRepository = mockk()

    protected val accessLocalNetworkPermissionRepository: AccessLocalNetworkPermissionRepository = mockk()

    protected val recordAudioPermissionRepository: RecordAudioPermissionRepository = mockk()

    protected val textToSpeechRepository: TextToSpeechRepository = mockk()

    protected val speechSettingsRepository: SpeechSettingsSenderRepository = mockk()

    protected val readoutStartSoundRepository: ReadoutStartSoundPreferencesRepository = mockk()
    protected val readoutStartSoundFlow = MutableStateFlow(READOUT_START_SOUND_TYPE_DEFAULT)

    protected val consoleAddressRepository: ConsoleAddressPreferencesRepository = mockk()
    protected val consolePortRepository: Gt7Ps5UdpPortPreferencesRepository = mockk()
    protected val consoleAddressFlow = MutableStateFlow<String?>(null)
    protected val consolePortFlow = MutableStateFlow(33740)

    protected val serverIpRepository: ServerIpPreferencesRepository = mockk()
    protected val serverIpFlow = MutableStateFlow<String?>(null)

    protected val themeRepository: ThemePreferencesRepository = mockk()
    protected val themeModeFlow = MutableStateFlow(THEME_MODE_DEFAULT)

    protected val microphoneCutQuietSoundRepository: MicrophoneCutQuietSoundPreferencesRepository = mockk()
    protected val microphoneCutQuietSoundLevelFlow = MutableStateFlow(MICROPHONE_CUT_QUIET_SOUND_LEVEL_DEFAULT)

    protected val voiceRepository: VoicePreferencesRepository = mockk()
    protected val voiceSpeedRepository: VoiceSpeedPreferencesRepository = mockk()
    protected val voicePitchRepository: VoicePitchPreferencesRepository = mockk()
    protected val voiceSpeedFlow = MutableStateFlow(VOICE_SPEED_DEFAULT)
    protected val audioUsageRepository: AndroidAudioUsagePreferencesRepository = mockk()
    protected val audioUsageFlow = MutableStateFlow(ANDROID_AUDIO_USAGE_DEFAULT)

    protected val voicePitchFlow = MutableStateFlow(VOICE_PITCH_DEFAULT)
    protected val soundVolumeRepository: SoundVolumePreferencesRepository = mockk()
    protected val deviceVolumeRepository: DeviceVolumeRepository = mockk()
    protected val soundVolumeFlow = MutableStateFlow(80)

    protected val voiceFlow = MutableStateFlow("")

    protected val overlayVisibleFlow = MutableStateFlow(true)
    protected val keepScreenOnFlow = MutableStateFlow(true)
    protected val dynamicColorFlow = MutableStateFlow(false)
    protected val hapticFeedbackFlow = MutableStateFlow(true)
    protected val autoSwitchSimulatorEnabledFlow = MutableStateFlow(true)

    @BeforeTest
    open fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { keepScreenOnRepository.keepScreenOn() } returns keepScreenOnFlow
        every { dynamicColorRepository.dynamicColorEnabled() } returns dynamicColorFlow
        every { hapticFeedbackEnabledRepository.hapticFeedbackEnabled() } returns hapticFeedbackFlow
        every { autoSwitchSimulatorEnabledRepository.observeAutoSwitchSimulatorEnabled() } returns
            autoSwitchSimulatorEnabledFlow
        every { themeRepository.observeThemeMode() } returns themeModeFlow
        every {
            microphoneCutQuietSoundRepository.observeMicrophoneCutQuietSoundLevel()
        } returns microphoneCutQuietSoundLevelFlow
        every { voiceSpeedRepository.voiceSpeed() } returns voiceSpeedFlow
        every { voicePitchRepository.voicePitch() } returns voicePitchFlow
        every { audioUsageRepository.observeAndroidAudioUsage() } returns audioUsageFlow
        every { overlayTextColorRepository.observeOverlayTextColor() } returns overlayTextColorFlow
        every { overlayTextSizeRepository.observeOverlayTextSize() } returns overlayTextSizeFlow
        every {
            overlayBackgroundOpacityRepository.observeOverlayBackgroundOpacity()
        } returns overlayBackgroundOpacityFlow
    }

    @AfterTest
    open fun tearDown() {
        Dispatchers.resetMain()
    }

    protected fun createViewModel(
        currentVersion: String = "0.5.0",
        observeServerIp: Boolean = true,
        hapticFeedbackAvailable: Boolean = true,
        accessLocalNetworkPermissionGranted: Boolean = true,
        recordAudioPermissionGranted: Boolean = true,
        inAppUpdate: Boolean = false,
    ): OtherListViewModel {
        every { hapticFeedbackAvailabilityRepository.isHapticFeedbackAvailable() } returns hapticFeedbackAvailable
        every {
            accessLocalNetworkPermissionRepository.isGranted()
        } returns accessLocalNetworkPermissionGranted
        every { recordAudioPermissionRepository.isGranted() } returns recordAudioPermissionGranted
        return OtherListViewModel(
            overlaySettingsFlow =
                OtherListOverlaySettingsFlow(
                    observeOverlayVisible = ObserveOverlayVisibleUseCase(overlayVisibleRepository),
                    saveOverlayVisible = SaveOverlayVisibleUseCase(overlayVisibleRepository),
                    observeOverlayTextSize = ObserveOverlayTextSizeUseCase(overlayTextSizeRepository),
                    observeOverlayTextColor = ObserveOverlayTextColorUseCase(overlayTextColorRepository),
                    observeOverlayBackgroundOpacity =
                        ObserveOverlayBackgroundOpacityUseCase(overlayBackgroundOpacityRepository),
                ),
            speechSettingsFlow =
                OtherListSpeechSettingsFlow(
                    observeVoice = ObserveVoiceUseCase(voiceRepository),
                    observeVoiceSpeed = ObserveVoiceSpeedUseCase(voiceSpeedRepository),
                    observeVoicePitch = ObserveVoicePitchUseCase(voicePitchRepository),
                    observeAndroidAudioUsage = ObserveAndroidAudioUsageUseCase(audioUsageRepository),
                    observeReadoutStartSoundType = ObserveReadoutStartSoundTypeUseCase(readoutStartSoundRepository),
                    observeSoundVolume = ObserveSoundVolumeUseCase(soundVolumeRepository),
                ),
            deviceSettingsFlow =
                OtherListDeviceSettingsFlow(
                    observeKeepScreenOn = ObserveKeepScreenOnEnabledUseCase(keepScreenOnRepository),
                    saveKeepScreenOn = SaveKeepScreenOnEnabledUseCase(keepScreenOnRepository),
                    observeDynamicColorEnabled = ObserveDynamicColorEnabledUseCase(dynamicColorRepository),
                    saveDynamicColorEnabled = SaveDynamicColorEnabledUseCase(dynamicColorRepository),
                    observeHapticFeedbackEnabled = ObserveHapticFeedbackEnabledUseCase(hapticFeedbackEnabledRepository),
                    saveHapticFeedbackEnabled = SaveHapticFeedbackEnabledUseCase(hapticFeedbackEnabledRepository),
                    observeThemeMode = ObserveThemeModeUseCase(themeRepository),
                    observeMicrophoneCutQuietSoundLevel =
                        ObserveMicrophoneCutQuietSoundLevelUseCase(microphoneCutQuietSoundRepository),
                    observeAutoSwitchSimulatorEnabled =
                        ObserveAutoSwitchSimulatorEnabledUseCase(autoSwitchSimulatorEnabledRepository),
                    saveAutoSwitchSimulatorEnabled =
                        SaveAutoSwitchSimulatorEnabledUseCase(autoSwitchSimulatorEnabledRepository),
                ),
            connectionFlow =
                OtherListConnectionFlow(
                    observeServerIp = if (observeServerIp) ObserveServerIpUseCase(serverIpRepository) else null,
                    observeConsoleAddress = ObserveConsoleAddressUseCase(consoleAddressRepository),
                    observeGt7Ps5UdpPort = ObserveGt7Ps5UdpPortUseCase(consolePortRepository),
                    observeSharedMemoryPollingInterval =
                        ObserveSharedMemoryPollingIntervalUseCase(
                            object : SharedMemoryPollingIntervalPreferencesRepository {
                                override fun intervalMs() = flowOf(SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT)

                                override suspend fun saveIntervalMs(intervalMs: Long) = Unit
                            },
                        ),
                ),
            checkHapticFeedbackAvailable = CheckHapticFeedbackAvailableUseCase(hapticFeedbackAvailabilityRepository),
            checkAccessLocalNetworkPermissionGranted =
                CheckAccessLocalNetworkPermissionGrantedUseCase(accessLocalNetworkPermissionRepository),
            checkRecordAudioPermissionGranted =
                CheckRecordAudioPermissionGrantedUseCase(recordAudioPermissionRepository),
            openWindowsSpeechSettings = OpenWindowsSpeechSettingsUseCase(speechSettingsRepository),
            wakeWordHotkeyFlow =
                OtherListWakeWordHotkeyFlow(
                    ObserveWakeWordHotkeyRegistrationStateUseCase(
                        object : WakeWordHotkeyRepository {
                            override fun pressStream() = emptyFlow<Unit>()

                            override fun registrationStateStream() = flowOf(HotkeyRegistrationState.Registered)

                            override suspend fun retryRegistration() = Unit
                        },
                    ),
                ),
            startupRegistrationFlow =
                OtherListStartupRegistrationFlow(StartupRegistrationUseCases(startupRegistrationRepository)),
            ttsAvailabilityFlow =
                OtherListTtsAvailabilityFlow(CheckTextToSpeechUnavailableReasonUseCase(textToSpeechRepository)),
            appUpdateFlow =
                OtherListAppUpdateFlow(
                    CheckAppUpdateAvailableUseCase(appUpdateRepository),
                    currentVersion,
                    if (inAppUpdate) DownloadAppUpdateUseCase(appUpdateRepository, appUpdateDownloader) else null,
                    if (inAppUpdate) InstallAppUpdateUseCase(appInstaller) else null,
                ),
            deviceVolumeFlow = OtherListDeviceVolumeFlow(GetDeviceVolumeUseCase(deviceVolumeRepository)),
            resetFlow = OtherListResetFlow(ResetTelemetryLogDatabaseUseCase(telemetryLogRepository)::invoke),
            autoReadoutSettingsResetFlow =
                OtherListResetFlow(ResetAutoReadoutSettingsUseCase(listOf(autoReadoutSettingsResetter))::invoke),
            manualReadoutSettingsResetFlow =
                OtherListResetFlow(ResetManualReadoutSettingsUseCase(listOf(manualReadoutSettingsResetter))::invoke),
            appVersionInfo =
                OtherListAppVersionInfo(
                    currentVersion = currentVersion,
                    appVersionLabel = "Windows版KoDriverバージョン",
                ),
        )
    }
}
