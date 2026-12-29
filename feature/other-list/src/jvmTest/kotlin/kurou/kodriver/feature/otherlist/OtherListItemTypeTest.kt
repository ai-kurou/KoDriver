package kurou.kodriver.feature.otherlist

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class OtherListItemTypeTest {
    @Test
    fun `データログは情報の後ろにあり削除と初期化の項目が所属する`() {
        assertEquals(
            listOf(
                OtherListSection.ConnectionSettings,
                OtherListSection.ReadoutSettings,
                OtherListSection.OverlaySettings,
                OtherListSection.MicrophoneSettings,
                OtherListSection.AppSettings,
                OtherListSection.Information,
                OtherListSection.DataLog,
            ),
            otherListSections,
        )
        assertEquals(
            listOf(
                OtherListItemType.ShowLogs,
                OtherListItemType.ResetAutoReadoutSettings,
                OtherListItemType.ResetManualReadoutSettings,
                OtherListItemType.DeleteAllLogs,
            ),
            OtherListItemType.entries.filter { it.section() == OtherListSection.DataLog },
        )
    }

    @Test
    fun `存在するidを渡すと対応するOtherListItemTypeを返す`() {
        assertEquals("reset_auto_readout_settings", OtherListItemType.ResetAutoReadoutSettings.id)
        assertEquals(
            OtherListItemType.ResetAutoReadoutSettings,
            OtherListItemType.fromId("reset_auto_readout_settings"),
        )
        assertEquals("reset_manual_readout_settings", OtherListItemType.ResetManualReadoutSettings.id)
        assertEquals(
            OtherListItemType.ResetManualReadoutSettings,
            OtherListItemType.fromId("reset_manual_readout_settings"),
        )
        assertEquals("show_logs", OtherListItemType.ShowLogs.id)
        assertEquals(OtherListItemType.ShowLogs, OtherListItemType.fromId("show_logs"))
        assertEquals("delete_all_logs", OtherListItemType.DeleteAllLogs.id)
        assertEquals(OtherListItemType.DeleteAllLogs, OtherListItemType.fromId("delete_all_logs"))
        assertEquals("overlay_text_color", OtherListItemType.OverlayTextColor.id)
        assertEquals(OtherListItemType.OverlayTextColor, OtherListItemType.fromId("overlay_text_color"))
        assertEquals(OtherListItemType.Volume, OtherListItemType.fromId("volume"))
        assertEquals(OtherListItemType.Voice, OtherListItemType.fromId("voice"))
        assertEquals(OtherListItemType.VoiceSpeed, OtherListItemType.fromId("voice_speed"))
        assertEquals(OtherListItemType.VoicePitch, OtherListItemType.fromId("voice_pitch"))
        assertEquals(OtherListItemType.AndroidAudioUsage, OtherListItemType.fromId("android_audio_usage"))
    }

    @Test
    fun `存在しないidを渡すとnullを返す`() {
        assertNull(OtherListItemType.fromId("unknown"))
    }

    @Test
    fun `全項目のidは一意で種別に復元できる`() {
        assertEquals(
            OtherListItemType.entries.size,
            OtherListItemType.entries
                .map { it.id }
                .distinct()
                .size,
        )
        OtherListItemType.entries.forEach { assertEquals(it, OtherListItemType.fromId(it.id)) }
    }

    @Test
    fun `entriesは宣言順で返す`() {
        assertEquals(
            listOf(
                OtherListItemType.AccessLocalNetworkPermission,
                OtherListItemType.ServerIp,
                OtherListItemType.ConsoleIp,
                OtherListItemType.AutoSwitchSimulator,
                OtherListItemType.SharedMemoryPollingInterval,
                OtherListItemType.TtsEngineMissing,
                OtherListItemType.TtsLanguageDataMissing,
                OtherListItemType.WindowsSpeechUnavailable,
                OtherListItemType.Voice,
                OtherListItemType.VoiceSpeed,
                OtherListItemType.VoicePitch,
                OtherListItemType.AndroidAudioUsage,
                OtherListItemType.ReadoutStartSound,
                OtherListItemType.Volume,
                OtherListItemType.KeepScreenOn,
                OtherListItemType.Theme,
                OtherListItemType.OverlayVisible,
                OtherListItemType.OverlayTextSize,
                OtherListItemType.OverlayTextColor,
                OtherListItemType.OverlayBackgroundOpacity,
                OtherListItemType.RecordAudioPermission,
                OtherListItemType.MicrophoneCutQuietSound,
                OtherListItemType.WakeWordHotkey,
                OtherListItemType.DynamicColor,
                OtherListItemType.HapticFeedback,
                OtherListItemType.Startup,
                OtherListItemType.Help,
                OtherListItemType.GitHubRepository,
                OtherListItemType.ReleasePage,
                OtherListItemType.Feedback,
                OtherListItemType.Support,
                OtherListItemType.License,
                OtherListItemType.DebugState,
                OtherListItemType.ShowLogs,
                OtherListItemType.ResetAutoReadoutSettings,
                OtherListItemType.ResetManualReadoutSettings,
                OtherListItemType.DeleteAllLogs,
            ),
            OtherListItemType.entries,
        )
    }

    @Test
    fun `シミュレーターの自動切り替えは接続設定セクションに表示する`() {
        assertEquals(OtherListSection.ConnectionSettings, OtherListItemType.AutoSwitchSimulator.section())
        assertEquals(
            setOf(
                OtherListItemType.AccessLocalNetworkPermission,
                OtherListItemType.ServerIp,
                OtherListItemType.ConsoleIp,
                OtherListItemType.AutoSwitchSimulator,
                OtherListItemType.SharedMemoryPollingInterval,
            ),
            OtherListItemType.entries.filterIsInstance<OtherListItemType.ConnectionSettings>().toSet(),
        )
    }

    @Test
    fun `破壊的操作の項目だけがisDestructiveになる`() {
        assertEquals(
            setOf(
                OtherListItemType.ResetAutoReadoutSettings,
                OtherListItemType.ResetManualReadoutSettings,
                OtherListItemType.DeleteAllLogs,
            ),
            OtherListItemType.entries.filter { it.isDestructive() }.toSet(),
        )
    }

    @Test
    fun `リリース済みのidは永続化の後方互換のため全て維持される`() {
        // 永続化された id の後方互換契約。項目の追加では変更不要で、既存 id の変更・削除でだけ失敗する。
        val releasedIds =
            setOf(
                "access_local_network_permission",
                "server_ip",
                "console_ip",
                "volume",
                "tts_engine_missing",
                "tts_language_data_missing",
                "windows_speech_unavailable",
                "keep_screen_on",
                "readout_start_sound",
                "voice",
                "voice_speed",
                "voice_pitch",
                "android_audio_usage",
                "theme",
                "overlay_visible",
                "overlay_text_size",
                "overlay_text_color",
                "overlay_background_opacity",
                "dynamic_color",
                "haptic_feedback",
                "startup",
                "reset_auto_readout_settings",
                "reset_manual_readout_settings",
                "delete_all_logs",
                "github_repository",
                "release_page",
                "feedback",
                "support",
                "license",
                "debug_state",
            )

        assertEquals(emptySet(), releasedIds - OtherListItemType.entries.map { it.id }.toSet())
    }

    @Test
    fun `ReadoutSettingsには対応する9項目だけが所属する`() {
        assertEquals(
            setOf(
                OtherListItemType.Volume,
                OtherListItemType.Voice,
                OtherListItemType.VoiceSpeed,
                OtherListItemType.VoicePitch,
                OtherListItemType.AndroidAudioUsage,
                OtherListItemType.ReadoutStartSound,
                OtherListItemType.TtsEngineMissing,
                OtherListItemType.TtsLanguageDataMissing,
                OtherListItemType.WindowsSpeechUnavailable,
            ),
            OtherListItemType.entries.filterIsInstance<OtherListItemType.ReadoutSettings>().toSet(),
        )
    }

    @Test
    fun `OverlaySettingsには対応する4項目だけが所属する`() {
        assertEquals(
            setOf(
                OtherListItemType.OverlayVisible,
                OtherListItemType.OverlayTextSize,
                OtherListItemType.OverlayTextColor,
                OtherListItemType.OverlayBackgroundOpacity,
            ),
            OtherListItemType.entries.filterIsInstance<OtherListItemType.OverlaySettings>().toSet(),
        )
    }

    @Test
    fun `MicrophoneSettingsにはマイクの権限と小さい音をカットとウェイクワードホットキーが所属しマイク設定セクションに表示する`() {
        assertEquals(
            setOf(
                OtherListItemType.RecordAudioPermission,
                OtherListItemType.MicrophoneCutQuietSound,
                OtherListItemType.WakeWordHotkey,
            ),
            OtherListItemType.entries.filterIsInstance<OtherListItemType.MicrophoneSettings>().toSet(),
        )
        assertEquals(OtherListSection.MicrophoneSettings, OtherListItemType.RecordAudioPermission.section())
        assertEquals("record_audio_permission", OtherListItemType.RecordAudioPermission.id)
        assertEquals(
            OtherListItemType.RecordAudioPermission,
            OtherListItemType.fromId("record_audio_permission"),
        )
        assertEquals(OtherListSection.MicrophoneSettings, OtherListItemType.MicrophoneCutQuietSound.section())
        assertEquals("microphone_cut_quiet_sound", OtherListItemType.MicrophoneCutQuietSound.id)
        assertEquals(
            OtherListItemType.MicrophoneCutQuietSound,
            OtherListItemType.fromId("microphone_cut_quiet_sound"),
        )
        assertEquals(OtherListSection.MicrophoneSettings, OtherListItemType.WakeWordHotkey.section())
        assertEquals("wake_word_hotkey", OtherListItemType.WakeWordHotkey.id)
        assertEquals(
            OtherListItemType.WakeWordHotkey,
            OtherListItemType.fromId("wake_word_hotkey"),
        )
    }

    @Test
    fun `AppSettingsには対応する5項目だけが所属する`() {
        assertEquals(
            setOf(
                OtherListItemType.KeepScreenOn,
                OtherListItemType.Theme,
                OtherListItemType.DynamicColor,
                OtherListItemType.HapticFeedback,
                OtherListItemType.Startup,
            ),
            OtherListItemType.entries.filterIsInstance<OtherListItemType.AppSettings>().toSet(),
        )
    }

    @Test
    fun `entriesはOtherListItemTypeに宣言された全てのdata objectを含む`() {
        val declaredObjects =
            OtherListItemType::class.java.declaredClasses
                .filterNot { it.isInterface }
                .mapNotNull { runCatching { it.getField("INSTANCE").get(null) }.getOrNull() }
                .filterIsInstance<OtherListItemType>()

        assertEquals(declaredObjects.toSet(), OtherListItemType.entries.toSet())
        assertEquals(declaredObjects.size, OtherListItemType.entries.size)
    }
}
