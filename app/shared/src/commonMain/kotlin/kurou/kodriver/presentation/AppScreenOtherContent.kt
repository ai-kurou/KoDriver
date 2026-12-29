package kurou.kodriver.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kurou.kodriver.feature.acewindowsdebugstatedetail.AceWindowsDebugStateDetailPane
import kurou.kodriver.feature.acrwindowsdebugstatedetail.AcrWindowsDebugStateDetailPane
import kurou.kodriver.feature.gt7ps5debugstatedetail.Gt7Ps5DebugStateDetailPane
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.IracingWindowsDebugStateDetailPane
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.LmuWindowsDebugStateDetailPane
import kurou.kodriver.feature.otherandroidaudiousagedetail.OtherAndroidAudioUsageDetailPane
import kurou.kodriver.feature.otherconsoleipdetail.OtherConsoleIpDetailPane
import kurou.kodriver.feature.otherfeedbackdetail.OtherFeedbackDetailPane
import kurou.kodriver.feature.otherhelpdetail.OtherHelpDetailPane
import kurou.kodriver.feature.otherlicensedetail.OtherLicenseDetailPane
import kurou.kodriver.feature.otherlist.OtherListItemType
import kurou.kodriver.feature.otherlogdetail.OtherLogDetailContent
import kurou.kodriver.feature.otherloglist.OtherLogListPaneHost
import kurou.kodriver.feature.othermicrophonecutquietsounddetail.OtherMicrophoneCutQuietSoundDetailPane
import kurou.kodriver.feature.otheroverlaybackgroundopacitydetail.OtherOverlayBackgroundOpacityDetailPane
import kurou.kodriver.feature.otheroverlaytextcolordetail.OtherOverlayTextColorDetailDialog
import kurou.kodriver.feature.otheroverlaytextsizedetail.OtherOverlayTextSizeDetailDialog
import kurou.kodriver.feature.otherreadoutstartsounddetail.OtherReadoutStartSoundDetailDialog
import kurou.kodriver.feature.otherserveripdetail.OtherServerIpDetailPane
import kurou.kodriver.feature.othersharedmemorypollingintervaldetail.OtherSharedMemoryPollingIntervalDetailPane
import kurou.kodriver.feature.othersupportdetail.OtherSupportDetailPane
import kurou.kodriver.feature.otherthemedetail.OtherThemeDetailDialog
import kurou.kodriver.feature.otherwakewordhotkeydetail.OtherWakeWordHotkeyDetailPane

/**
 * `:core:domain` の `Simulator.LmuWindows.id` と一致させる、初期選択シミュレーターの ID。
 * app:shared は `:core:domain` に依存しないため、Preview / デフォルト値用にリテラルで保持する。
 */
internal enum class AppSimulator(
    val id: String,
) {
    LmuWindows("lmu_windows"),
    Gt7Ps5("gt7_ps5"),
    AceWindows("ace_windows"),
    AcrWindows("acr_windows"),
    IracingWindows("iracing_windows"),
    ;

    companion object {
        /** 未知の ID は null を返す。 */
        fun fromId(id: String): AppSimulator? = entries.firstOrNull { it.id == id }
    }
}

internal enum class DebugStateDetailType { LMU_WINDOWS, GT7_PS5, ACE_WINDOWS, ACR_WINDOWS, IRACING_WINDOWS, UNKNOWN }

internal fun debugStateDetailType(selectedSimulatorId: String): DebugStateDetailType =
    when (AppSimulator.fromId(selectedSimulatorId)) {
        AppSimulator.LmuWindows -> DebugStateDetailType.LMU_WINDOWS
        AppSimulator.Gt7Ps5 -> DebugStateDetailType.GT7_PS5
        AppSimulator.AceWindows -> DebugStateDetailType.ACE_WINDOWS
        AppSimulator.AcrWindows -> DebugStateDetailType.ACR_WINDOWS
        AppSimulator.IracingWindows -> DebugStateDetailType.IRACING_WINDOWS
        null -> DebugStateDetailType.UNKNOWN
    }

@Composable
internal fun DebugStateDetailPane(
    selectedSimulatorId: String,
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    lmuWindowsPane: @Composable (canNavigateBack: Boolean, onBack: () -> Unit) -> Unit = { canBack, back ->
        LmuWindowsDebugStateDetailPane(canBack, back)
    },
    gt7Ps5Pane: @Composable (canNavigateBack: Boolean, onBack: () -> Unit) -> Unit = { canBack, back ->
        Gt7Ps5DebugStateDetailPane(canBack, back)
    },
    aceWindowsPane: @Composable (canNavigateBack: Boolean, onBack: () -> Unit) -> Unit = { canBack, back ->
        AceWindowsDebugStateDetailPane(canBack, back)
    },
    acrWindowsPane: @Composable (canNavigateBack: Boolean, onBack: () -> Unit) -> Unit = { canBack, back ->
        AcrWindowsDebugStateDetailPane(canBack, back)
    },
    iracingWindowsPane: @Composable (canNavigateBack: Boolean, onBack: () -> Unit) -> Unit = { canBack, back ->
        IracingWindowsDebugStateDetailPane(canBack, back)
    },
) {
    when (debugStateDetailType(selectedSimulatorId)) {
        DebugStateDetailType.LMU_WINDOWS -> lmuWindowsPane(canNavigateBack, onBack)
        DebugStateDetailType.GT7_PS5 -> gt7Ps5Pane(canNavigateBack, onBack)
        DebugStateDetailType.ACE_WINDOWS -> aceWindowsPane(canNavigateBack, onBack)
        DebugStateDetailType.ACR_WINDOWS -> acrWindowsPane(canNavigateBack, onBack)
        DebugStateDetailType.IRACING_WINDOWS -> iracingWindowsPane(canNavigateBack, onBack)
        DebugStateDetailType.UNKNOWN -> Unit
    }
}

/** 「その他」タブで同時に開けるダイアログは1つだけなので、種別を1つの状態で持つ。 */
internal enum class OtherDialog { ReadoutStartSound, Theme, OverlayTextColor, OverlayTextSize }

@Composable
internal fun DefaultOtherContent(
    selectedSimulatorId: String,
    backHandler: AppBackHandler,
    scrollToTopRequest: Int,
) {
    var openDialog by rememberSaveable { mutableStateOf<OtherDialog?>(null) }
    val dismissDialog = { openDialog = null }
    when (openDialog) {
        OtherDialog.ReadoutStartSound -> {
            OtherReadoutStartSoundDetailDialog(simulatorId = selectedSimulatorId, onDismiss = dismissDialog)
        }

        OtherDialog.Theme -> {
            OtherThemeDetailDialog(onDismiss = dismissDialog)
        }

        OtherDialog.OverlayTextColor -> {
            OtherOverlayTextColorDetailDialog(onDismiss = dismissDialog)
        }

        OtherDialog.OverlayTextSize -> {
            OtherOverlayTextSizeDetailDialog(onDismiss = dismissDialog)
        }

        null -> {}
    }
    OtherContent(
        backHandler = backHandler,
        scrollToTopRequest = scrollToTopRequest,
        onOpenReadoutStartSoundDialog = { openDialog = OtherDialog.ReadoutStartSound },
        onOpenThemeDialog = { openDialog = OtherDialog.Theme },
        onOpenOverlayTextColorDialog = { openDialog = OtherDialog.OverlayTextColor },
        onOpenOverlayTextSizeDialog = { openDialog = OtherDialog.OverlayTextSize },
        detailContent = {
            itemType,
            canNavigateBack,
            onBack,
            feedbackTelemetryLogId,
            feedbackAttachRequestId,
            onFeedbackSelected,
            ->
            DefaultOtherDetailContent(
                itemType = itemType,
                selectedSimulatorId = selectedSimulatorId,
                canNavigateBack = canNavigateBack,
                onBack = onBack,
                feedbackTelemetryLogId = feedbackTelemetryLogId,
                feedbackAttachRequestId = feedbackAttachRequestId,
                onFeedbackSelected = onFeedbackSelected,
            )
        },
    )
}

@Suppress("CyclomaticComplexMethod")
@Composable
internal fun DefaultOtherDetailContent(
    itemType: OtherListItemType,
    selectedSimulatorId: String,
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    feedbackTelemetryLogId: Long?,
    feedbackAttachRequestId: Long,
    onFeedbackSelected: (Long) -> Unit = {},
) {
    when (itemType) {
        OtherListItemType.ServerIp -> {
            OtherServerIpDetailPane(canNavigateBack, onBack)
        }

        OtherListItemType.ConsoleIp -> {
            OtherConsoleIpDetailPane(canNavigateBack, onBack)
        }

        OtherListItemType.Volume,
        OtherListItemType.Voice,
        OtherListItemType.VoiceSpeed,
        OtherListItemType.VoicePitch,
        -> {
            OtherReadoutSettingsDetailPane(itemType, canNavigateBack, onBack)
        }

        OtherListItemType.OverlayBackgroundOpacity -> {
            OtherOverlayBackgroundOpacityDetailPane(canNavigateBack, onBack)
        }

        OtherListItemType.MicrophoneCutQuietSound -> {
            OtherMicrophoneCutQuietSoundDetailPane(canNavigateBack, onBack)
        }

        OtherListItemType.SharedMemoryPollingInterval -> {
            OtherSharedMemoryPollingIntervalDetailPane(canNavigateBack, onBack)
        }

        OtherListItemType.WakeWordHotkey -> {
            OtherWakeWordHotkeyDetailPane(canNavigateBack, onBack)
        }

        OtherListItemType.Help -> {
            OtherHelpDetailPane(canNavigateBack, onBack)
        }

        OtherListItemType.Support -> {
            OtherSupportDetailPane(canNavigateBack, onBack)
        }

        OtherListItemType.License -> {
            OtherLicenseDetailPane(canNavigateBack, onBack)
        }

        OtherListItemType.Feedback -> {
            OtherFeedbackDetailPane(
                canNavigateBack,
                onBack,
                telemetryLogId = feedbackTelemetryLogId,
                telemetryLogAttachRequestId = feedbackAttachRequestId,
            )
        }

        OtherListItemType.ShowLogs -> {
            OtherLogListPaneHost(
                canNavigateBack = canNavigateBack,
                onBack = onBack,
                onFeedbackClick = onFeedbackSelected,
                detailContent = { id -> OtherLogDetailContent(id = id) },
            )
        }

        OtherListItemType.DebugState -> {
            DebugStateDetailPane(selectedSimulatorId, canNavigateBack, onBack)
        }

        OtherListItemType.AndroidAudioUsage -> {
            OtherAndroidAudioUsageDetailPane(canNavigateBack, onBack)
        }

        OtherListItemType.DeleteAllLogs,
        OtherListItemType.ResetAutoReadoutSettings,
        OtherListItemType.ResetManualReadoutSettings,
        OtherListItemType.OverlayTextColor,
        OtherListItemType.OverlayVisible,
        OtherListItemType.KeepScreenOn,
        OtherListItemType.ReadoutStartSound,
        OtherListItemType.Theme,
        OtherListItemType.OverlayTextSize,
        OtherListItemType.DynamicColor,
        OtherListItemType.HapticFeedback,
        OtherListItemType.Startup,
        OtherListItemType.AutoSwitchSimulator,
        OtherListItemType.GitHubRepository,
        OtherListItemType.ReleasePage,
        OtherListItemType.AccessLocalNetworkPermission,
        OtherListItemType.RecordAudioPermission,
        OtherListItemType.TtsEngineMissing,
        OtherListItemType.TtsLanguageDataMissing,
        OtherListItemType.WindowsSpeechUnavailable,
        -> {
        }
    }
}
