package kurou.kodriver.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import kurou.kodriver.app.shared.generated.resources.Res
import kurou.kodriver.app.shared.generated.resources.banner_access_local_network_permission_required
import kurou.kodriver.feature.autoreadoutlist.AceWindowsAutoReadoutListItemType
import kurou.kodriver.feature.autoreadoutlist.AcrWindowsAutoReadoutListItemType
import kurou.kodriver.feature.autoreadoutlist.AutoReadoutContent
import kurou.kodriver.feature.autoreadoutlist.AutoReadoutListItemType
import kurou.kodriver.feature.autoreadoutlist.AutoReadoutListViewModel
import kurou.kodriver.feature.autoreadoutlist.Gt7Ps5AutoReadoutListItemType
import kurou.kodriver.feature.autoreadoutlist.IracingWindowsAutoReadoutListItemType
import kurou.kodriver.feature.autoreadoutlist.LmuWindowsAutoReadoutListItemType
import kurou.kodriver.feature.main.AppScreenViewModel
import kurou.kodriver.feature.main.LowVolumeWarningUiState
import kurou.kodriver.feature.main.LowVolumeWarningViewModel
import kurou.kodriver.feature.main.MainSpacing
import kurou.kodriver.feature.main.SimulatorSelectionScreen
import kurou.kodriver.feature.main.appScreenPrimarySimulatorLabel
import kurou.kodriver.feature.manualreadoutdetail.ManualReadoutSetDetailContent
import kurou.kodriver.feature.manualreadoutlist.ManualReadoutContent
import kurou.kodriver.feature.otherlist.OtherListItemType
import kurou.kodriver.feature.otherlist.OtherListViewModel
import kurou.kodriver.feature.otherlist.TtsUnavailableGuidance
import kurou.kodriver.feature.otherlist.rememberOpenTtsSettings
import kurou.kodriver.feature.speechrecognition.SPEECH_RECOGNITION_CHIP_MARGIN
import kurou.kodriver.feature.speechrecognition.SPEECH_RECOGNITION_CHIP_OVERLAY_INSET
import kurou.kodriver.feature.speechrecognition.rememberSpeechRecognition
import kurou.kodriver.feature.speechrecognition.speechRecognitionChipOverlayInset
import kurou.kodriver.feature.speechrecognitionlist.SpeechRecognitionListPane
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val TAB_FADE_IN_MILLIS = 300
private const val TAB_FADE_OUT_MILLIS = 200
private const val SIMULATOR_SELECTION_ENTER_MILLIS = 300
private const val SIMULATOR_SELECTION_EXIT_MILLIS = 200

/** シミュレーター選択画面がスライドする距離を、画面の高さの何分の一にするか。 */
private const val SIMULATOR_SELECTION_SLIDE_DIVISOR = 8

/** 下部ナビバー表示時に、ナビバーの直上へ重ねる要素（Snackbar・音声認識チップ）の下余白。 */
private val NAVIGATION_BAR_OVERLAY_BOTTOM_OFFSET = 96.dp

private fun withTabSwitch(
    action: (() -> Unit)?,
    switchToMore: () -> Unit,
): (() -> Unit)? =
    if (action != null) {
        {
            switchToMore()
            action()
        }
    } else {
        null
    }

internal fun ConnectionBannerNavigationTarget.toOtherListItemType(): OtherListItemType =
    when (this) {
        ConnectionBannerNavigationTarget.ConsoleIp -> OtherListItemType.ConsoleIp
        ConnectionBannerNavigationTarget.ServerIp -> OtherListItemType.ServerIp
        ConnectionBannerNavigationTarget.AccessLocalNetworkPermission -> OtherListItemType.AccessLocalNetworkPermission
    }

@Composable
private fun AppDestinationContent(
    destination: AppDestination,
    autoReadoutContent: @Composable () -> Unit,
    manualReadoutContent: @Composable () -> Unit,
    speechRecognitionContent: @Composable () -> Unit,
    otherContent: @Composable () -> Unit,
) {
    when (destination) {
        AppDestination.AutoReadout -> autoReadoutContent()
        AppDestination.ManualReadout -> manualReadoutContent()
        AppDestination.SpeechRecognition -> speechRecognitionContent()
        AppDestination.More -> otherContent()
    }
}

/**
 * AppScreen を提供する公開関数。
 */
@Composable
public fun AppScreen(
    viewModel: AppScreenViewModel = koinViewModel(),
    autoReadoutListViewModel: AutoReadoutListViewModel = koinViewModel(),
    otherListViewModel: OtherListViewModel = koinViewModel(),
    lowVolumeWarningViewModel: LowVolumeWarningViewModel = koinViewModel(),
    backHandler: AppBackHandler = { _, _, _ -> },
    onDarkThemeChanged: (Boolean) -> Unit = {},
    overlayContent: @Composable () -> Unit = {},
    autoReadoutContent: @Composable (scrollToTopRequest: Int) -> Unit = { scrollToTopRequest ->
        AutoReadoutContent(
            backHandler = backHandler,
            scrollToTopRequest = scrollToTopRequest,
            detailContent = { itemType -> ReadoutItemDetailContent(itemType) },
        )
    },
    manualReadoutContent: @Composable (selectedSimulatorId: String, tabReselectRequest: Int) -> Unit =
        { selectedSimulatorId, tabReselectRequest ->
            key(selectedSimulatorId) {
                ManualReadoutContent(
                    simulatorId = selectedSimulatorId,
                    tabReselectRequest = tabReselectRequest,
                    simulatorName = appScreenPrimarySimulatorLabel(selectedSimulatorId),
                    backHandler = backHandler,
                    detailContent = { setId, canNavigateBack, onBack ->
                        ManualReadoutSetDetailContent(
                            simulatorId = selectedSimulatorId,
                            setId = setId,
                            onDeleted = onBack,
                            canNavigateBack = canNavigateBack,
                            onBack = onBack,
                        )
                    },
                )
            }
        },
    speechRecognitionContent: @Composable (scrollToTopRequest: Int) -> Unit = { scrollToTopRequest ->
        SpeechRecognitionListPane(
            scrollToTopRequest = scrollToTopRequest,
            recognitionCard = { LocalSpeechRecognition.current.card(Modifier) },
        )
    },
    otherContent: @Composable (
        scrollToTopRequest: Int,
        selectedSimulatorId: String,
    ) -> Unit = { scrollToTopRequest, selectedSimulatorId ->
        DefaultOtherContent(
            selectedSimulatorId = selectedSimulatorId,
            backHandler = backHandler,
            scrollToTopRequest = scrollToTopRequest,
        )
    },
) {
    val darkTheme = rememberAppDarkTheme()
    val snackbarHostState = remember { SnackbarHostState() }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val bannerUiState =
        rememberConnectionBannerUiState().withAccessLocalNetworkPermission(
            granted = uiState.accessLocalNetworkPermissionGranted,
            requiredMessage = stringResource(Res.string.banner_access_local_network_permission_required),
        )
    // 恒久拒否の判定状態を共有するため、画面を開いたときの要求とバナーのタップで同じ要求関数を使う
    val accessLocalNetworkPermissionActions =
        rememberAccessLocalNetworkPermissionActions(
            granted = uiState.accessLocalNetworkPermissionGranted,
            onResult = viewModel::checkAccessLocalNetworkPermission,
        )
    val autoReadoutListUiState by autoReadoutListViewModel.uiState.collectAsStateWithLifecycle()
    val otherListUiState by otherListViewModel.uiState.collectAsStateWithLifecycle()
    val lowVolumeWarning by lowVolumeWarningViewModel.uiState.collectAsStateWithLifecycle()
    val tabRequests = rememberAppTabRequests()

    AppStartupEffects(
        darkTheme = darkTheme,
        checkUpdate = viewModel::checkUpdate,
        onDarkThemeChanged = onDarkThemeChanged,
    )

    ConnectionSnackbarEffect(
        selectedSimulatorId = uiState.selectedSimulatorId,
        isConnectionChecked = bannerUiState.isConnectionChecked,
        isConnected = bannerUiState.isConnected,
        snackbarHostState = snackbarHostState,
        connectedMessage = bannerUiState.snackbarConnectedMessage,
        disconnectedMessage = bannerUiState.snackbarDisconnectedMessage,
    )

    AutoSwitchedSnackbarEffect(
        autoSwitchedSimulatorId = viewModel.autoSwitchedSimulatorId,
        snackbarHostState = snackbarHostState,
    )

    SimulatorChangeScrollToTopEffect(
        selectedSimulatorId = uiState.selectedSimulatorId,
        requestScrollToTop = tabRequests::requestAutoReadoutScrollToTop,
    )

    AppNarratorEffects(hapticFeedbackEnabled = uiState.hapticFeedbackEnabled)

    AppTtsAvailabilityEffect(otherListViewModel::checkTextToSpeechAvailability)
    val uriHandler = LocalUriHandler.current
    val openTtsSettings = rememberOpenTtsSettings()

    AccessLocalNetworkPermissionOnOpenEffect(
        selectedItem = otherListUiState.selectedItem,
        granted = uiState.accessLocalNetworkPermissionGranted,
        request = accessLocalNetworkPermissionActions.requestWithoutOpeningSettings,
    )

    LifecycleResumeEffect(Unit) {
        viewModel.checkAccessLocalNetworkPermission()
        onPauseOrDispose {}
    }

    CompositionLocalProvider(
        LocalSpeechRecognition provides rememberSpeechRecognition(),
        LocalRequestAccessLocalNetworkPermission provides
            accessLocalNetworkPermissionActions.requestAndOpenSettingsIfDenied,
    ) {
        AppScreenContent(
            darkTheme = darkTheme,
            backHandler = backHandler,
            dynamicColorEnabled = uiState.dynamicColorEnabled,
            overlayContent = overlayContent,
            bannerUiState = bannerUiState,
            ttsUnavailableGuidance = otherListUiState.ttsUnavailableGuidance,
            lowVolumeWarning = lowVolumeWarning,
            onLowVolumeBannerDismiss = lowVolumeWarningViewModel::dismiss,
            onLowVolumeBannerClick = { otherListViewModel.selectItem(OtherListItemType.Volume) },
            onTtsAction = {
                handleTtsUnavailableAction(
                    guidance = otherListUiState.ttsUnavailableGuidance,
                    openUri = uriHandler::openUri,
                    openTtsSettings = openTtsSettings,
                    openWindowsSpeechSettings = otherListViewModel::openWindowsSpeechSettings,
                )
            },
            snackbarHostState = snackbarHostState,
            hasAppUpdate = uiState.hasAppUpdate,
            manualReadoutHotkeyProblem = uiState.manualReadoutHotkeyProblem,
            wakeWordHotkeyProblem = uiState.wakeWordHotkeyProblem,
            accessLocalNetworkPermissionGranted = uiState.accessLocalNetworkPermissionGranted,
            keepScreenOn = uiState.keepScreenOn,
            hapticFeedbackEnabled = uiState.hapticFeedbackEnabled,
            selectedSimulatorId = uiState.selectedSimulatorId,
            onSimulatorSelected = viewModel::selectSimulator,
            onBannerTap =
                rememberConnectionBannerTap(
                    bannerUiState = bannerUiState,
                    onSelectOtherItem = otherListViewModel::selectItem,
                    onRequestAccessLocalNetworkPermission =
                        accessLocalNetworkPermissionActions.requestAndOpenSettingsIfDenied,
                ),
            onManualReadoutTabReselected = tabRequests::requestManualReadoutTabReselect,
            manualReadoutTabReselectRequest = tabRequests.manualReadoutTabReselect,
            onAutoReadoutTabReselected = {
                handleTabReselected(
                    selectedItem = autoReadoutListUiState.selectedItem,
                    clearSelectedItem = autoReadoutListViewModel::clearSelectedItem,
                    requestScrollToTop = tabRequests::requestAutoReadoutScrollToTop,
                )
            },
            onSpeechRecognitionTabReselected = tabRequests::requestSpeechRecognitionScrollToTop,
            onOtherTabReselected = {
                handleTabReselected(
                    selectedItem = otherListUiState.selectedItem,
                    clearSelectedItem = otherListViewModel::clearSelectedItem,
                    requestScrollToTop = tabRequests::requestOtherListScrollToTop,
                )
            },
            autoReadoutContent = autoReadoutContent,
            autoReadoutListScrollToTopRequest = tabRequests.autoReadoutListScrollToTop,
            otherListScrollToTopRequest = tabRequests.otherListScrollToTop,
            speechRecognitionScrollToTopRequest = tabRequests.speechRecognitionScrollToTop,
            manualReadoutContent = manualReadoutContent,
            speechRecognitionContent = speechRecognitionContent,
            otherContent = otherContent,
        )
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
internal fun AppScreenContent(
    darkTheme: Boolean = false,
    dynamicColorEnabled: Boolean = false,
    overlayContent: @Composable () -> Unit = {},
    backHandler: AppBackHandler = { _, _, _ -> },
    layoutType: NavigationSuiteType? = null,
    windowPosture: Posture? = null,
    bannerUiState: ConnectionBannerUiState = ConnectionBannerUiState(),
    ttsUnavailableGuidance: TtsUnavailableGuidance? = null,
    lowVolumeWarning: LowVolumeWarningUiState = LowVolumeWarningUiState.Hidden,
    onLowVolumeBannerClick: () -> Unit = {},
    onLowVolumeBannerDismiss: () -> Unit = {},
    onTtsAction: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    hasAppUpdate: Boolean = false,
    manualReadoutHotkeyProblem: Boolean = false,
    wakeWordHotkeyProblem: Boolean = false,
    accessLocalNetworkPermissionGranted: Boolean = true,
    keepScreenOn: Boolean = false,
    hapticFeedbackEnabled: Boolean = true,
    selectedSimulatorId: String = AppSimulator.LmuWindows.id,
    onSimulatorSelected: (String) -> Unit = {},
    onBannerTap: (() -> Unit)? = null,
    onManualReadoutTabReselected: () -> Unit = {},
    manualReadoutTabReselectRequest: Int = 0,
    onAutoReadoutTabReselected: () -> Unit = {},
    onSpeechRecognitionTabReselected: () -> Unit = {},
    onOtherTabReselected: () -> Unit = {},
    autoReadoutContent: @Composable (scrollToTopRequest: Int) -> Unit = {},
    autoReadoutListScrollToTopRequest: Int = 0,
    manualReadoutContent: @Composable (selectedSimulatorId: String, tabReselectRequest: Int) -> Unit = { _, _ -> },
    speechRecognitionContent: @Composable (scrollToTopRequest: Int) -> Unit = {},
    otherContent: @Composable (scrollToTopRequest: Int, selectedSimulatorId: String) -> Unit = { _, _ -> },
    otherListScrollToTopRequest: Int = 0,
    speechRecognitionScrollToTopRequest: Int = 0,
) {
    val navigationState = rememberAppNavigationState()
    // 権限の要求はその場で行うため、その他タブへは切り替えない（IPアドレスの設定が必要な遷移のみ切り替える）
    val onBannerTapWithTabSwitch =
        if (bannerUiState.tapNavigationTarget == ConnectionBannerNavigationTarget.AccessLocalNetworkPermission) {
            onBannerTap
        } else {
            withTabSwitch(onBannerTap) {
                navigationState.navigateTo(AppDestination.More)
            }
        }
    val onLowVolumeBannerClickWithTabSwitch =
        {
            navigationState.navigateTo(AppDestination.More)
            onLowVolumeBannerClick()
        }
    val ambientHapticFeedback = LocalHapticFeedback.current
    val effectiveHapticFeedback =
        if (hapticFeedbackEnabled) ambientHapticFeedback else NoOpHapticFeedback

    CompositionLocalProvider(
        LocalHapticFeedback provides effectiveHapticFeedback,
        speechRecognitionChipOverlayInset,
    ) {
        AppTheme(darkTheme = darkTheme, dynamicColor = dynamicColorEnabled) {
            val adaptiveInfo = currentWindowAdaptiveInfoV2()
            val resolvedLayoutType = layoutType ?: adaptiveInfo.windowSizeClass.resolveNavigationSuiteType()
            KeepScreenOnEffect(keepScreenOn)
            Box {
                AppScreenScaffold(
                    resolvedLayoutType = resolvedLayoutType,
                    windowPosture = windowPosture ?: adaptiveInfo.windowPosture,
                    backHandler = backHandler,
                    hasAppUpdate = hasAppUpdate,
                    manualReadoutHotkeyProblem = manualReadoutHotkeyProblem,
                    wakeWordHotkeyProblem = wakeWordHotkeyProblem,
                    accessLocalNetworkPermissionGranted = accessLocalNetworkPermissionGranted,
                    selectedSimulatorId = selectedSimulatorId,
                    onSimulatorSelected = onSimulatorSelected,
                    bannerUiState = bannerUiState,
                    ttsUnavailableGuidance = ttsUnavailableGuidance,
                    lowVolumeWarning = lowVolumeWarning,
                    onLowVolumeBannerClickWithTabSwitch = onLowVolumeBannerClickWithTabSwitch,
                    onLowVolumeBannerDismiss = onLowVolumeBannerDismiss,
                    onTtsAction = onTtsAction,
                    snackbarHostState = snackbarHostState,
                    navigationState = navigationState,
                    onBannerTapWithTabSwitch = onBannerTapWithTabSwitch,
                    onManualReadoutTabReselected = onManualReadoutTabReselected,
                    manualReadoutTabReselectRequest = manualReadoutTabReselectRequest,
                    onAutoReadoutTabReselected = onAutoReadoutTabReselected,
                    onSpeechRecognitionTabReselected = onSpeechRecognitionTabReselected,
                    onOtherTabReselected = onOtherTabReselected,
                    autoReadoutContent = autoReadoutContent,
                    autoReadoutListScrollToTopRequest = autoReadoutListScrollToTopRequest,
                    manualReadoutContent = manualReadoutContent,
                    speechRecognitionContent = speechRecognitionContent,
                    otherContent = otherContent,
                    otherListScrollToTopRequest = otherListScrollToTopRequest,
                    speechRecognitionScrollToTopRequest = speechRecognitionScrollToTopRequest,
                )
                overlayContent()
            }
        }
    }
}

/** テーブルトップ姿勢では中央が折り目になるため、ナビ項目を上側の画面に寄せる。 */
private fun navigationItemVerticalArrangement(isTabletop: Boolean): Arrangement.Vertical =
    if (isTabletop) Arrangement.Top else Arrangement.Center

/** ナビ項目ごとの警告バッジの表示要否。 */
private fun AppDestination.showsBadge(
    moreBadge: Boolean,
    manualReadoutBadge: Boolean,
): Boolean =
    when (this) {
        AppDestination.More -> moreBadge
        AppDestination.ManualReadout -> manualReadoutBadge
        else -> false
    }

@Composable
private fun AppDestinationNavItem(
    dest: AppDestination,
    resolvedLayoutType: NavigationSuiteType,
    showBadge: Boolean,
    navigationState: AppNavigationState,
    onTabReselected: (AppDestination) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    NavigationSuiteItem(
        icon = { AppNavIcon(dest = dest, showBadge = showBadge) },
        label = { Text(dest.label()) },
        selected = navigationState.current == dest,
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
            navigationState.handleTabClick(dest, onTabReselected)
        },
        navigationSuiteType = resolvedLayoutType,
    )
}

@Composable
private fun contentDividerModifier(resolvedLayoutType: NavigationSuiteType): Modifier {
    if (resolvedLayoutType == NavigationSuiteType.NavigationBar) return Modifier
    val dividerColor = DividerDefaults.color
    val dividerThickness = DividerDefaults.Thickness
    return Modifier.drawWithContent {
        drawContent()
        val strokeWidth = dividerThickness.toPx()
        drawLine(
            color = dividerColor,
            start = Offset(strokeWidth / 2, 0f),
            end = Offset(strokeWidth / 2, size.height),
            strokeWidth = strokeWidth,
        )
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun AppScreenScaffold(
    resolvedLayoutType: NavigationSuiteType,
    windowPosture: Posture,
    backHandler: AppBackHandler,
    hasAppUpdate: Boolean,
    manualReadoutHotkeyProblem: Boolean,
    wakeWordHotkeyProblem: Boolean,
    accessLocalNetworkPermissionGranted: Boolean,
    selectedSimulatorId: String,
    onSimulatorSelected: (String) -> Unit,
    bannerUiState: ConnectionBannerUiState,
    ttsUnavailableGuidance: TtsUnavailableGuidance?,
    lowVolumeWarning: LowVolumeWarningUiState,
    onLowVolumeBannerClickWithTabSwitch: () -> Unit,
    onLowVolumeBannerDismiss: () -> Unit,
    onTtsAction: () -> Unit,
    snackbarHostState: SnackbarHostState,
    navigationState: AppNavigationState,
    onBannerTapWithTabSwitch: (() -> Unit)?,
    onManualReadoutTabReselected: () -> Unit,
    manualReadoutTabReselectRequest: Int,
    onAutoReadoutTabReselected: () -> Unit,
    onSpeechRecognitionTabReselected: () -> Unit,
    onOtherTabReselected: () -> Unit,
    autoReadoutContent: @Composable (scrollToTopRequest: Int) -> Unit,
    autoReadoutListScrollToTopRequest: Int,
    manualReadoutContent: @Composable (selectedSimulatorId: String, tabReselectRequest: Int) -> Unit,
    speechRecognitionContent: @Composable (scrollToTopRequest: Int) -> Unit,
    otherContent: @Composable (scrollToTopRequest: Int, selectedSimulatorId: String) -> Unit,
    otherListScrollToTopRequest: Int,
    speechRecognitionScrollToTopRequest: Int,
) {
    var simulatorSelectionVisible by rememberSaveable { mutableStateOf(false) }
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .safeDrawingPadding(),
    ) {
        NavigationSuiteScaffold(
            modifier = Modifier.hiddenBehindModal(simulatorSelectionVisible),
            navigationSuiteType = resolvedLayoutType,
            navigationItemVerticalArrangement = navigationItemVerticalArrangement(windowPosture.isTabletop),
            navigationItems = {
                AppScreenPrimarySimulatorNavItem(
                    resolvedLayoutType = resolvedLayoutType,
                    selectedSimulatorId = selectedSimulatorId,
                    onClick = { simulatorSelectionVisible = true },
                    compact = windowPosture.isTabletop,
                )
                AppDestination.entries.forEach { dest ->
                    AppDestinationNavItem(
                        dest = dest,
                        resolvedLayoutType = resolvedLayoutType,
                        showBadge =
                            dest.showsBadge(
                                moreBadge =
                                    hasAppUpdate || !accessLocalNetworkPermissionGranted || wakeWordHotkeyProblem,
                                manualReadoutBadge = manualReadoutHotkeyProblem,
                            ),
                        navigationState = navigationState,
                        onTabReselected = { reselected ->
                            when (reselected) {
                                AppDestination.AutoReadout -> onAutoReadoutTabReselected()
                                AppDestination.ManualReadout -> onManualReadoutTabReselected()
                                AppDestination.SpeechRecognition -> onSpeechRecognitionTabReselected()
                                AppDestination.More -> onOtherTabReselected()
                            }
                        },
                    )
                }
            },
        ) {
            val contentModifier = Modifier.fillMaxSize().then(contentDividerModifier(resolvedLayoutType))
            Column(modifier = contentModifier) {
                AnimatedVisibility(
                    visible = bannerUiState.isVisible,
                    enter = BannerEnterTransition,
                    exit = BannerExitTransition,
                ) {
                    ConnectionBannerContent(
                        uiState = bannerUiState,
                        onClick = onBannerTapWithTabSwitch,
                    )
                }
                WarningBanners(
                    isConnectionBannerVisible = bannerUiState.isVisible,
                    ttsUnavailableGuidance = ttsUnavailableGuidance,
                    onTtsAction = onTtsAction,
                    lowVolumeWarning = lowVolumeWarning,
                    onLowVolumeBannerClick = onLowVolumeBannerClickWithTabSwitch,
                    onLowVolumeBannerDismiss = onLowVolumeBannerDismiss,
                )
                AnimatedContent(
                    targetState = navigationState.current,
                    transitionSpec = {
                        fadeIn(tween(TAB_FADE_IN_MILLIS)) togetherWith fadeOut(tween(TAB_FADE_OUT_MILLIS))
                    },
                    modifier = Modifier.weight(1f),
                ) { destination ->
                    AppDestinationContent(
                        destination = destination,
                        autoReadoutContent = { autoReadoutContent(autoReadoutListScrollToTopRequest) },
                        manualReadoutContent = {
                            manualReadoutContent(selectedSimulatorId, manualReadoutTabReselectRequest)
                        },
                        speechRecognitionContent = { speechRecognitionContent(speechRecognitionScrollToTopRequest) },
                        otherContent = { otherContent(otherListScrollToTopRequest, selectedSimulatorId) },
                    )
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        start = MainSpacing.large,
                        // 右下のチップに隠れないよう、チップの幅だけ右端を空ける
                        end = MainSpacing.large + SPEECH_RECOGNITION_CHIP_OVERLAY_INSET,
                        bottom =
                            if (resolvedLayoutType == NavigationSuiteType.NavigationBar) {
                                NAVIGATION_BAR_OVERLAY_BOTTOM_OFFSET
                            } else {
                                MainSpacing.large
                            },
                    ),
        )
        LocalSpeechRecognition.current.chip(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = SPEECH_RECOGNITION_CHIP_MARGIN,
                    bottom =
                        if (resolvedLayoutType == NavigationSuiteType.NavigationBar) {
                            NAVIGATION_BAR_OVERLAY_BOTTOM_OFFSET
                        } else {
                            SPEECH_RECOGNITION_CHIP_MARGIN
                        },
                ),
        )
        SimulatorSelectionOverlay(
            visible = simulatorSelectionVisible,
            backHandler = backHandler,
            selectedSimulatorId = selectedSimulatorId,
            onSimulatorSelected = onSimulatorSelected,
            onDismiss = { simulatorSelectionVisible = false },
        )
    }
}

@Composable
private fun SimulatorSelectionOverlay(
    visible: Boolean,
    backHandler: AppBackHandler,
    selectedSimulatorId: String,
    onSimulatorSelected: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    // タブ内の画面より後に登録して、戻る操作を選択画面で先に受け取る
    if (visible) backHandler(true, {}, onDismiss)
    AnimatedVisibility(
        visible = visible,
        enter =
            fadeIn(tween(SIMULATOR_SELECTION_ENTER_MILLIS)) +
                slideInVertically(tween(SIMULATOR_SELECTION_ENTER_MILLIS)) { it / SIMULATOR_SELECTION_SLIDE_DIVISOR },
        exit =
            fadeOut(tween(SIMULATOR_SELECTION_EXIT_MILLIS)) +
                slideOutVertically(tween(SIMULATOR_SELECTION_EXIT_MILLIS)) { it / SIMULATOR_SELECTION_SLIDE_DIVISOR },
    ) {
        SimulatorSelectionScreen(
            selectedSimulatorId = selectedSimulatorId,
            // 閉じるアニメーション中のタップでは選択を変えない
            onSimulatorSelected = { if (visible) onSimulatorSelected(it) },
            onDismiss = onDismiss,
        )
    }
}

/** 全画面の表示を重ねている間、背面の要素をフォーカス移動と読み上げの対象から外す。 */
private fun Modifier.hiddenBehindModal(hidden: Boolean): Modifier =
    if (hidden) {
        focusProperties { canFocus = false }.clearAndSetSemantics {}
    } else {
        this
    }

internal fun WindowSizeClass.resolveNavigationSuiteType(): NavigationSuiteType =
    when {
        isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> {
            NavigationSuiteType.NavigationRail
        }

        else -> {
            NavigationSuiteType.NavigationBar
        }
    }

@Composable
internal fun ReadoutItemDetailContent(itemType: AutoReadoutListItemType) {
    when (itemType) {
        is LmuWindowsAutoReadoutListItemType -> LmuWindowsAutoReadoutItemDetailContent(itemType)
        is Gt7Ps5AutoReadoutListItemType -> Gt7Ps5AutoReadoutItemDetailContent(itemType)
        is AceWindowsAutoReadoutListItemType -> AceWindowsAutoReadoutItemDetailContent(itemType)
        is AcrWindowsAutoReadoutListItemType -> AcrWindowsAutoReadoutItemDetailContent(itemType)
        is IracingWindowsAutoReadoutListItemType -> IracingWindowsAutoReadoutItemDetailContent(itemType)
    }
}

@Preview(showBackground = true)
@Composable
private fun AppScreenContentPreview() {
    AppTheme {
        AppScreenContent()
    }
}
