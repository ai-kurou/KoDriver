package kurou.kodriver.feature.otherlist

import androidx.compose.runtime.Composable

/**
 * アプリの権限設定画面（ローカルネットワーク・マイクなど共通）を開くアクションを取得する。
 * このプラットフォーム向けの実装を要求する expect 宣言。
 */
@Composable
public expect fun rememberOpenAppPermissionSettings(): () -> Unit
