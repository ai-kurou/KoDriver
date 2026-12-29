package kurou.kodriver.feature.otherlist

import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.ReadoutStartSoundSymbols
import kotlin.test.Test
import kotlin.test.assertEquals

class OtherListItemIconsTest {
    @Test
    fun `全項目に対応するアイコンを返す`() {
        val expectedIcons =
            mapOf(
                OtherListItemType.AccessLocalNetworkPermission to MaterialSymbols.WIFI,
                OtherListItemType.RecordAudioPermission to MaterialSymbols.MIC,
                OtherListItemType.ServerIp to MaterialSymbols.COMPUTER,
                OtherListItemType.ConsoleIp to MaterialSymbols.SPORTS_ESPORTS,
                OtherListItemType.ShowLogs to MaterialSymbols.LIST_ALT,
                OtherListItemType.DeleteAllLogs to MaterialSymbols.DELETE_SWEEP,
                OtherListItemType.ResetAutoReadoutSettings to MaterialSymbols.RESTART_ALT,
                OtherListItemType.ResetManualReadoutSettings to MaterialSymbols.RESTART_ALT,
                OtherListItemType.Help to MaterialSymbols.HELP,
                OtherListItemType.GitHubRepository to MaterialSymbols.STAR,
                OtherListItemType.ReleasePage to MaterialSymbols.NEW_RELEASES,
                OtherListItemType.Feedback to MaterialSymbols.FEEDBACK,
                OtherListItemType.Support to MaterialSymbols.FAVORITE,
                OtherListItemType.License to MaterialSymbols.DESCRIPTION,
                OtherListItemType.DebugState to MaterialSymbols.CODE,
                OtherListItemType.Volume to MaterialSymbols.VOLUME_UP,
                OtherListItemType.VoiceSpeed to MaterialSymbols.SPEED,
                OtherListItemType.VoicePitch to MaterialSymbols.GRAPHIC_EQ,
                OtherListItemType.AndroidAudioUsage to MaterialSymbols.TUNE,
                OtherListItemType.ReadoutStartSound to ReadoutStartSoundSymbols.On,
                OtherListItemType.OverlayVisible to MaterialSymbols.LAYERS,
                OtherListItemType.OverlayTextSize to MaterialSymbols.FORMAT_SIZE,
                OtherListItemType.OverlayTextColor to MaterialSymbols.FORMAT_COLOR_TEXT,
                OtherListItemType.OverlayBackgroundOpacity to MaterialSymbols.OPACITY,
                OtherListItemType.MicrophoneCutQuietSound to MaterialSymbols.MIC_OFF,
                OtherListItemType.WakeWordHotkey to MaterialSymbols.KEYBOARD,
                OtherListItemType.KeepScreenOn to MaterialSymbols.BEDTIME_OFF,
                OtherListItemType.Theme to MaterialSymbols.BRIGHTNESS_HIGH,
                OtherListItemType.DynamicColor to MaterialSymbols.PALETTE,
                OtherListItemType.HapticFeedback to MaterialSymbols.VIBRATION,
                OtherListItemType.Startup to MaterialSymbols.POWER_SETTINGS_NEW,
                OtherListItemType.AutoSwitchSimulator to MaterialSymbols.SWAP_HORIZ,
                OtherListItemType.SharedMemoryPollingInterval to MaterialSymbols.TIMER,
                OtherListItemType.Voice to MaterialSymbols.RECORD_VOICE_OVER,
                OtherListItemType.TtsEngineMissing to MaterialSymbols.RECORD_VOICE_OVER,
                OtherListItemType.TtsLanguageDataMissing to MaterialSymbols.RECORD_VOICE_OVER,
                OtherListItemType.WindowsSpeechUnavailable to MaterialSymbols.RECORD_VOICE_OVER,
            )

        assertEquals(OtherListItemType.entries.toSet(), expectedIcons.keys)
        expectedIcons.forEach { (itemType, expectedIcon) ->
            assertEquals(expectedIcon, otherListItemLeadingSymbol(itemType), itemType.id)
        }
    }
}
