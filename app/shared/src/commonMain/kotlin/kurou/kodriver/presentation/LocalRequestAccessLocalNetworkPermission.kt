package kurou.kodriver.presentation

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * 「その他」のローカルネットワーク権限の項目のタップから呼ぶ、権限の要求関数。
 * 恒久的に拒否されている場合はアプリの設定画面を開く。
 * 恒久拒否の判定状態を画面を開いたときの要求・バナーのタップと共有するため、[AppScreen] が作った要求関数を渡す。
 * 提供されない場合（プレビューやテスト）は何もしない。
 */
internal val LocalRequestAccessLocalNetworkPermission = staticCompositionLocalOf<() -> Unit> { {} }
