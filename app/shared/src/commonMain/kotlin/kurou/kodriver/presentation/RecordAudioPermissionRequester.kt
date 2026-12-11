package kurou.kodriver.presentation

import androidx.compose.runtime.Composable

/**
 * マイクの録音権限を要求する関数を取得する。許可・拒否の結果が出たあとに [onResult] を呼ぶ。
 * [granted] は現在の許可状態で、true になると恒久拒否の判定をやり直す（設定画面で許可し直した場合など）。
 * 返す関数の引数 `openSettingsWhenPermanentlyDenied` は、恒久的に拒否されていて要求のダイアログを出せない場合に、
 * アプリの設定画面を開くか（true）、何もしないか（false）を表す。
 * このプラットフォーム向けの実装を要求する expect 宣言。
 */
@Composable
internal expect fun rememberRecordAudioPermissionRequester(
    granted: Boolean,
    onResult: () -> Unit,
): (openSettingsWhenPermanentlyDenied: Boolean) -> Unit
