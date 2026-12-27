package kurou.kodriver.presentation

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kurou.kodriver.feature.otherlist.OtherListContent
import kurou.kodriver.feature.otherlist.OtherListItemType
import kurou.kodriver.feature.otherlist.OtherListViewModel
import kurou.kodriver.feature.otherlist.rememberOpenAppPermissionSettings
import kurou.kodriver.feature.speechrecognition.SPEECH_RECOGNITION_CHIP_OVERLAY_INSET
import org.koin.compose.viewmodel.koinViewModel

private const val GITHUB_REPOSITORY_URL = "https://github.com/ai-kurou/KoDriver"
internal const val RELEASE_PAGE_URL = "$GITHUB_REPOSITORY_URL/releases"
internal const val TTS_ENGINE_PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=com.google.android.tts"

/**
 * Other のコンテンツを表示する Composable。
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
internal fun OtherContent(
    modifier: Modifier = Modifier,
    scaffoldDirective: PaneScaffoldDirective = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2()),
    windowPosture: Posture = currentWindowAdaptiveInfoV2().windowPosture,
    backHandler: AppBackHandler = { _, _, _ -> },
    scrollToTopRequest: Int = 0,
    onOpenReadoutStartSoundDialog: () -> Unit = {},
    onOpenThemeDialog: () -> Unit = {},
    onOpenOverlayTextColorDialog: () -> Unit = {},
    onOpenOverlayTextSizeDialog: () -> Unit = {},
    detailContent: @Composable (OtherListItemType, Boolean, () -> Unit, Long?, Long, (Long) -> Unit) -> Unit =
        { _, _, _, _, _, _ -> },
) {
    val viewModel: OtherListViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val requestAccessLocalNetworkPermission = LocalRequestAccessLocalNetworkPermission.current
    val openAppPermissionSettings = rememberOpenAppPermissionSettings()
    val requestRecordAudioPermission =
        rememberRecordAudioPermissionRequester(
            granted = uiState.recordAudioPermissionGranted,
            onResult = viewModel::checkRecordAudioPermission,
        )

    SideEffect(Unit) {
        viewModel.checkUpdate()
    }

    LifecycleResumeEffect(Unit) {
        viewModel.checkAccessLocalNetworkPermission()
        viewModel.checkRecordAudioPermission()
        // タスクマネージャー等で自動起動の有効・無効を変えて戻ってきた場合にも表示を更新する。
        viewModel.checkStartupEnabled()
        onPauseOrDispose {}
    }

    OtherListContent(
        uiState = uiState,
        onItemSelected = viewModel::onItemSelected,
        onResetClick = viewModel::onResetClick,
        onAutoReadoutSettingsResetClick = viewModel::onAutoReadoutSettingsResetClick,
        onManualReadoutSettingsResetClick = viewModel::onManualReadoutSettingsResetClick,
        onResetConfirm = viewModel::onResetConfirm,
        onAutoReadoutSettingsResetConfirm = viewModel::onAutoReadoutSettingsResetConfirm,
        onManualReadoutSettingsResetConfirm = viewModel::onManualReadoutSettingsResetConfirm,
        onResetDismiss = viewModel::onResetDismiss,
        onAutoReadoutSettingsResetDismiss = viewModel::onAutoReadoutSettingsResetDismiss,
        onManualReadoutSettingsResetDismiss = viewModel::onManualReadoutSettingsResetDismiss,
        onResetResultConsumed = viewModel::consumeResetResult,
        onAutoReadoutSettingsResetResultConsumed = viewModel::consumeAutoReadoutSettingsResetResult,
        onManualReadoutSettingsResetResultConsumed = viewModel::consumeManualReadoutSettingsResetResult,
        onOpenGitHubRepository = { uriHandler.openUri(GITHUB_REPOSITORY_URL) },
        onOpenReleasePage = { uriHandler.openUri(RELEASE_PAGE_URL) },
        onStartAppUpdate = viewModel::startAppUpdate,
        onRequestAccessLocalNetworkPermission = {
            // 許可済みなら権限の設定画面を開き、未許可なら要求する（恒久拒否なら要求関数が設定画面を開く）
            if (uiState.accessLocalNetworkPermissionGranted) {
                openAppPermissionSettings()
            } else {
                requestAccessLocalNetworkPermission()
            }
        },
        onRequestRecordAudioPermission = {
            // 許可済みなら権限の設定画面を開き、未許可なら要求する（恒久拒否なら設定画面を開く）
            if (uiState.recordAudioPermissionGranted) {
                openAppPermissionSettings()
            } else {
                requestRecordAudioPermission(true)
            }
        },
        onOpenWindowsSpeechSettings = viewModel::openWindowsSpeechSettings,
        onOpenTtsEngineInPlayStore = { uriHandler.openUri(TTS_ENGINE_PLAY_STORE_URL) },
        onOpenReadoutStartSoundDialog = onOpenReadoutStartSoundDialog,
        onOpenThemeDialog = onOpenThemeDialog,
        onOpenOverlayTextColorDialog = onOpenOverlayTextColorDialog,
        onOpenOverlayTextSizeDialog = onOpenOverlayTextSizeDialog,
        onOverlayVisibleChange = viewModel::onOverlayVisibleChange,
        onKeepScreenOnChange = viewModel::onKeepScreenOnChange,
        onDynamicColorEnabledChange = viewModel::onDynamicColorEnabledChange,
        onHapticFeedbackEnabledChange = viewModel::onHapticFeedbackEnabledChange,
        onStartupEnabledChange = viewModel::onStartupEnabledChange,
        onAutoSwitchSimulatorEnabledChange = viewModel::onAutoSwitchSimulatorEnabledChange,
        onAppVersionTapped = { viewModel.selectItem(OtherListItemType.DebugState) },
        onClearSelectedItem = viewModel::clearSelectedItem,
        onFeedbackSelected = viewModel::selectFeedbackItem,
        modifier = modifier,
        snackbarEndPadding = SPEECH_RECOGNITION_CHIP_OVERLAY_INSET,
        scaffoldDirective = scaffoldDirective,
        windowPosture = windowPosture,
        backHandler = backHandler,
        scrollToTopRequest = scrollToTopRequest,
        detailContent = detailContent,
    )
}
