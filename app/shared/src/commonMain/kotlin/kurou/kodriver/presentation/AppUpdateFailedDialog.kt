package kurou.kodriver.presentation

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import kurou.kodriver.app.shared.generated.resources.Res
import kurou.kodriver.app.shared.generated.resources.app_update_failed_action
import kurou.kodriver.app.shared.generated.resources.app_update_failed_body
import kurou.kodriver.app.shared.generated.resources.app_update_failed_close
import kurou.kodriver.app.shared.generated.resources.app_update_failed_title
import org.jetbrains.compose.resources.stringResource

/**
 * アプリ内更新のインストールに失敗・中止して起動し直したことを知らせ、リリースページを案内するダイアログ。
 * リリースページを開いた場合も [onDismiss] を呼んで閉じる。
 */
@Composable
public fun AppUpdateFailedDialog(onDismiss: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val uriHandler = LocalUriHandler.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(Res.string.app_update_failed_title), style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Text(stringResource(Res.string.app_update_failed_body), style = MaterialTheme.typography.bodyMedium)
        },
        confirmButton = {
            Button(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                uriHandler.openUri(RELEASE_PAGE_URL)
                onDismiss()
            }) { Text(stringResource(Res.string.app_update_failed_action)) }
        },
        dismissButton = {
            TextButton(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                onDismiss()
            }) { Text(stringResource(Res.string.app_update_failed_close)) }
        },
    )
}
