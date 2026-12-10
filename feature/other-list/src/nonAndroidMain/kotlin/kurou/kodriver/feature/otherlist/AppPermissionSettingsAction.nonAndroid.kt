package kurou.kodriver.feature.otherlist

import androidx.compose.runtime.Composable

/**
 * rememberOpenAppPermissionSettings のこのプラットフォーム向け実装。
 * 権限の設定画面を持たないため何も行わない。
 */
@Composable
public actual fun rememberOpenAppPermissionSettings(): () -> Unit = {}
