package kurou.kodriver.presentation

import androidx.compose.runtime.Composable

/** rememberRecordAudioPermissionRequester のこのプラットフォーム向け実装。マイク権限の項目を表示しないため何も行わない。 */
@Composable
internal actual fun rememberRecordAudioPermissionRequester(
    granted: Boolean,
    onResult: () -> Unit,
): (openSettingsWhenPermanentlyDenied: Boolean) -> Unit = {}
