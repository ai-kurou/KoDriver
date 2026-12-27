package kurou.kodriver.core.appupdatedata

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.model.APP_UPDATE_DOWNLOAD_TIMEOUT_MS
import kurou.kodriver.domain.model.AppInstallerAsset
import kurou.kodriver.domain.model.AppUpdateDownloadFailure
import kurou.kodriver.domain.model.AppUpdateDownloadState
import kurou.kodriver.domain.repository.AppUpdateDownloader
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URI
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest

private const val DEFAULT_INSTALLER_FILE_NAME = "KoDriver-update.msi"
private const val PART_FILE_SUFFIX = ".part"
private const val BUFFER_SIZE_BYTES = 64 * 1024
private const val MAX_REDIRECTS = 5
private const val PERCENT = 100
private val ALLOWED_ASSET_HOSTS = setOf("objects.githubusercontent.com", "release-assets.githubusercontent.com")
private const val HTTP_TEMPORARY_REDIRECT = 307
private const val HTTP_PERMANENT_REDIRECT = 308
private val REDIRECT_CODES =
    setOf(
        HttpURLConnection.HTTP_MOVED_PERM,
        HttpURLConnection.HTTP_MOVED_TEMP,
        HttpURLConnection.HTTP_SEE_OTHER,
        HTTP_TEMPORARY_REDIRECT,
        HTTP_PERMANENT_REDIRECT,
    )

/**
 * GitHub Releases のインストーラー（Desktop は MSI、Android は APK）を一時フォルダへダウンロードし、公開された SHA-256 と照合する。
 * リダイレクトは 1 回ごとに許可リストで検証する。一致した場合のみ最終ファイルを作り、それ以外は何も残さない。
 */
internal class HttpAppUpdateDownloader(
    private val installerFileName: String = DEFAULT_INSTALLER_FILE_NAME,
    private val directory: () -> File = { Files.createTempDirectory(APP_UPDATE_DIRECTORY_PREFIX).toFile() },
    private val openConnection: (URI) -> HttpURLConnection = { it.toURL().openConnection() as HttpURLConnection },
    private val isAllowedUri: (URI) -> Boolean = { it.isAllowedAppUpdateDownloadUri() },
) : AppUpdateDownloader {
    override fun download(installer: AppInstallerAsset): Flow<AppUpdateDownloadState> =
        channelFlow {
            val dir = directory()
            val target = File(dir, installerFileName)
            val part = File(dir, installerFileName + PART_FILE_SUFFIX)
            var completed = false
            try {
                completed = downloadAndVerify(installer, target, part)
            } catch (e: CancellationException) {
                throw e
            } catch (_: IOException) {
                // 通信切れなど利用者の環境が原因の失敗は、エラーレポートに送らない
                send(AppUpdateDownloadState.Failed(AppUpdateDownloadFailure.DownloadFailed))
            } catch (e: Exception) {
                captureError(e)
                send(AppUpdateDownloadState.Failed(AppUpdateDownloadFailure.DownloadFailed))
            } finally {
                part.delete()
                if (!completed) {
                    target.delete()
                    dir.delete()
                }
            }
        }.flowOn(Dispatchers.IO)

    /** 照合まで成功して [target] を作れた場合のみ true。失敗は状態を送って false を返す。 */
    private suspend fun ProducerScope<AppUpdateDownloadState>.downloadAndVerify(
        installer: AppInstallerAsset,
        target: File,
        part: File,
    ): Boolean {
        val connection = openFollowingRedirects(URI(installer.downloadUrl))
        if (connection == null) {
            send(AppUpdateDownloadState.Failed(AppUpdateDownloadFailure.DownloadFailed))
            return false
        }
        val digest = MessageDigest.getInstance("SHA-256")
        val totalBytes = (connection.contentLengthLong.takeIf { it > 0 } ?: installer.sizeBytes).coerceAtLeast(1)
        try {
            connection.inputStream.use { input ->
                part.outputStream().use { output ->
                    copyWithProgress(input, output, digest, totalBytes, installer.sizeBytes)
                }
            }
        } finally {
            connection.disconnect()
        }
        val actualSha256 = digest.digest().joinToString("") { "%02x".format(it) }
        if (actualSha256 != installer.sha256.lowercase()) {
            send(AppUpdateDownloadState.Failed(AppUpdateDownloadFailure.HashMismatch))
            return false
        }
        Files.move(part.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        send(AppUpdateDownloadState.Completed(target.absolutePath))
        return true
    }

    private suspend fun ProducerScope<AppUpdateDownloadState>.copyWithProgress(
        input: InputStream,
        output: OutputStream,
        digest: MessageDigest,
        totalBytes: Long,
        maxBytes: Long,
    ) {
        val buffer = ByteArray(BUFFER_SIZE_BYTES)
        var downloaded = 0L
        var lastPercent = -1L
        while (true) {
            currentCoroutineContext().ensureActive()
            val read = input.read(buffer)
            if (read < 0) break
            output.write(buffer, 0, read)
            digest.update(buffer, 0, read)
            downloaded += read
            // 公開されたサイズを超える応答は異常とみなし、ディスクを消費する前に中止する
            check(downloaded <= maxBytes) { "受信サイズが公開サイズ($maxBytes)を超えた" }
            val percent = downloaded * PERCENT / totalBytes
            if (percent != lastPercent) {
                lastPercent = percent
                send(AppUpdateDownloadState.Progress(downloaded, totalBytes))
            }
        }
    }

    /** リダイレクトを手動で辿り、各 URI を許可リストで検証する。200 を返した接続だけを返す。 */
    private fun openFollowingRedirects(start: URI): HttpURLConnection? {
        var current = start
        repeat(MAX_REDIRECTS + 1) {
            if (!isAllowedUri(current)) return null
            val connection = openConnection(current)
            connection.instanceFollowRedirects = false
            connection.connectTimeout = APP_UPDATE_DOWNLOAD_TIMEOUT_MS
            connection.readTimeout = APP_UPDATE_DOWNLOAD_TIMEOUT_MS
            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_OK) return connection
            val location = connection.getHeaderField("Location")
            connection.disconnect()
            if (code !in REDIRECT_CODES || location == null) return null
            current = current.resolve(location)
        }
        return null
    }
}

/** GitHub Releases のこのリポジトリの asset、またはその配信先（objects / release-assets.githubusercontent.com）の https URI だけ許可する。 */
internal fun URI.isAllowedAppUpdateDownloadUri(): Boolean {
    if (scheme != "https" || rawFragment != null || rawUserInfo != null || port != -1) return false
    val host = host ?: return false
    val isReleaseAsset =
        host == "github.com" && rawPath?.startsWith("/ai-kurou/KoDriver/releases/download/") == true
    return isReleaseAsset || host in ALLOWED_ASSET_HOSTS
}
