package kurou.kodriver.core.appupdatedata

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.model.APP_RELEASE_CHECK_TIMEOUT_MS
import kurou.kodriver.domain.model.AppInstallerAsset
import kurou.kodriver.domain.model.AppUpdate
import kurou.kodriver.domain.repository.AppUpdateRepository
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI

private const val LATEST_RELEASE_URL =
    "https://api.github.com/repos/ai-kurou/KoDriver/releases/latest"

internal class GitHubAppReleaseRepository(
    /** `AppUpdate.installer` に載せる asset の拡張子（Desktop は MSI、Android は APK）。 */
    private val installerExtension: String = DEFAULT_INSTALLER_EXTENSION,
    private val fetch: suspend () -> String? = { fetchLatestReleaseBody() },
) : AppUpdateRepository {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun getLatestRelease(): AppUpdate? =
        withContext(Dispatchers.IO) {
            try {
                val body = fetch() ?: return@withContext null
                val release = json.parseToJsonElement(body).jsonObject
                val tagName = release["tag_name"]?.jsonPrimitive?.contentOrNull
                tagName?.let { AppUpdate(tagName = it, installer = parseInstaller(release, installerExtension)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                captureError(e)
                null
            }
        }
}

internal const val DEFAULT_INSTALLER_EXTENSION = ".msi"
private const val SHA256_DIGEST_PREFIX = "sha256:"
private const val SHA256_HEX_LENGTH = 64

/** リリースの assets から [extension] のインストーラーを探し、公開されている SHA-256（`digest`）とともに返す。揃わない場合は null。 */
private fun parseInstaller(
    release: JsonObject,
    extension: String,
): AppInstallerAsset? {
    val asset =
        (release["assets"] as? JsonArray)
            ?.firstNotNullOfOrNull { element ->
                (element as? JsonObject)?.takeIf { it.stringOrNull("name")?.endsWith(extension) == true }
            } ?: return null
    val downloadUrl = asset.stringOrNull("browser_download_url") ?: return null
    val sha256 =
        asset
            .stringOrNull("digest")
            ?.takeIf { it.startsWith(SHA256_DIGEST_PREFIX) }
            ?.removePrefix(SHA256_DIGEST_PREFIX)
            ?.lowercase()
            ?.takeIf { it.length == SHA256_HEX_LENGTH && it.all { c -> c in '0'..'9' || c in 'a'..'f' } }
            ?: return null
    val sizeBytes = (asset["size"] as? JsonPrimitive)?.longOrNull?.takeIf { it > 0 } ?: return null
    return AppInstallerAsset(downloadUrl = downloadUrl, sha256 = sha256, sizeBytes = sizeBytes)
}

private fun JsonObject.stringOrNull(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull

@Suppress("UNENCRYPTED_SOCKET")
internal fun fetchLatestReleaseBody(
    releaseUri: URI = URI(LATEST_RELEASE_URL),
    openConnection: (URI) -> HttpURLConnection = { it.toURL().openConnection() as HttpURLConnection },
): String? {
    return try {
        if (!releaseUri.isAllowedGitHubLatestReleaseUri()) return null
        val connection = openConnection(releaseUri)
        connection.setRequestProperty("Accept", "application/vnd.github+json")
        connection.connectTimeout = APP_RELEASE_CHECK_TIMEOUT_MS
        connection.readTimeout = APP_RELEASE_CHECK_TIMEOUT_MS
        if (connection.responseCode != HttpURLConnection.HTTP_OK) return null
        connection.inputStream.bufferedReader().readText()
    } catch (_: IOException) {
        // オフラインや DNS ブロックなど通信起因の失敗は利用者側の環境要因のため、エラーレポートに送らない
        null
    } catch (e: Exception) {
        captureError(e)
        null
    }
}

internal fun URI.isAllowedGitHubLatestReleaseUri(): Boolean =
    scheme == "https" &&
        host == "api.github.com" &&
        rawPath == "/repos/ai-kurou/KoDriver/releases/latest" &&
        rawQuery == null &&
        rawFragment == null
