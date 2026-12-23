package kurou.kodriver.presentation

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.feature.acewindowsnarrator.AceWindowsNarratorEffect
import kurou.kodriver.feature.acrwindowsnarrator.AcrWindowsNarratorEffect
import kurou.kodriver.feature.gt7ps5narrator.Gt7Ps5NarratorEffect
import kurou.kodriver.feature.iracingwindowsnarrator.IracingWindowsNarratorEffect
import kurou.kodriver.feature.lmuwindowsnarrator.LmuWindowsNarratorEffect
import kurou.kodriver.feature.otherlist.OtherListItemType
import kurou.kodriver.feature.otherlist.TtsUnavailableGuidance
import org.jetbrains.compose.resources.getString

internal fun <T> handleTabReselected(
    selectedItem: T?,
    clearSelectedItem: () -> Unit,
    requestScrollToTop: () -> Unit,
) {
    if (selectedItem != null) {
        clearSelectedItem()
    } else {
        requestScrollToTop()
    }
}

internal fun handleTtsUnavailableAction(
    guidance: TtsUnavailableGuidance?,
    openUri: (String) -> Unit,
    openTtsSettings: () -> Unit,
    openWindowsSpeechSettings: () -> Unit,
) {
    when (guidance) {
        TtsUnavailableGuidance.EngineMissing -> openUri(TTS_ENGINE_PLAY_STORE_URL)
        TtsUnavailableGuidance.LanguageDataMissing -> openTtsSettings()
        TtsUnavailableGuidance.WindowsSpeechUnavailable -> openWindowsSpeechSettings()
        null -> Unit
    }
}

/** 接続先のIPアドレスを設定する画面か。これらの画面はローカルネットワークの権限がないと検出・接続できない。 */
internal fun OtherListItemType?.needsAccessLocalNetworkPermission(): Boolean =
    this == OtherListItemType.ServerIp || this == OtherListItemType.ConsoleIp

/**
 * 接続先IPの設定画面を開いたとき、ローカルネットワークの権限が未許可なら要求する。
 * 権限の結果が出たあとに再要求しないよう、[granted] が変わっても再実行しない（画面を開き直したときだけ要求する）。
 */
@Composable
internal fun AccessLocalNetworkPermissionOnOpenEffect(
    selectedItem: OtherListItemType?,
    granted: Boolean,
    request: () -> Unit,
) {
    val currentGranted by rememberUpdatedState(granted)
    val currentRequest by rememberUpdatedState(request)
    LaunchedEffect(selectedItem) {
        if (selectedItem.needsAccessLocalNetworkPermission() && !currentGranted) {
            currentRequest()
        }
    }
}

@Composable
internal fun rememberConnectionBannerTap(
    bannerUiState: ConnectionBannerUiState,
    onSelectOtherItem: (OtherListItemType) -> Unit,
    onRequestAccessLocalNetworkPermission: () -> Unit,
): (() -> Unit)? =
    remember(
        bannerUiState.isTappable,
        bannerUiState.tapNavigationTarget,
        onSelectOtherItem,
        onRequestAccessLocalNetworkPermission,
    ) {
        val target = bannerUiState.tapNavigationTarget
        if (bannerUiState.isTappable && target != null) {
            {
                if (target == ConnectionBannerNavigationTarget.AccessLocalNetworkPermission) {
                    onRequestAccessLocalNetworkPermission()
                } else {
                    onSelectOtherItem(target.toOtherListItemType())
                }
            }
        } else {
            null
        }
    }

@Composable
internal fun AppStartupEffects(
    darkTheme: Boolean,
    checkUpdate: suspend () -> Unit,
    onDarkThemeChanged: (Boolean) -> Unit,
) {
    val currentCheckUpdate by rememberUpdatedState(checkUpdate)
    val currentOnDarkThemeChange by rememberUpdatedState(onDarkThemeChanged)

    LaunchedEffect(Unit) {
        currentCheckUpdate()
    }

    SideEffect(darkTheme) {
        currentOnDarkThemeChange(darkTheme)
    }
}

@Composable
internal fun AppNarratorEffects(hapticFeedbackEnabled: Boolean) {
    LmuWindowsNarratorEffect()
    Gt7Ps5NarratorEffect()
    AceWindowsNarratorEffect()
    AcrWindowsNarratorEffect()
    IracingWindowsNarratorEffect()
    VersionMismatchBottomSheetEffect(hapticFeedbackEnabled)
}

/** 起動時と設定画面から復帰したときにTTSの利用可否を再確認する。 */
@Composable
internal fun AppTtsAvailabilityEffect(checkTtsAvailability: () -> Unit) {
    val currentCheckTtsAvailability = rememberUpdatedState(checkTtsAvailability)
    LifecycleResumeEffect(Unit) {
        currentCheckTtsAvailability.value()
        onPauseOrDispose {}
    }
}

/**
 * シミュレーター選択が変更されたときに、自動読み上げタブのlistPaneを最上部までスクロールさせる。
 * ACE選択時の注意文言などlistPane先頭の項目が、スクロールしたままの状態だと
 * シミュレーター変更後も見えなくなるため、変更を検知して自動的に先頭へ戻す。
 * 初回コンポジション時には発火させない。
 */
@Composable
internal fun SimulatorChangeScrollToTopEffect(
    selectedSimulatorId: String,
    requestScrollToTop: () -> Unit,
) {
    val previousSimulatorId = remember { mutableStateOf<String?>(null) }
    val currentRequestScrollToTop = rememberUpdatedState(requestScrollToTop)
    SideEffect(selectedSimulatorId) {
        val prev = previousSimulatorId.value
        previousSimulatorId.value = selectedSimulatorId
        if (prev != null && prev != selectedSimulatorId) {
            currentRequestScrollToTop.value()
        }
    }
}

@Composable
internal fun ConnectionSnackbarEffect(
    selectedSimulatorId: String,
    isConnectionChecked: Boolean,
    isConnected: Boolean,
    snackbarHostState: SnackbarHostState,
    connectedMessage: String,
    disconnectedMessage: String,
) {
    // シミュレーターが切り替わったときの接続状態の差は「接続の変化」ではないため、切り替えごとに前回値を破棄する
    val previousIsConnected = remember(selectedSimulatorId) { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(selectedSimulatorId, isConnectionChecked, isConnected) {
        if (isConnectionChecked) {
            val prev = previousIsConnected.value
            previousIsConnected.value = isConnected
            if (prev != null && prev != isConnected) {
                snackbarHostState.showSnackbar(
                    message = if (isConnected) connectedMessage else disconnectedMessage,
                    duration = SnackbarDuration.Short,
                )
            }
        }
    }
}

/** 自動切り替えが起きたとき、切り替え先のシミュレーターをスナックバーで知らせる。 */
@Composable
internal fun AutoSwitchedSnackbarEffect(
    autoSwitchedSimulatorId: Flow<String>,
    snackbarHostState: SnackbarHostState,
) {
    val currentFlow by rememberUpdatedState(autoSwitchedSimulatorId)
    LaunchedEffect(Unit) {
        currentFlow.collect { simulatorId ->
            val message = getString(autoSwitchedSnackbarMessageRes(simulatorId))
            snackbarHostState.showSnackbar(message = message, duration = SnackbarDuration.Short)
        }
    }
}
