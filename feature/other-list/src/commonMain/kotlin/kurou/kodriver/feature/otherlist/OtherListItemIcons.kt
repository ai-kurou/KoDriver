package kurou.kodriver.feature.otherlist

import dev.vicart.compose.material.symbols.MaterialSymbols
import dev.vicart.compose.material.symbols.SymbolIcon
import kurou.kodriver.core.designsystem.ReadoutStartSoundSymbols

internal fun otherListItemLeadingSymbol(itemType: OtherListItemType): SymbolIcon =
    when (itemType) {
        is OtherListItemType.ConnectionSettings -> otherConnectionSettingsItemLeadingSymbol(itemType)
        is OtherListItemType.ReadoutSettings -> otherReadoutSettingsItemLeadingSymbol(itemType)
        is OtherListItemType.OverlaySettings -> otherOverlaySettingsItemLeadingSymbol(itemType)
        is OtherListItemType.MicrophoneSettings -> otherMicrophoneSettingsItemLeadingSymbol(itemType)
        is OtherListItemType.AppSettings -> otherAppSettingsItemLeadingSymbol(itemType)
        is OtherListItemType.DataLogSettings -> otherDataLogItemLeadingSymbol(itemType)
        OtherListItemType.Help -> MaterialSymbols.HELP
        OtherListItemType.GitHubRepository -> MaterialSymbols.STAR
        OtherListItemType.ReleasePage -> MaterialSymbols.NEW_RELEASES
        OtherListItemType.Feedback -> MaterialSymbols.FEEDBACK
        OtherListItemType.Support -> MaterialSymbols.FAVORITE
        OtherListItemType.License -> MaterialSymbols.DESCRIPTION
        OtherListItemType.DebugState -> MaterialSymbols.CODE
    }

private fun otherConnectionSettingsItemLeadingSymbol(itemType: OtherListItemType.ConnectionSettings): SymbolIcon =
    when (itemType) {
        OtherListItemType.AccessLocalNetworkPermission -> MaterialSymbols.WIFI
        OtherListItemType.ServerIp -> MaterialSymbols.COMPUTER
        OtherListItemType.ConsoleIp -> MaterialSymbols.SPORTS_ESPORTS
        OtherListItemType.AutoSwitchSimulator -> MaterialSymbols.SWAP_HORIZ
        OtherListItemType.SharedMemoryPollingInterval -> MaterialSymbols.TIMER
    }

private fun otherReadoutSettingsItemLeadingSymbol(itemType: OtherListItemType.ReadoutSettings): SymbolIcon =
    when (itemType) {
        OtherListItemType.Voice,
        OtherListItemType.TtsEngineMissing,
        OtherListItemType.TtsLanguageDataMissing,
        OtherListItemType.WindowsSpeechUnavailable,
        -> MaterialSymbols.RECORD_VOICE_OVER

        OtherListItemType.Volume -> MaterialSymbols.VOLUME_UP

        OtherListItemType.VoiceSpeed -> MaterialSymbols.SPEED

        OtherListItemType.VoicePitch -> MaterialSymbols.GRAPHIC_EQ

        OtherListItemType.AndroidAudioUsage -> MaterialSymbols.TUNE

        OtherListItemType.ReadoutStartSound -> ReadoutStartSoundSymbols.On
    }

private fun otherOverlaySettingsItemLeadingSymbol(itemType: OtherListItemType.OverlaySettings): SymbolIcon =
    when (itemType) {
        OtherListItemType.OverlayVisible -> MaterialSymbols.LAYERS
        OtherListItemType.OverlayTextSize -> MaterialSymbols.FORMAT_SIZE
        OtherListItemType.OverlayTextColor -> MaterialSymbols.FORMAT_COLOR_TEXT
        OtherListItemType.OverlayBackgroundOpacity -> MaterialSymbols.OPACITY
    }

private fun otherMicrophoneSettingsItemLeadingSymbol(itemType: OtherListItemType.MicrophoneSettings): SymbolIcon =
    when (itemType) {
        OtherListItemType.RecordAudioPermission -> MaterialSymbols.MIC
        OtherListItemType.MicrophoneCutQuietSound -> MaterialSymbols.MIC_OFF
        OtherListItemType.WakeWordHotkey -> MaterialSymbols.KEYBOARD
    }

private fun otherAppSettingsItemLeadingSymbol(itemType: OtherListItemType.AppSettings): SymbolIcon =
    when (itemType) {
        OtherListItemType.KeepScreenOn -> MaterialSymbols.BEDTIME_OFF
        OtherListItemType.Theme -> MaterialSymbols.BRIGHTNESS_HIGH
        OtherListItemType.DynamicColor -> MaterialSymbols.PALETTE
        OtherListItemType.HapticFeedback -> MaterialSymbols.VIBRATION
        OtherListItemType.Startup -> MaterialSymbols.POWER_SETTINGS_NEW
    }

private fun otherDataLogItemLeadingSymbol(itemType: OtherListItemType.DataLogSettings): SymbolIcon =
    when (itemType) {
        OtherListItemType.ShowLogs -> MaterialSymbols.LIST_ALT
        OtherListItemType.DeleteAllLogs -> MaterialSymbols.DELETE_SWEEP
        OtherListItemType.ResetAutoReadoutSettings -> MaterialSymbols.RESTART_ALT
        OtherListItemType.ResetManualReadoutSettings -> MaterialSymbols.RESTART_ALT
    }
