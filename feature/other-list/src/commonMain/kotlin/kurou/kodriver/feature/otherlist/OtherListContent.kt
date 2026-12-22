package kurou.kodriver.feature.otherlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneExpansionAnchor
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldDestinationItem
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import kotlinx.coroutines.launch
import kurou.kodriver.core.designsystem.AppBackHandler
import kurou.kodriver.core.designsystem.KoDriverListPaneWidth
import kurou.kodriver.core.designsystem.KoDriverPaneBoundsAnimationSpec
import kurou.kodriver.core.designsystem.KoDriverPaneEnterTransition
import kurou.kodriver.core.designsystem.KoDriverPaneExitTransition
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.ScrollToTopEffect
import kurou.kodriver.core.designsystem.constrainToTabletopTopPane
import kurou.kodriver.core.designsystem.predictiveBackDetailPane
import kurou.kodriver.core.designsystem.shouldCollapseDetailPane
import kurou.kodriver.core.designsystem.takeUnlessHinged
import kurou.kodriver.core.designsystem.withoutAutoFocusOnCurrentDestination
import kurou.kodriver.feature.otherlist.generated.resources.Res
import kurou.kodriver.feature.otherlist.generated.resources.auto_readout_settings_reset_failure
import kurou.kodriver.feature.otherlist.generated.resources.auto_readout_settings_reset_success
import kurou.kodriver.feature.otherlist.generated.resources.manual_readout_settings_reset_failure
import kurou.kodriver.feature.otherlist.generated.resources.manual_readout_settings_reset_success
import kurou.kodriver.feature.otherlist.generated.resources.telemetry_log_reset_failure
import kurou.kodriver.feature.otherlist.generated.resources.telemetry_log_reset_success
import org.jetbrains.compose.resources.stringResource

@Suppress("LongParameterList", "CyclomaticComplexMethod")
private fun handleOtherItemClick(
    itemType: OtherListItemType,
    onItemSelected: (OtherListItemType) -> Unit,
    onResetClick: () -> Unit,
    onAutoReadoutSettingsResetClick: () -> Unit,
    onManualReadoutSettingsResetClick: () -> Unit,
    onOpenGitHubRepository: () -> Unit,
    onOpenReleasePage: () -> Unit,
    onRequestAccessLocalNetworkPermission: () -> Unit,
    onRequestRecordAudioPermission: () -> Unit,
    onOpenReadoutStartSoundDialog: () -> Unit,
    onOpenThemeDialog: () -> Unit,
    onOpenOverlayTextColorDialog: () -> Unit,
    onOpenOverlayTextSizeDialog: () -> Unit,
    onOpenWindowsSpeechSettings: () -> Unit,
    onOpenTtsEngineInPlayStore: () -> Unit,
) {
    when (itemType) {
        OtherListItemType.DeleteAllLogs -> onResetClick()

        OtherListItemType.ResetAutoReadoutSettings -> onAutoReadoutSettingsResetClick()

        OtherListItemType.ResetManualReadoutSettings -> onManualReadoutSettingsResetClick()

        OtherListItemType.OverlayTextColor -> onOpenOverlayTextColorDialog()

        OtherListItemType.ReadoutStartSound -> onOpenReadoutStartSoundDialog()

        OtherListItemType.Theme -> onOpenThemeDialog()

        OtherListItemType.OverlayTextSize -> onOpenOverlayTextSizeDialog()

        OtherListItemType.GitHubRepository -> onOpenGitHubRepository()

        OtherListItemType.ReleasePage -> onOpenReleasePage()

        OtherListItemType.AccessLocalNetworkPermission -> onRequestAccessLocalNetworkPermission()

        OtherListItemType.RecordAudioPermission -> onRequestRecordAudioPermission()

        OtherListItemType.TtsEngineMissing -> onOpenTtsEngineInPlayStore()

        OtherListItemType.WindowsSpeechUnavailable -> onOpenWindowsSpeechSettings()

        OtherListItemType.ShowLogs,
        OtherListItemType.ServerIp,
        OtherListItemType.ConsoleIp,
        OtherListItemType.Volume,
        OtherListItemType.Voice,
        OtherListItemType.VoiceSpeed,
        OtherListItemType.VoicePitch,
        OtherListItemType.AndroidAudioUsage,
        // TtsLanguageDataMissingはOtherListPane側でOS設定画面を直接開くため、ここには到達しない。
        OtherListItemType.TtsLanguageDataMissing,
        OtherListItemType.OverlayBackgroundOpacity,
        OtherListItemType.MicrophoneCutQuietSound,
        OtherListItemType.WakeWordHotkey,
        OtherListItemType.OverlayVisible,
        OtherListItemType.KeepScreenOn,
        OtherListItemType.DynamicColor,
        OtherListItemType.HapticFeedback,
        OtherListItemType.Startup,
        OtherListItemType.AutoSwitchSimulator,
        OtherListItemType.Feedback,
        OtherListItemType.Help,
        OtherListItemType.Support,
        OtherListItemType.License,
        OtherListItemType.DebugState,
        -> onItemSelected(itemType)
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
public fun OtherListContent(
    uiState: OtherListUiState,
    onItemSelected: (OtherListItemType) -> Unit,
    onResetClick: () -> Unit = {},
    onAutoReadoutSettingsResetClick: () -> Unit = {},
    onManualReadoutSettingsResetClick: () -> Unit = {},
    onResetConfirm: () -> Unit = {},
    onAutoReadoutSettingsResetConfirm: () -> Unit = {},
    onManualReadoutSettingsResetConfirm: () -> Unit = {},
    onResetDismiss: () -> Unit = {},
    onAutoReadoutSettingsResetDismiss: () -> Unit = {},
    onManualReadoutSettingsResetDismiss: () -> Unit = {},
    onResetResultConsumed: () -> Unit = {},
    onAutoReadoutSettingsResetResultConsumed: () -> Unit = {},
    onManualReadoutSettingsResetResultConsumed: () -> Unit = {},
    onOpenGitHubRepository: () -> Unit = {},
    onOpenReleasePage: () -> Unit = {},
    onRequestAccessLocalNetworkPermission: () -> Unit = {},
    onRequestRecordAudioPermission: () -> Unit = {},
    onOpenReadoutStartSoundDialog: () -> Unit = {},
    onOpenThemeDialog: () -> Unit = {},
    onOpenOverlayTextColorDialog: () -> Unit = {},
    onOpenOverlayTextSizeDialog: () -> Unit = {},
    onOpenWindowsSpeechSettings: () -> Unit = {},
    onOpenTtsEngineInPlayStore: () -> Unit = {},
    onOverlayVisibleChange: (Boolean) -> Unit = {},
    onKeepScreenOnChange: (Boolean) -> Unit = {},
    onDynamicColorEnabledChange: (Boolean) -> Unit = {},
    onHapticFeedbackEnabledChange: (Boolean) -> Unit = {},
    onStartupEnabledChange: (Boolean) -> Unit = {},
    onAutoSwitchSimulatorEnabledChange: (Boolean) -> Unit = {},
    onAppVersionTapped: () -> Unit = {},
    onStartAppUpdate: () -> Unit = {},
    onClearSelectedItem: () -> Unit,
    onFeedbackSelected: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
    snackbarEndPadding: Dp = 0.dp,
    scaffoldDirective: PaneScaffoldDirective = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2()),
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass,
    windowPosture: Posture = currentWindowAdaptiveInfoV2().windowPosture,
    backHandler: AppBackHandler = { _, _, _ -> },
    scrollToTopRequest: Int = 0,
    detailContent: @Composable (OtherListItemType, Boolean, () -> Unit, Long?, Long, (Long) -> Unit) -> Unit =
        { _, _, _, _, _, _ -> },
) {
    val navigator =
        rememberListDetailPaneScaffoldNavigator<Nothing>(
            scaffoldDirective =
                when {
                    uiState.selectedItem == null && scaffoldDirective.maxHorizontalPartitions > 1 -> {
                        scaffoldDirective.copy(maxHorizontalPartitions = 1)
                    }

                    uiState.selectedItem != null &&
                        windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> {
                        scaffoldDirective.copy(maxHorizontalPartitions = 2)
                    }

                    else -> {
                        scaffoldDirective
                    }
                },
            initialDestinationHistory =
                if (uiState.selectedItem != null) {
                    listOf(
                        ThreePaneScaffoldDestinationItem(ListDetailPaneScaffoldRole.List),
                        ThreePaneScaffoldDestinationItem(ListDetailPaneScaffoldRole.Detail),
                    )
                } else {
                    listOf(ThreePaneScaffoldDestinationItem(ListDetailPaneScaffoldRole.List))
                },
        )
    val scope = rememberCoroutineScope()
    // 詳細を閉じて一覧へ戻ったとき、直前に開いた行へフォーカスを戻すために、開いた項目のキーを覚えておく
    var lastOpenedItemKey by remember { mutableStateOf<String?>(null) }
    // 詳細を閉じるときの退出フェードの間も詳細を描画し続けるため、直前に開いた項目を覚えておく
    var lastSelectedItem by remember { mutableStateOf<OtherListItemType?>(null) }
    // 退出フェード中に添付ログIDが先にクリアされて表示が変わらないよう、選択中の値も覚えておく
    var lastFeedbackTelemetryLogId by remember { mutableStateOf<Long?>(null) }
    uiState.selectedItem?.let {
        lastSelectedItem = it
        lastFeedbackTelemetryLogId = uiState.selectedFeedbackTelemetryLogId
    }
    var predictiveBackProgress by remember { mutableFloatStateOf(0f) }
    val navigateBack = {
        predictiveBackProgress = 0f
        scope.launch { navigator.navigateBack() }
        onClearSelectedItem()
        Unit
    }
    val paneExpansionState =
        rememberPaneExpansionState(
            anchors = listOf(PaneExpansionAnchor.Offset.fromStart(KoDriverListPaneWidth)),
            initialAnchoredIndex = 0,
        )

    LaunchedEffect(uiState.selectedItem) {
        navigator.navigateTo(
            if (uiState.selectedItem != null) ListDetailPaneScaffoldRole.Detail else ListDetailPaneScaffoldRole.List,
        )
    }

    // テーブルトップ姿勢や、縦ヒンジが完全には平らに開いていない姿勢では、
    // detailPaneを表示する幅が確保できず潰れて表示されてしまうため、
    // listPaneの選択を解除して一覧のみの表示に戻す。
    val currentOnClearSelectedItem by rememberUpdatedState(onClearSelectedItem)
    SideEffect(windowPosture.shouldCollapseDetailPane) {
        if (windowPosture.shouldCollapseDetailPane) {
            currentOnClearSelectedItem()
        }
    }

    backHandler(navigator.canNavigateBack(), { predictiveBackProgress = it }) { navigateBack() }

    val snackbarHostState = remember { SnackbarHostState() }
    OtherResetEffects(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onResetConfirm = onResetConfirm,
        onResetDismiss = onResetDismiss,
        onResetResultConsumed = onResetResultConsumed,
    )
    OtherAutoReadoutSettingsResetEffects(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAutoReadoutSettingsResetConfirm = onAutoReadoutSettingsResetConfirm,
        onAutoReadoutSettingsResetDismiss = onAutoReadoutSettingsResetDismiss,
        onAutoReadoutSettingsResetResultConsumed = onAutoReadoutSettingsResetResultConsumed,
    )
    OtherManualReadoutSettingsResetEffects(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onManualReadoutSettingsResetConfirm = onManualReadoutSettingsResetConfirm,
        onManualReadoutSettingsResetDismiss = onManualReadoutSettingsResetDismiss,
        onManualReadoutSettingsResetResultConsumed = onManualReadoutSettingsResetResultConsumed,
    )

    // 一覧ペインの中で実行すると、詳細から戻ってペインが再び合成されるたびに過去のリクエスト値で再実行され、最上部へ戻ってしまう
    val listState = rememberLazyListState()
    ScrollToTopEffect(scrollToTopRequest = scrollToTopRequest) {
        listState.animateScrollToItem(0)
    }

    Box(modifier = modifier) {
        ListDetailPaneScaffold(
            directive = navigator.scaffoldDirective.withoutAutoFocusOnCurrentDestination(),
            scaffoldState = navigator.scaffoldState,
            paneExpansionState = paneExpansionState.takeUnlessHinged(navigator.scaffoldDirective),
            paneExpansionDragHandle = { VerticalDivider() },
            modifier = Modifier.constrainToTabletopTopPane(windowPosture),
            listPane = {
                AnimatedPane(
                    enterTransition = KoDriverPaneEnterTransition,
                    exitTransition = KoDriverPaneExitTransition,
                    boundsAnimationSpec = KoDriverPaneBoundsAnimationSpec,
                ) {
                    OtherListPane(
                        uiState = uiState,
                        onOverlayVisibleChange = onOverlayVisibleChange,
                        onKeepScreenOnChange = onKeepScreenOnChange,
                        onDynamicColorEnabledChange = onDynamicColorEnabledChange,
                        onHapticFeedbackEnabledChange = onHapticFeedbackEnabledChange,
                        onStartupEnabledChange = onStartupEnabledChange,
                        onAutoSwitchSimulatorEnabledChange = onAutoSwitchSimulatorEnabledChange,
                        onAppVersionTapped = onAppVersionTapped,
                        onStartAppUpdate = onStartAppUpdate,
                        restoreFocusItemKey = lastOpenedItemKey.takeIf { uiState.selectedItem == null },
                        onFocusRestored = { lastOpenedItemKey = null },
                        onItemClick = { itemType ->
                            handleOtherItemClick(
                                itemType = itemType,
                                onItemSelected = {
                                    lastOpenedItemKey = it.id
                                    onItemSelected(it)
                                },
                                onResetClick = onResetClick,
                                onAutoReadoutSettingsResetClick = onAutoReadoutSettingsResetClick,
                                onManualReadoutSettingsResetClick = onManualReadoutSettingsResetClick,
                                onOpenGitHubRepository = onOpenGitHubRepository,
                                onOpenReleasePage = onOpenReleasePage,
                                onRequestAccessLocalNetworkPermission = onRequestAccessLocalNetworkPermission,
                                onRequestRecordAudioPermission = onRequestRecordAudioPermission,
                                onOpenReadoutStartSoundDialog = onOpenReadoutStartSoundDialog,
                                onOpenThemeDialog = onOpenThemeDialog,
                                onOpenOverlayTextColorDialog = onOpenOverlayTextColorDialog,
                                onOpenOverlayTextSizeDialog = onOpenOverlayTextSizeDialog,
                                onOpenWindowsSpeechSettings = onOpenWindowsSpeechSettings,
                                onOpenTtsEngineInPlayStore = onOpenTtsEngineInPlayStore,
                            )
                        },
                        listState = listState,
                    )
                }
            },
            detailPane = {
                (uiState.selectedItem ?: lastSelectedItem)?.let { selectedItem ->
                    AnimatedPane(
                        enterTransition = KoDriverPaneEnterTransition,
                        exitTransition = KoDriverPaneExitTransition,
                        boundsAnimationSpec = KoDriverPaneBoundsAnimationSpec,
                    ) {
                        Box(modifier = Modifier.predictiveBackDetailPane(predictiveBackProgress)) {
                            detailContent(
                                selectedItem,
                                navigator.canNavigateBack(),
                                navigateBack,
                                lastFeedbackTelemetryLogId,
                                uiState.feedbackAttachRequestId,
                                onFeedbackSelected,
                            )
                        }
                    }
                }
            },
        )
        SnackbarHost(
            hostState = snackbarHostState,
            // 右下の音声認識のチップなどに隠れないよう、呼び出し側が指定した幅だけ右端を空ける
            modifier = Modifier.align(Alignment.BottomCenter).padding(end = snackbarEndPadding),
        )
    }
}

@Composable
private fun OtherResetEffects(
    uiState: OtherListUiState,
    snackbarHostState: SnackbarHostState,
    onResetConfirm: () -> Unit,
    onResetDismiss: () -> Unit,
    onResetResultConsumed: () -> Unit,
) {
    val successMessage = stringResource(Res.string.telemetry_log_reset_success)
    val failureMessage = stringResource(Res.string.telemetry_log_reset_failure)
    val currentOnResetResultConsumed by rememberUpdatedState(onResetResultConsumed)
    // タブ切り替えでスナックバー表示中にLaunchedEffectが中断されると結果が残り、戻った時に再表示されるため、離脱時に消費する。
    DisposableEffect(Unit) {
        onDispose { currentOnResetResultConsumed() }
    }
    LaunchedEffect(uiState.reset.status) {
        val message =
            when (uiState.reset.status) {
                ResetStatus.Succeeded -> successMessage
                ResetStatus.Failed -> failureMessage
                ResetStatus.Idle, ResetStatus.Confirming, ResetStatus.Resetting -> return@LaunchedEffect
            }
        snackbarHostState.showSnackbar(message)
        currentOnResetResultConsumed()
    }
    if (uiState.reset.showResetConfirmDialog) {
        TelemetryLogResetConfirmDialog(onConfirm = onResetConfirm, onDismiss = onResetDismiss)
    }
}

@Composable
private fun OtherAutoReadoutSettingsResetEffects(
    uiState: OtherListUiState,
    snackbarHostState: SnackbarHostState,
    onAutoReadoutSettingsResetConfirm: () -> Unit,
    onAutoReadoutSettingsResetDismiss: () -> Unit,
    onAutoReadoutSettingsResetResultConsumed: () -> Unit,
) {
    val successMessage = stringResource(Res.string.auto_readout_settings_reset_success)
    val failureMessage = stringResource(Res.string.auto_readout_settings_reset_failure)
    val currentOnResetResultConsumed by rememberUpdatedState(onAutoReadoutSettingsResetResultConsumed)
    // タブ切り替えでスナックバー表示中にLaunchedEffectが中断されると結果が残り、戻った時に再表示されるため、離脱時に消費する。
    DisposableEffect(Unit) {
        onDispose { currentOnResetResultConsumed() }
    }
    LaunchedEffect(uiState.autoReadoutSettingsReset.status) {
        val message =
            when (uiState.autoReadoutSettingsReset.status) {
                ResetStatus.Succeeded -> successMessage
                ResetStatus.Failed -> failureMessage
                ResetStatus.Idle, ResetStatus.Confirming, ResetStatus.Resetting -> return@LaunchedEffect
            }
        snackbarHostState.showSnackbar(message)
        currentOnResetResultConsumed()
    }
    if (uiState.autoReadoutSettingsReset.showResetConfirmDialog) {
        AutoReadoutSettingsResetConfirmDialog(
            onConfirm = onAutoReadoutSettingsResetConfirm,
            onDismiss = onAutoReadoutSettingsResetDismiss,
        )
    }
}

@Composable
private fun OtherManualReadoutSettingsResetEffects(
    uiState: OtherListUiState,
    snackbarHostState: SnackbarHostState,
    onManualReadoutSettingsResetConfirm: () -> Unit,
    onManualReadoutSettingsResetDismiss: () -> Unit,
    onManualReadoutSettingsResetResultConsumed: () -> Unit,
) {
    val successMessage = stringResource(Res.string.manual_readout_settings_reset_success)
    val failureMessage = stringResource(Res.string.manual_readout_settings_reset_failure)
    val currentOnResetResultConsumed by rememberUpdatedState(onManualReadoutSettingsResetResultConsumed)
    // タブ切り替えでスナックバー表示中にLaunchedEffectが中断されると結果が残り、戻った時に再表示されるため、離脱時に消費する。
    DisposableEffect(Unit) {
        onDispose { currentOnResetResultConsumed() }
    }
    LaunchedEffect(uiState.manualReadoutSettingsReset.status) {
        val message =
            when (uiState.manualReadoutSettingsReset.status) {
                ResetStatus.Succeeded -> successMessage
                ResetStatus.Failed -> failureMessage
                ResetStatus.Idle, ResetStatus.Confirming, ResetStatus.Resetting -> return@LaunchedEffect
            }
        snackbarHostState.showSnackbar(message)
        currentOnResetResultConsumed()
    }
    if (uiState.manualReadoutSettingsReset.showResetConfirmDialog) {
        ManualReadoutSettingsResetConfirmDialog(
            onConfirm = onManualReadoutSettingsResetConfirm,
            onDismiss = onManualReadoutSettingsResetDismiss,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OtherListContentPreview() {
    KoDriverTheme {
        OtherListContent(
            uiState = OtherListUiState(),
            onItemSelected = {},
            onClearSelectedItem = {},
        )
    }
}
