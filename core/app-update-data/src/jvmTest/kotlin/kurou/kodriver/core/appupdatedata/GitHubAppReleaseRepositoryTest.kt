package kurou.kodriver.core.appupdatedata

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.AppInstallerAsset
import java.net.URI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class GitHubAppReleaseRepositoryTest {
    @Test
    fun `tag_nameを含むJSONのときAppUpdateとして返す`() =
        runTest {
            val repository =
                GitHubAppReleaseRepository(
                    fetch = { """{"tag_name":"v1.2.3","name":"Release 1.2.3"}""" },
                )

            val update = repository.getLatestRelease()

            assertEquals("v1.2.3", update?.tagName)
        }

    @Test
    fun `最新リリースを取得できないときnullを返す`() =
        runTest {
            listOf<Pair<String, suspend () -> String?>>(
                "fetchがnull" to { null },
                "tag_nameが含まれない" to { """{"message":"Not Found"}""" },
                "tag_nameがnull" to { """{"tag_name":null}""" },
                "fetchが例外をスロー" to { error("network error") },
            ).forEach { (case, fetch) ->
                val repository = GitHubAppReleaseRepository(fetch = fetch)

                assertNull(repository.getLatestRelease(), case)
            }
        }

    @Test
    fun `fetchがCancellationExceptionをスローするとき再スローする`() =
        runTest {
            val repository = GitHubAppReleaseRepository(fetch = { throw CancellationException() })

            assertFailsWith<CancellationException> { repository.getLatestRelease() }
        }

    @Test
    fun `GitHubの最新リリースURLだけ許可する`() {
        listOf(
            "https://api.github.com/repos/ai-kurou/KoDriver/releases/latest" to true,
            "http://api.github.com/repos/ai-kurou/KoDriver/releases/latest" to false,
            "https://example.com/repos/ai-kurou/KoDriver/releases/latest" to false,
            "https://api.github.com/repos/other-owner/OtherRepo/releases/latest" to false,
            "https://api.github.com/repos/ai-kurou/KoDriver/releases/latest?redirect=https://example.com" to false,
            "https://api.github.com/repos/ai-kurou/KoDriver/releases/latest#fragment" to false,
        ).forEach { (uri, expected) ->
            assertEquals(expected, URI(uri).isAllowedGitHubLatestReleaseUri(), uri)
        }
    }

    @Test
    fun `MSIのassetとsha256のdigestがあるときインストーラー情報を返す`() =
        runTest {
            val repository =
                GitHubAppReleaseRepository(fetch = { releaseJson(assets = listOf(msiAsset(), apkAsset())) })

            val update = repository.getLatestRelease()

            assertEquals(
                AppInstallerAsset(
                    downloadUrl = MSI_URL,
                    sha256 = SHA256,
                    sizeBytes = 1_234L,
                ),
                update?.installer,
            )
        }

    @Test
    fun `拡張子にapkを指定したときAPKのassetをインストーラー情報として返す`() =
        runTest {
            val repository =
                GitHubAppReleaseRepository(
                    installerExtension = ".apk",
                    fetch = { releaseJson(assets = listOf(msiAsset(), apkAsset())) },
                )

            assertEquals(
                AppInstallerAsset(downloadUrl = "https://example.com/a.apk", sha256 = SHA256, sizeBytes = 10L),
                repository.getLatestRelease()?.installer,
            )
        }

    @Test
    fun `digestの大文字は小文字に正規化する`() =
        runTest {
            val repository =
                GitHubAppReleaseRepository(
                    fetch = { releaseJson(assets = listOf(msiAsset(digest = "sha256:${SHA256.uppercase()}"))) },
                )

            assertEquals(SHA256, repository.getLatestRelease()?.installer?.sha256)
        }

    @Test
    fun `インストーラー情報が揃わないときinstallerをnullにしてリリース自体は返す`() =
        runTest {
            listOf(
                "assetsがない" to """{"tag_name":"v1.2.3"}""",
                "assetsが配列でない" to """{"tag_name":"v1.2.3","assets":"x"}""",
                "assetsが空" to releaseJson(assets = emptyList()),
                "MSIがない" to releaseJson(assets = listOf(apkAsset())),
                "assetがオブジェクトでない" to """{"tag_name":"v1.2.3","assets":[1]}""",
                "URLがない" to releaseJson(assets = listOf(msiAsset(url = null))),
                "digestがない" to releaseJson(assets = listOf(msiAsset(digest = null))),
                "digestがsha256でない" to releaseJson(assets = listOf(msiAsset(digest = "md5:$SHA256"))),
                "digestの長さが違う" to releaseJson(assets = listOf(msiAsset(digest = "sha256:abc"))),
                "digestが16進でない" to releaseJson(assets = listOf(msiAsset(digest = "sha256:${"g".repeat(64)}"))),
                "sizeがない" to releaseJson(assets = listOf(msiAsset(size = null))),
                "sizeが0" to releaseJson(assets = listOf(msiAsset(size = 0))),
            ).forEach { (case, body) ->
                val update = GitHubAppReleaseRepository(fetch = { body }).getLatestRelease()

                assertEquals("v1.2.3", update?.tagName, case)
                assertNull(update?.installer, case)
            }
        }

    private fun releaseJson(assets: List<String>): String =
        """{"tag_name":"v1.2.3","assets":[${assets.joinToString(",")}]}"""

    private fun msiAsset(
        url: String? = MSI_URL,
        digest: String? = "sha256:$SHA256",
        size: Long? = 1_234L,
    ): String =
        buildString {
            append("""{"name":"KoDriver-windows-1.2.3.msi"""")
            if (url != null) append(""","browser_download_url":"$url"""")
            if (digest != null) append(""","digest":"$digest"""")
            if (size != null) append(""","size":$size""")
            append("}")
        }

    private fun apkAsset(): String =
        """{"name":"KoDriver-android-1.2.3.apk","browser_download_url":"https://example.com/a.apk","digest":"sha256:$SHA256","size":10}"""

    private companion object {
        const val MSI_URL = "https://github.com/ai-kurou/KoDriver/releases/download/v1.2.3/KoDriver-windows-1.2.3.msi"
        const val SHA256 = "105c2c97a3521292aa89a79918b9bf461f00e2ac25a37493541329eb0474c684"
    }
}
