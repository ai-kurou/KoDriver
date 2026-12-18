@file:Suppress("FunctionNaming")

package kurou.kodriver.feature.otherlist

import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OtherListItemsTest {
    @Test
    fun `音声の用途を読み上げ開始音の前に含める`() {
        val items = buildOtherListItems()

        assertEquals(OtherListItemType.VoicePitch, items[items.indexOf(OtherListItemType.VoiceSpeed) + 1])
        assertEquals(OtherListItemType.AndroidAudioUsage, items[items.indexOf(OtherListItemType.VoicePitch) + 1])
        assertEquals(OtherListItemType.ReadoutStartSound, items[items.indexOf(OtherListItemType.AndroidAudioUsage) + 1])
    }

    @Test
    fun `読み上げ速度を読み上げ音声の直後に含める`() {
        val items = buildOtherListItems()

        assertEquals(OtherListItemType.VoiceSpeed, items[items.indexOf(OtherListItemType.Voice) + 1])
    }

    @Test
    fun `Androidではウェイクワードホットキーを一覧に含めない`() {
        assertFalse(buildOtherListItems().contains(OtherListItemType.WakeWordHotkey))
    }

    @Test
    fun `AndroidではAndroid向けTTS案内と読み上げ音声が一覧に含まれる`() {
        val items = buildOtherListItems()

        assertTrue(items.contains(OtherListItemType.TtsEngineMissing))
        assertTrue(items.contains(OtherListItemType.TtsLanguageDataMissing))
        assertFalse(items.contains(OtherListItemType.WindowsSpeechUnavailable))
        assertFalse(items.contains(OtherListItemType.OverlayTextColor))
        assertTrue(items.contains(OtherListItemType.Voice))
    }

    @Test
    fun `Android16以上ではオーバーレイ設定項目とStartupとDebugStateを除いた全項目を定義順で返す`() {
        val items = buildOtherListItems()

        assertEquals(
            listOf(
                OtherListItemType.AccessLocalNetworkPermission,
                OtherListItemType.ServerIp,
                OtherListItemType.ConsoleIp,
                OtherListItemType.AutoSwitchSimulator,
                OtherListItemType.TtsEngineMissing,
                OtherListItemType.TtsLanguageDataMissing,
                OtherListItemType.Voice,
                OtherListItemType.VoiceSpeed,
                OtherListItemType.VoicePitch,
                OtherListItemType.AndroidAudioUsage,
                OtherListItemType.ReadoutStartSound,
                OtherListItemType.Volume,
                OtherListItemType.KeepScreenOn,
                OtherListItemType.Theme,
                OtherListItemType.RecordAudioPermission,
                OtherListItemType.MicrophoneCutQuietSound,
                OtherListItemType.DynamicColor,
                OtherListItemType.HapticFeedback,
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class OtherListItemsAndroid15Test {
    @Test
    fun `Android16未満ではAccessLocalNetworkPermissionとオーバーレイ設定項目とStartupとDebugStateを除いた全項目を定義順で返す`() {
        val items = buildOtherListItems()

        assertEquals(
            listOf(
                OtherListItemType.ServerIp,
                OtherListItemType.ConsoleIp,
                OtherListItemType.AutoSwitchSimulator,
                OtherListItemType.TtsEngineMissing,
                OtherListItemType.TtsLanguageDataMissing,
                OtherListItemType.Voice,
                OtherListItemType.VoiceSpeed,
                OtherListItemType.VoicePitch,
                OtherListItemType.AndroidAudioUsage,
                OtherListItemType.ReadoutStartSound,
                OtherListItemType.Volume,
                OtherListItemType.KeepScreenOn,
                OtherListItemType.Theme,
                OtherListItemType.RecordAudioPermission,
                OtherListItemType.MicrophoneCutQuietSound,
                OtherListItemType.DynamicColor,
                OtherListItemType.HapticFeedback,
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [31])
class OtherListItemsAndroid12Test {
    @Test
    fun `Android12ちょうどではDynamicColorを含みAccessLocalNetworkPermissionを含まない`() {
        val items = buildOtherListItems()

        assertTrue(items.contains(OtherListItemType.DynamicColor))
        assertFalse(items.contains(OtherListItemType.AccessLocalNetworkPermission))
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class OtherListItemsAndroid11Test {
    @Test
    fun `Android12未満ではDynamicColorとAccessLocalNetworkPermissionとオーバーレイ設定項目とStartupとDebugStateを除いた全項目を定義順で返す`() {
        val items = buildOtherListItems()

        assertEquals(
            listOf(
                OtherListItemType.ServerIp,
                OtherListItemType.ConsoleIp,
                OtherListItemType.AutoSwitchSimulator,
                OtherListItemType.TtsEngineMissing,
                OtherListItemType.TtsLanguageDataMissing,
                OtherListItemType.Voice,
                OtherListItemType.VoiceSpeed,
                OtherListItemType.VoicePitch,
                OtherListItemType.AndroidAudioUsage,
                OtherListItemType.ReadoutStartSound,
                OtherListItemType.Volume,
                OtherListItemType.KeepScreenOn,
                OtherListItemType.Theme,
                OtherListItemType.RecordAudioPermission,
                OtherListItemType.MicrophoneCutQuietSound,
                OtherListItemType.HapticFeedback,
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
