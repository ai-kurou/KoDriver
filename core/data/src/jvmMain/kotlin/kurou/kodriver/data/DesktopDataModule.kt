package kurou.kodriver.data

import kurou.kodriver.data.debugreadout.InMemoryDebugReadoutRequestRepository
import kurou.kodriver.data.device.JvmAccessLocalNetworkPermissionRepository
import kurou.kodriver.data.device.JvmHapticFeedbackAvailabilityRepository
import kurou.kodriver.data.manualreadout.InMemoryManualReadoutItemRequestRepository
import kurou.kodriver.data.manualreadout.InMemoryManualReadoutItemSpokenRepository
import kurou.kodriver.data.manualreadout.InMemoryManualReadoutRequestRepository
import kurou.kodriver.data.manualreadout.InMemorySpeechPlaybackStateRepository
import kurou.kodriver.data.manualreadout.InMemorySpeechRecognitionEnabledRepository
import kurou.kodriver.data.manualreadout.InMemorySpeechRecognitionTranscriptRepository
import kurou.kodriver.data.preferences.JvmDynamicColorEnabledRepository
import kurou.kodriver.data.preferences.JvmHapticFeedbackEnabledRepository
import kurou.kodriver.data.preferences.JvmKeepScreenOnEnabledRepository
import kurou.kodriver.data.preferences.createAndroidAudioUsagePreferencesRepository
import kurou.kodriver.data.preferences.createAutoReadoutPreferencesRepository
import kurou.kodriver.data.preferences.createAutoSwitchSimulatorEnabledPreferencesRepository
import kurou.kodriver.data.preferences.createConsoleAddressPreferencesRepository
import kurou.kodriver.data.preferences.createDebugStateCardOrderPreferencesRepository
import kurou.kodriver.data.preferences.createFeedbackCooldownPreferencesRepository
import kurou.kodriver.data.preferences.createLowVolumeWarningEnabledPreferencesRepository
import kurou.kodriver.data.preferences.createMainWindowBoundsPreferencesRepository
import kurou.kodriver.data.preferences.createManualReadoutPlayButtonLayoutPreferencesRepository
import kurou.kodriver.data.preferences.createManualReadoutSetPreferencesRepository
import kurou.kodriver.data.preferences.createManualReadoutStartSoundPreferencesRepository
import kurou.kodriver.data.preferences.createMicrophoneCutQuietSoundPreferencesRepository
import kurou.kodriver.data.preferences.createOverlayBackgroundOpacityPreferencesRepository
import kurou.kodriver.data.preferences.createOverlayTextColorPreferencesRepository
import kurou.kodriver.data.preferences.createOverlayTextSizePreferencesRepository
import kurou.kodriver.data.preferences.createOverlayVisiblePreferencesRepository
import kurou.kodriver.data.preferences.createOverlayWindowBoundsPreferencesRepository
import kurou.kodriver.data.preferences.createQueuePreferencesRepository
import kurou.kodriver.data.preferences.createReadoutStartSoundEnabledPreferencesRepository
import kurou.kodriver.data.preferences.createReadoutStartSoundPreferencesRepository
import kurou.kodriver.data.preferences.createSelectedAudioInputDevicePreferencesRepository
import kurou.kodriver.data.preferences.createSimulatorPreferencesRepository
import kurou.kodriver.data.preferences.createSoundVolumePreferencesRepository
import kurou.kodriver.data.preferences.createThemePreferencesRepository
import kurou.kodriver.data.preferences.createVoicePitchPreferencesRepository
import kurou.kodriver.data.preferences.createVoicePreferencesRepository
import kurou.kodriver.data.preferences.createVoiceSpeedPreferencesRepository
import kurou.kodriver.data.preferences.createWakeWordHotkeyPreferencesRepository
import kurou.kodriver.data.process.JvmSimulatorProcessRepository
import kurou.kodriver.data.release.AppExitRequester
import kurou.kodriver.data.release.GitHubAppReleaseRepository
import kurou.kodriver.data.release.HttpAppUpdateDownloader
import kurou.kodriver.data.release.WindowsAppInstaller
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutPreferencesRepository
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutSettingsResetter
import kurou.kodriver.domain.debug.repository.DebugReadoutRequestRepository
import kurou.kodriver.domain.debug.repository.DebugStateCardOrderPreferencesRepository
import kurou.kodriver.domain.feedback.repository.FeedbackCooldownPreferencesRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutItemRequestRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutItemSpokenRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutPlayButtonLayoutEnabledPreferencesRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutRequestRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutSetPreferencesRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutSettingsResetter
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutStartSoundEnabledPreferencesRepository
import kurou.kodriver.domain.microphone.repository.MicrophoneCutQuietSoundPreferencesRepository
import kurou.kodriver.domain.microphone.repository.SelectedAudioInputDevicePreferencesRepository
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.overlay.repository.OverlayBackgroundOpacityPreferencesRepository
import kurou.kodriver.domain.overlay.repository.OverlayTextColorPreferencesRepository
import kurou.kodriver.domain.overlay.repository.OverlayTextSizePreferencesRepository
import kurou.kodriver.domain.overlay.repository.OverlayVisiblePreferencesRepository
import kurou.kodriver.domain.overlay.repository.OverlayWindowBoundsPreferencesRepository
import kurou.kodriver.domain.repository.AndroidAudioUsagePreferencesRepository
import kurou.kodriver.domain.repository.AppInstaller
import kurou.kodriver.domain.repository.AppUpdateDownloader
import kurou.kodriver.domain.repository.AppUpdateRepository
import kurou.kodriver.domain.repository.AutoSwitchSimulatorEnabledPreferencesRepository
import kurou.kodriver.domain.repository.DynamicColorEnabledRepository
import kurou.kodriver.domain.repository.HapticFeedbackAvailabilityRepository
import kurou.kodriver.domain.repository.HapticFeedbackEnabledRepository
import kurou.kodriver.domain.repository.KeepScreenOnEnabledRepository
import kurou.kodriver.domain.repository.LowVolumeWarningEnabledPreferencesRepository
import kurou.kodriver.domain.repository.MainWindowBoundsPreferencesRepository
import kurou.kodriver.domain.repository.QueuePreferencesRepository
import kurou.kodriver.domain.repository.ReadoutStartSoundEnabledPreferencesRepository
import kurou.kodriver.domain.repository.ReadoutStartSoundPreferencesRepository
import kurou.kodriver.domain.repository.SimulatorPreferencesRepository
import kurou.kodriver.domain.repository.SimulatorProcessRepository
import kurou.kodriver.domain.repository.SoundVolumePreferencesRepository
import kurou.kodriver.domain.repository.SpeechPlaybackStateRepository
import kurou.kodriver.domain.repository.ThemePreferencesRepository
import kurou.kodriver.domain.repository.VoicePitchPreferencesRepository
import kurou.kodriver.domain.repository.VoicePreferencesRepository
import kurou.kodriver.domain.repository.VoiceSpeedPreferencesRepository
import kurou.kodriver.domain.serverconnection.repository.AccessLocalNetworkPermissionRepository
import kurou.kodriver.domain.serverconnection.repository.ConsoleAddressPreferencesRepository
import kurou.kodriver.domain.speechrecognition.repository.SpeechRecognitionEnabledRepository
import kurou.kodriver.domain.speechrecognition.repository.SpeechRecognitionTranscriptRepository
import kurou.kodriver.domain.speechrecognition.repository.WakeWordHotkeyPreferencesRepository
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import java.io.File

/**
 * デスクトップ（JVM）版の Repository バインドを行う Koin モジュール（:core:data / jvmMain）。
 *
 * app エントリーポイント（desktopApp）で composition root として束ねられる。ここで束ねた
 * Repository 実装が、各 feature モジュールの UseCase から get() で解決される。
 * 大半は引数 `directory` 配下（Desktop アプリは `~/.kodriver`）の DataStore バインド。例外は AppUpdate（GitHub ネットワーク）・
 * KeepScreenOn（プラットフォーム実装）。Android 版は AndroidDataModule を参照。
 */
public fun desktopDataModule(directory: String): Module =
    module {
        includes(desktopDataModuleResetters())
        includes(desktopDataModuleInMemoryRepositories())
        includes(desktopDataModuleWindowBounds(directory))
        includes(desktopDataModuleSimulatorPreferences(directory))
        includes(desktopDataModuleAudioPreferences(directory))
        includes(desktopDataModuleAppPreferences(directory))
        includes(desktopDataModulePlatform())
    }

/** 設定リセット（Core 側の Resetter 実装を、各種 Repository を get() で解決して束ねる）。 */
private fun desktopDataModuleResetters() =
    module {
        single {
            CoreAutoReadoutSettingsResetter(
                autoReadoutPreferencesRepository = get(),
                queuePreferencesRepository = get(),
                readoutStartSoundEnabledPreferencesRepository = get(),
            )
        } bind AutoReadoutSettingsResetter::class
        single {
            CoreManualReadoutSettingsResetter(
                manualReadoutSetPreferencesRepositories =
                    Simulator.entries.map { get<ManualReadoutSetPreferencesRepository>(named(it.id)) },
                manualReadoutPlayButtonLayoutEnabledPreferencesRepository = get(),
                manualReadoutStartSoundEnabledPreferencesRepository = get(),
            )
        } bind ManualReadoutSettingsResetter::class
    }

/** メモリ上のみで保持する手動読み上げ・デバッグ・音声認識の状態 Repository バインド（永続化しない）。 */
private fun desktopDataModuleInMemoryRepositories() =
    module {
        single<DebugReadoutRequestRepository> { InMemoryDebugReadoutRequestRepository() }
        single<ManualReadoutRequestRepository> { InMemoryManualReadoutRequestRepository() }
        single<ManualReadoutItemRequestRepository> { InMemoryManualReadoutItemRequestRepository() }
        single<ManualReadoutItemSpokenRepository> { InMemoryManualReadoutItemSpokenRepository() }
        single<SpeechPlaybackStateRepository> { InMemorySpeechPlaybackStateRepository() }
        single<SpeechRecognitionEnabledRepository> { InMemorySpeechRecognitionEnabledRepository() }
        single<SpeechRecognitionTranscriptRepository> { InMemorySpeechRecognitionTranscriptRepository() }
    }

/** 音声・読み上げ関連の DataStore Repository バインド（ファイルは directory 配下）。 */
private fun desktopDataModuleAudioPreferences(directory: String) =
    module {
        single<WakeWordHotkeyPreferencesRepository> {
            createWakeWordHotkeyPreferencesRepository(directory = directory)
        }
        single<MicrophoneCutQuietSoundPreferencesRepository> {
            createMicrophoneCutQuietSoundPreferencesRepository(directory = directory)
        }
        // 設定永続化（DataStore。ファイルは directory 配下）
        single<AutoReadoutPreferencesRepository> {
            createAutoReadoutPreferencesRepository(directory = directory)
        }
        single<QueuePreferencesRepository> {
            createQueuePreferencesRepository(directory = directory)
        }
        single<AndroidAudioUsagePreferencesRepository> {
            createAndroidAudioUsagePreferencesRepository(directory = directory)
        }
        single<ReadoutStartSoundEnabledPreferencesRepository> {
            createReadoutStartSoundEnabledPreferencesRepository(directory = directory)
        }
        single<SoundVolumePreferencesRepository> {
            createSoundVolumePreferencesRepository(directory = directory)
        }
        single<VoiceSpeedPreferencesRepository> {
            createVoiceSpeedPreferencesRepository(directory = directory)
        }
        single<VoicePitchPreferencesRepository> {
            createVoicePitchPreferencesRepository(directory = directory)
        }
        // 選択したマイク（音声入力デバイス）名
        single<SelectedAudioInputDevicePreferencesRepository> {
            createSelectedAudioInputDevicePreferencesRepository(directory = directory)
        }
        single<VoicePreferencesRepository> {
            createVoicePreferencesRepository(directory = directory)
        }
        single<ReadoutStartSoundPreferencesRepository> {
            createReadoutStartSoundPreferencesRepository(directory = directory)
        }
    }

/** アプリ全体・オーバーレイ・接続先などの DataStore Repository バインド（ファイルは directory 配下）。 */
private fun desktopDataModuleAppPreferences(directory: String) =
    module {
        single<SimulatorPreferencesRepository> {
            createSimulatorPreferencesRepository(directory = directory)
        }
        single<ThemePreferencesRepository> {
            createThemePreferencesRepository(directory = directory)
        }
        single<OverlayTextSizePreferencesRepository> {
            createOverlayTextSizePreferencesRepository(directory = directory)
        }
        // オーバーレイの文字色設定
        single<OverlayTextColorPreferencesRepository> {
            createOverlayTextColorPreferencesRepository(directory = directory)
        }
        single<OverlayBackgroundOpacityPreferencesRepository> {
            createOverlayBackgroundOpacityPreferencesRepository(directory = directory)
        }
        single<OverlayVisiblePreferencesRepository> {
            createOverlayVisiblePreferencesRepository(directory = directory)
        }
        single<AutoSwitchSimulatorEnabledPreferencesRepository> {
            createAutoSwitchSimulatorEnabledPreferencesRepository(directory = directory)
        }
        single<LowVolumeWarningEnabledPreferencesRepository> {
            createLowVolumeWarningEnabledPreferencesRepository(directory = directory)
        }
        single<ManualReadoutPlayButtonLayoutEnabledPreferencesRepository> {
            createManualReadoutPlayButtonLayoutPreferencesRepository(directory = directory)
        }
        single<ManualReadoutStartSoundEnabledPreferencesRepository> {
            createManualReadoutStartSoundPreferencesRepository(directory = directory)
        }
        single<ConsoleAddressPreferencesRepository> {
            createConsoleAddressPreferencesRepository(directory = directory)
        }
        single<FeedbackCooldownPreferencesRepository> {
            createFeedbackCooldownPreferencesRepository(directory = directory)
        }
    }

// jpackage 以外（IDE など）の起動では java.exe になり、再起動しても KoDriver は起動しないため対象にしない
private fun currentCommand(): String? =
    ProcessHandle
        .current()
        .info()
        .command()
        .orElse(null)
        ?.takeIf { File(it).name.equals("KoDriver.exe", ignoreCase = true) }

/** プラットフォーム依存・ネットワークの Repository バインド。 */
private fun desktopDataModulePlatform() =
    module {
        // アプリ更新確認（GitHub リリース API を叩くネットワーク実装）
        single<AppUpdateRepository> { GitHubAppReleaseRepository() }
        // アプリ更新のインストーラーのダウンロード・ハッシュ検証（Desktop 専用。Android はアプリ内更新を行わない）
        single<AppUpdateDownloader> { HttpAppUpdateDownloader() }
        // インストーラー起動後のアプリ終了依頼（Main.kt が購読して exitApplication する）
        single { AppExitRequester() }
        // MSI の起動と再起動（Windows のみ。他 OS では起動できないことを返す）
        single<AppInstaller> {
            WindowsAppInstaller(
                isWindows = System.getProperty("os.name").orEmpty().startsWith("Windows"),
                currentPid = ProcessHandle.current().pid(),
                appPath = System.getProperty("jpackage.app-path") ?: currentCommand(),
                exitRequester = get(),
            )
        }
        // 画面スリープ抑止（プラットフォーム固有実装。Desktop は no-op 相当）
        single<KeepScreenOnEnabledRepository> { JvmKeepScreenOnEnabledRepository() }
        // Dynamic Color（プラットフォーム固有実装。Desktop は no-op 相当。Android 12+ でのみ意味を持つ）
        single<DynamicColorEnabledRepository> { JvmDynamicColorEnabledRepository() }
        // タップ時ハプティックフィードバック（プラットフォーム固有実装。Desktop は no-op 相当。Android専用設定）
        single<HapticFeedbackEnabledRepository> { JvmHapticFeedbackEnabledRepository() }
        single<HapticFeedbackAvailabilityRepository> { JvmHapticFeedbackAvailabilityRepository() }
        // ACCESS_LOCAL_NETWORK 権限（プラットフォーム固有実装。Desktop はこの権限自体が存在しないため常に許可済み扱い）
        single<AccessLocalNetworkPermissionRepository> { JvmAccessLocalNetworkPermissionRepository() }
        // シミュレーターのプロセス起動検出（実行中プロセスの実行ファイル名をポーリング）
        single<SimulatorProcessRepository> { JvmSimulatorProcessRepository() }
    }

/** オーバーレイ・メインウィンドウの位置・サイズの DataStore Repository バインド。 */
private fun desktopDataModuleWindowBounds(directory: String) =
    module {
        single<OverlayWindowBoundsPreferencesRepository> {
            createOverlayWindowBoundsPreferencesRepository(directory = directory)
        }
        single<MainWindowBoundsPreferencesRepository> {
            createMainWindowBoundsPreferencesRepository(directory = directory)
        }
    }

/** 全シミュレーター向けの DataStore Repository バインド（[Simulator.entries] から登録する）。 */
private fun desktopDataModuleSimulatorPreferences(directory: String) =
    module {
        Simulator.entries.forEach { simulator ->
            single<DebugStateCardOrderPreferencesRepository>(named(simulator.id)) {
                createDebugStateCardOrderPreferencesRepository(directory = directory, simulator = simulator)
            }
            single<ManualReadoutSetPreferencesRepository>(named(simulator.id)) {
                createManualReadoutSetPreferencesRepository(directory = directory, simulator = simulator)
            }
        }
    }
