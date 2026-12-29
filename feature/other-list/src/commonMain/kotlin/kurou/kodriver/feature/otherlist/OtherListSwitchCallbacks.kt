package kurou.kodriver.feature.otherlist

/**
 * その他一覧でスイッチを持つ項目の、値の変更先をまとめたもの。
 */
internal class OtherListSwitchCallbacks(
    val onOverlayVisibleChange: (Boolean) -> Unit,
    val onKeepScreenOnChange: (Boolean) -> Unit,
    val onDynamicColorEnabledChange: (Boolean) -> Unit,
    val onHapticFeedbackEnabledChange: (Boolean) -> Unit,
    val onStartupEnabledChange: (Boolean) -> Unit,
    val onAutoSwitchSimulatorEnabledChange: (Boolean) -> Unit,
)

/**
 * スイッチ付き項目の現在値と変更先。
 */
internal class OtherListSwitchBinding(
    val checked: Boolean,
    val onCheckedChange: (Boolean) -> Unit,
)

/**
 * [item] がスイッチを持つ項目なら現在値と変更先を返し、持たない項目なら null を返す。
 */
internal fun OtherListSwitchCallbacks.bindingFor(
    item: OtherListItemType,
    uiState: OtherListUiState,
): OtherListSwitchBinding? =
    when (item) {
        OtherListItemType.OverlayVisible -> {
            OtherListSwitchBinding(uiState.overlayVisible, onOverlayVisibleChange)
        }

        OtherListItemType.KeepScreenOn -> {
            OtherListSwitchBinding(uiState.keepScreenOn, onKeepScreenOnChange)
        }

        OtherListItemType.DynamicColor -> {
            OtherListSwitchBinding(
                uiState.dynamicColorEnabled,
                onDynamicColorEnabledChange,
            )
        }

        OtherListItemType.HapticFeedback -> {
            OtherListSwitchBinding(
                uiState.hapticFeedbackEnabled,
                onHapticFeedbackEnabledChange,
            )
        }

        OtherListItemType.Startup -> {
            OtherListSwitchBinding(uiState.startupEnabled, onStartupEnabledChange)
        }

        OtherListItemType.AutoSwitchSimulator -> {
            OtherListSwitchBinding(uiState.autoSwitchSimulatorEnabled, onAutoSwitchSimulatorEnabledChange)
        }

        OtherListItemType.AccessLocalNetworkPermission,
        OtherListItemType.ServerIp,
        OtherListItemType.ConsoleIp,
        OtherListItemType.Volume,
        OtherListItemType.Voice,
        OtherListItemType.VoiceSpeed,
        OtherListItemType.VoicePitch,
        OtherListItemType.AndroidAudioUsage,
        OtherListItemType.ReadoutStartSound,
        OtherListItemType.TtsEngineMissing,
        OtherListItemType.TtsLanguageDataMissing,
        OtherListItemType.WindowsSpeechUnavailable,
        OtherListItemType.Theme,
        OtherListItemType.OverlayTextSize,
        OtherListItemType.OverlayTextColor,
        OtherListItemType.OverlayBackgroundOpacity,
        OtherListItemType.RecordAudioPermission,
        OtherListItemType.MicrophoneCutQuietSound,
        OtherListItemType.WakeWordHotkey,
        OtherListItemType.ShowLogs,
        OtherListItemType.DeleteAllLogs,
        OtherListItemType.ResetAutoReadoutSettings,
        OtherListItemType.ResetManualReadoutSettings,
        OtherListItemType.Help,
        OtherListItemType.GitHubRepository,
        OtherListItemType.ReleasePage,
        OtherListItemType.Feedback,
        OtherListItemType.Support,
        OtherListItemType.License,
        OtherListItemType.SharedMemoryPollingInterval,
        OtherListItemType.DebugState,
        -> {
            null
        }
    }
