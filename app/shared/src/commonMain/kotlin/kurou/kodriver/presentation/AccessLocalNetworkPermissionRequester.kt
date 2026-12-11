package kurou.kodriver.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember

/**
 * ローカルネットワークの権限を要求する関数を取得する。許可・拒否の結果が出たあとに [onResult] を呼ぶ。
 * [granted] は現在の許可状態で、true になると恒久拒否の判定をやり直す（設定画面で許可し直した場合など）。
 * 返す関数の引数 `openSettingsWhenPermanentlyDenied` は、恒久的に拒否されていて要求のダイアログを出せない場合に、
 * アプリの設定画面を開くか（true: バナーのタップ）、何もしないか（false: 画面を開いたときの自動要求）を表す。
 * 恒久拒否の判定状態を画面を開いたときの要求とバナーのタップで共有するため、要求関数は画面ごとに1つだけ作る。
 * このプラットフォーム向けの実装を要求する expect 宣言。
 */
@Composable
internal expect fun rememberAccessLocalNetworkPermissionRequester(
    granted: Boolean,
    onResult: () -> Unit,
): (openSettingsWhenPermanentlyDenied: Boolean) -> Unit

/** ローカルネットワーク権限の要求関数。同じ要求関数から作るため、恒久拒否の判定状態を共有する。 */
@Stable
internal data class AccessLocalNetworkPermissionActions(
    /** バナーのタップ用。恒久拒否の場合はアプリの設定画面を開く。 */
    val requestAndOpenSettingsIfDenied: () -> Unit,
    /** 画面を開いたときの自動要求用。恒久拒否の場合は何もしない。 */
    val requestWithoutOpeningSettings: () -> Unit,
)

@Composable
internal fun rememberAccessLocalNetworkPermissionActions(
    granted: Boolean,
    onResult: () -> Unit,
): AccessLocalNetworkPermissionActions {
    // 恒久拒否の判定状態を共有するため、画面を開いたときの要求とバナーのタップで同じ要求関数を使う
    val request = rememberAccessLocalNetworkPermissionRequester(granted = granted, onResult = onResult)
    return remember(request) {
        AccessLocalNetworkPermissionActions(
            requestAndOpenSettingsIfDenied = { request(true) },
            requestWithoutOpeningSettings = { request(false) },
        )
    }
}
