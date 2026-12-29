package kurou.kodriver.feature.otherlist

import kotlin.test.Test
import kotlin.test.assertEquals

class OtherListItemsTest {
    @Test
    fun `nonAndroidでは権限2項目とServerIpとKeepScreenOnとDynamicColorとHapticFeedbackを除いた全項目を定義順で返す`() {
        val items = buildOtherListItems()

        assertEquals(
            listOf(
                OtherListItemType.ConsoleIp,
                OtherListItemType.AutoSwitchSimulator,
                OtherListItemType.SharedMemoryPollingInterval,
                OtherListItemType.Voice,
                OtherListItemType.VoiceSpeed,
                OtherListItemType.VoicePitch,
                OtherListItemType.ReadoutStartSound,
                OtherListItemType.Volume,
                OtherListItemType.Theme,
                OtherListItemType.OverlayVisible,
                OtherListItemType.OverlayTextSize,
                OtherListItemType.OverlayTextColor,
                OtherListItemType.OverlayBackgroundOpacity,
                OtherListItemType.MicrophoneCutQuietSound,
                OtherListItemType.WakeWordHotkey,
                OtherListItemType.Startup,
                OtherListItemType.Help,
                OtherListItemType.GitHubRepository,
                OtherListItemType.ReleasePage,
                OtherListItemType.Feedback,
                OtherListItemType.Support,
                OtherListItemType.License,
                OtherListItemType.ShowLogs,
                OtherListItemType.ResetAutoReadoutSettings,
                OtherListItemType.ResetManualReadoutSettings,
                OtherListItemType.DeleteAllLogs,
            ),
            items,
        )
    }
}
