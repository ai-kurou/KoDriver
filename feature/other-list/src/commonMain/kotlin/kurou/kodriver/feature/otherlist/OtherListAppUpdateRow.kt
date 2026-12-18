package kurou.kodriver.feature.otherlist

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.feature.otherlist.generated.resources.Res
import kurou.kodriver.feature.otherlist.generated.resources.app_update_button
import kurou.kodriver.feature.otherlist.generated.resources.app_update_button_retry
import kurou.kodriver.feature.otherlist.generated.resources.app_update_downloading
import kurou.kodriver.feature.otherlist.generated.resources.app_update_failed_download
import kurou.kodriver.feature.otherlist.generated.resources.app_update_failed_hash_mismatch
import kurou.kodriver.feature.otherlist.generated.resources.app_update_failed_install
import kurou.kodriver.feature.otherlist.generated.resources.app_update_failed_install_permission
import kurou.kodriver.feature.otherlist.generated.resources.app_update_failed_install_signature
import kurou.kodriver.feature.otherlist.generated.resources.app_update_failed_installer_not_published
import kurou.kodriver.feature.otherlist.generated.resources.app_update_preparing
import org.jetbrains.compose.resources.stringResource

/** リリースページ項目の副テキスト。アプリ内更新の進行（進行バー・準備中・失敗理由）を表示する。表示するものがなければ null。 */
internal fun otherListAppUpdateSupportingContent(uiState: OtherListUiState): (@Composable () -> Unit)? {
    if (!uiState.inAppUpdateSupported) return null
    return when (val install = uiState.appUpdateInstall) {
        OtherListAppUpdateInstallState.Idle -> {
            null
        }

        is OtherListAppUpdateInstallState.Downloading -> {
            {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(Res.string.app_update_downloading))
                    LinearProgressIndicator(
                        progress = { install.fraction },
                        modifier = Modifier.fillMaxWidth().padding(top = KoDriverSpacing.small),
                    )
                }
            }
        }

        OtherListAppUpdateInstallState.Preparing -> {
            { Text(stringResource(Res.string.app_update_preparing)) }
        }

        is OtherListAppUpdateInstallState.Failed -> {
            {
                Text(
                    text = stringResource(install.reason.messageResource()),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

/** リリースページ項目の末尾に出す「アプリ内で更新」ボタン。更新があり、実行中でないときだけ表示する。 */
@Composable
internal fun OtherListAppUpdateButton(
    uiState: OtherListUiState,
    isSelected: Boolean,
    onStartAppUpdate: () -> Unit,
) {
    if (!uiState.hasAppUpdate || !uiState.inAppUpdateSupported) return
    val failed = uiState.appUpdateInstall is OtherListAppUpdateInstallState.Failed
    if (uiState.appUpdateInstall !is OtherListAppUpdateInstallState.Idle && !failed) return
    OtherListAppUpdateButtonContent(failed = failed, isSelected = isSelected, onClick = onStartAppUpdate)
}

/** 「アプリ内で更新」ボタン本体。通常・選択中・失敗（再試行）の3状態で色を切り替える。 */
@Composable
internal fun OtherListAppUpdateButtonContent(
    failed: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    // 選択中の行は secondaryContainer 背景に溶けるため primary 塗りに、失敗時は error 塗りにする。
    val buttonColors =
        when {
            failed -> {
                ButtonDefaults.filledTonalButtonColors(
                    containerColor = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                )
            }

            isSelected -> {
                ButtonDefaults.filledTonalButtonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                )
            }

            else -> {
                ButtonDefaults.filledTonalButtonColors()
            }
        }
    FilledTonalButton(onClick = onClick, colors = buttonColors) {
        Text(
            text = stringResource(if (failed) Res.string.app_update_button_retry else Res.string.app_update_button),
            maxLines = 1,
        )
    }
}

private fun OtherListAppUpdateFailure.messageResource() =
    when (this) {
        OtherListAppUpdateFailure.InstallerNotPublished -> Res.string.app_update_failed_installer_not_published
        OtherListAppUpdateFailure.DownloadFailed -> Res.string.app_update_failed_download
        OtherListAppUpdateFailure.HashMismatch -> Res.string.app_update_failed_hash_mismatch
        OtherListAppUpdateFailure.InstallFailed -> Res.string.app_update_failed_install
        OtherListAppUpdateFailure.InstallSignatureMismatch -> Res.string.app_update_failed_install_signature
        OtherListAppUpdateFailure.InstallPermissionRequired -> Res.string.app_update_failed_install_permission
    }
