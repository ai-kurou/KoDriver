package kurou.kodriver.data.release

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import androidx.core.content.IntentCompat
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.model.AppInstallFailure
import java.io.File

/**
 * [PackageInstaller] のセッション結果を受け取る。
 *
 * 確認が必要なとき（`STATUS_PENDING_USER_ACTION`）は OS の確認ダイアログを起動する。
 * 成功以外の終了では、ダウンロード済みの APK をキャッシュ領域から削除する。
 */
internal class AppInstallResultReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        when (val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                startConfirmation(context, intent)
            }

            PackageInstaller.STATUS_SUCCESS -> {
                deleteInstaller(context, intent)
            }

            else -> {
                captureError(IllegalStateException("APK のインストールに失敗した（status=$status）"))
                AppInstallFailureChannel.failures.trySend(status.toFailure())
                deleteInstaller(context, intent)
            }
        }
    }

    private fun startConfirmation(
        context: Context,
        intent: Intent,
    ) {
        val confirmation = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_INTENT, Intent::class.java) ?: return
        try {
            context.startActivity(confirmation.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            captureError(e)
        }
    }

    /** アプリのキャッシュ領域にあるファイルだけ削除する（受け取った extras を鵜呑みにしない）。 */
    private fun deleteInstaller(
        context: Context,
        intent: Intent,
    ) {
        val path = intent.getStringExtra(EXTRA_INSTALLER_FILE_PATH) ?: return
        val file = File(path).canonicalFile
        if (file.startsWith(context.cacheDir.canonicalFile)) file.delete()
    }

    // 署名違いは STATUS_FAILURE_CONFLICT、パッケージ・SDK の不整合は STATUS_FAILURE_INCOMPATIBLE で届く
    private fun Int.toFailure(): AppInstallFailure =
        when (this) {
            PackageInstaller.STATUS_FAILURE_CONFLICT,
            PackageInstaller.STATUS_FAILURE_INCOMPATIBLE,
            -> AppInstallFailure.SignatureMismatch

            else -> AppInstallFailure.Other
        }
}
