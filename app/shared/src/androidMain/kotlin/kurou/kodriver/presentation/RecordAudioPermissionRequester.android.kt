package kurou.kodriver.presentation

import android.Manifest
import androidx.compose.runtime.Composable

/** rememberRecordAudioPermissionRequester のこのプラットフォーム向け実装。マイク（RECORD_AUDIO）の権限を要求する。 */
@Composable
internal actual fun rememberRecordAudioPermissionRequester(
    granted: Boolean,
    onResult: () -> Unit,
): (openSettingsWhenPermanentlyDenied: Boolean) -> Unit =
    rememberAndroidPermissionRequester(Manifest.permission.RECORD_AUDIO, granted, onResult)
