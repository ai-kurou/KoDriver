package kurou.kodriver.core.appupdatedata

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.provider.Settings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.model.AppInstallFailure
import kurou.kodriver.domain.repository.AppInstaller
import java.io.File

internal const val EXTRA_INSTALLER_FILE_PATH = "kurou.kodriver.core.appupdatedata.EXTRA_INSTALLER_FILE_PATH"
private const val APK_SESSION_ENTRY_NAME = "base.apk"

/**
 * Android で、ダウンロード・検証済みの APK を [PackageInstaller] のセッションでこのアプリ自身へ上書きインストールする。
 *
 * 「提供元不明アプリのインストール」が未許可かどうかは [isInstallPermitted] で、ダウンロードの前に確認できる。
 * 許可画面は [requestInstallPermission] で開く。[install] は、確認後に許可が外されていた場合に false を返す。
 * セッションをコミットできたら true を返す。以降の確認ダイアログの表示と後始末は [AppInstallResultReceiver] が行う。
 * 確認ダイアログは OS が出すため省略できない（Android 12 以降は条件を満たすと省略される）。
 */
internal class PackageInstallerAppInstaller(
    private val context: Context,
    private val sdkInt: Int = Build.VERSION.SDK_INT,
) : AppInstaller {
    override suspend fun isInstallPermitted(): Boolean = context.packageManager.canRequestPackageInstalls()

    override fun requestInstallPermission() {
        val intent =
            Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            // 設定画面を開けない端末でも、案内の表示は続ける
            captureError(e)
        }
    }

    override suspend fun install(filePath: String): Boolean {
        if (!isInstallPermitted()) return false
        // 前回の失敗を、今回の失敗として受け取らないようにする
        AppInstallFailureChannel.failures.tryReceive()
        return withContext(Dispatchers.IO) {
            try {
                commitSession(File(filePath))
                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // IOException・SecurityException・IllegalStateException など、起動できなかったものとして扱う
                captureError(e)
                false
            }
        }
    }

    override suspend fun awaitInstallFailure(): AppInstallFailure? = AppInstallFailureChannel.failures.receive()

    private fun commitSession(file: File) {
        val packageInstaller = context.packageManager.packageInstaller
        val params =
            PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                // このアプリ以外のパッケージは更新させない
                setAppPackageName(context.packageName)
                setSize(file.length())
                skipUserActionIfSupported()
            }
        val sessionId = packageInstaller.createSession(params)
        try {
            packageInstaller.openSession(sessionId).use { session ->
                file.inputStream().use { input ->
                    session.openWrite(APK_SESSION_ENTRY_NAME, 0, file.length()).use { output ->
                        input.copyTo(output)
                        session.fsync(output)
                    }
                }
                session.commit(resultIntentSender(sessionId, file))
            }
        } catch (e: Exception) {
            packageInstaller.abandonSession(sessionId)
            throw e
        }
    }

    // setRequireUserAction は sdkInt（本番では Build.VERSION.SDK_INT）が S 以上の場合だけ呼ぶ。
    // lint はコンストラクタ引数による判定を認識できないため抑制する
    @SuppressLint("NewApi", "InlinedApi")
    private fun PackageInstaller.SessionParams.skipUserActionIfSupported() {
        if (sdkInt >= Build.VERSION_CODES.S) {
            setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
        }
    }

    private fun resultIntentSender(
        sessionId: Int,
        file: File,
    ) = PendingIntent
        .getBroadcast(
            context,
            sessionId,
            Intent(
                context,
                AppInstallResultReceiver::class.java,
            ).putExtra(EXTRA_INSTALLER_FILE_PATH, file.absolutePath),
            // OS が結果の extras を書き込むため、Android 12 以降は mutable を明示する
            PendingIntent.FLAG_UPDATE_CURRENT or if (sdkInt >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0,
        ).intentSender
}
