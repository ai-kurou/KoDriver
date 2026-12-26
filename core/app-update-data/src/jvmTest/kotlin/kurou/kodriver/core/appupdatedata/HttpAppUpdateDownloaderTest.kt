package kurou.kodriver.core.appupdatedata

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.model.AppInstallerAsset
import kurou.kodriver.domain.model.AppUpdateDownloadFailure
import kurou.kodriver.domain.model.AppUpdateDownloadState
import java.io.File
import java.net.InetSocketAddress
import java.net.URI
import java.nio.file.Files
import java.security.MessageDigest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class HttpAppUpdateDownloaderTest {
    private lateinit var server: HttpServer
    private lateinit var directory: File
    private val content = ByteArray(200_000) { (it % 251).toByte() }
    private val contentSha256 =
        MessageDigest
            .getInstance(
                "SHA-256",
            ).digest(content)
            .joinToString("") { "%02x".format(it) }

    @BeforeTest
    fun setUp() {
        directory = Files.createTempDirectory("kodriver-update-test").toFile()
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/ok") { it.respond(200, content) }
        server.createContext("/missing") { it.respond(404, ByteArray(0)) }
        server.createContext("/redirect") { it.redirect(302, "/ok") }
        server.createContext("/redirect-without-location") { it.respond(302, ByteArray(0)) }
        server.createContext("/redirect-loop") { it.redirect(302, "/redirect-loop") }
        server.createContext("/redirect-disallowed") { it.redirect(302, "http://other.example.com/ok") }
        server.createContext("/oversized") { it.respond(200, content + content) }
        server.createContext("/slow") { exchange ->
            exchange.sendResponseHeaders(200, content.size.toLong())
            exchange.responseBody.write(content, 0, 100_000)
            exchange.responseBody.flush()
            Thread.sleep(2_000)
            exchange.close()
        }
        server.createContext("/truncated") { exchange ->
            exchange.sendResponseHeaders(200, content.size.toLong())
            exchange.responseBody.write(content, 0, 1_000)
            exchange.close()
        }
        server.start()
    }

    @AfterTest
    fun tearDown() {
        server.stop(0)
        directory.deleteRecursively()
    }

    private fun url(path: String) = "http://127.0.0.1:${server.address.port}$path"

    private fun asset(
        path: String,
        sha256: String = contentSha256,
    ) = AppInstallerAsset(downloadUrl = url(path), sha256 = sha256, sizeBytes = content.size.toLong())

    private fun downloader() =
        HttpAppUpdateDownloader(
            directory = { directory },
            isAllowedUri = { it.host == "127.0.0.1" },
        )

    private fun HttpExchange.respond(
        code: Int,
        body: ByteArray,
    ) {
        sendResponseHeaders(code, if (body.isEmpty()) -1 else body.size.toLong())
        if (body.isNotEmpty()) responseBody.write(body)
        close()
    }

    private fun HttpExchange.redirect(
        code: Int,
        location: String,
    ) {
        responseHeaders.add("Location", location)
        sendResponseHeaders(code, -1)
        close()
    }

    @Test
    fun `ハッシュが一致するとき進捗を流し検証済みファイルだけを残す`() =
        runTest {
            val states = downloader().download(asset("/ok")).toList()

            val completed = assertIs<AppUpdateDownloadState.Completed>(states.last())
            assertContentEquals(content, File(completed.filePath).readBytes())
            val progress = states.dropLast(1).map { assertIs<AppUpdateDownloadState.Progress>(it) }
            assertTrue(progress.isNotEmpty())
            assertEquals(content.size.toLong(), progress.last().downloadedBytes)
            assertEquals(content.size.toLong(), progress.last().totalBytes)
            assertEquals(listOf("KoDriver-update.msi"), directory.list().orEmpty().toList())

            val apkDownloader =
                HttpAppUpdateDownloader(
                    installerFileName = "KoDriver-update.apk",
                    directory = { directory },
                    isAllowedUri = { it.host == "127.0.0.1" },
                )
            val apk = assertIs<AppUpdateDownloadState.Completed>(apkDownloader.download(asset("/ok")).toList().last())
            assertEquals(File(directory, "KoDriver-update.apk").absolutePath, apk.filePath)
            assertEquals(listOf("KoDriver-update.apk", "KoDriver-update.msi"), directory.list().orEmpty().sorted())
        }

    @Test
    fun `公開ハッシュの大文字小文字は区別しない`() =
        runTest {
            val states = downloader().download(asset("/ok", sha256 = contentSha256.uppercase())).toList()

            assertIs<AppUpdateDownloadState.Completed>(states.last())
        }

    @Test
    fun `リダイレクトを辿ってダウンロードする`() =
        runTest {
            val states = downloader().download(asset("/redirect")).toList()

            assertIs<AppUpdateDownloadState.Completed>(states.last())
        }

    @Test
    fun `ハッシュが一致しないときHashMismatchを流しファイルを残さない`() =
        runTest {
            val states = downloader().download(asset("/ok", sha256 = "0".repeat(64))).toList()

            assertEquals(AppUpdateDownloadState.Failed(AppUpdateDownloadFailure.HashMismatch), states.last())
            assertTrue(states.none { it is AppUpdateDownloadState.Completed })
            assertEquals(emptyList(), directory.list().orEmpty().toList())
        }

    @Test
    fun `本文が途中で切れて内容が変わったときHashMismatchを流しファイルを残さない`() =
        runTest {
            val states = downloader().download(asset("/truncated")).toList()

            assertEquals(AppUpdateDownloadState.Failed(AppUpdateDownloadFailure.HashMismatch), states.last())
            assertEquals(emptyList(), directory.list().orEmpty().toList())
        }

    @Test
    fun `既存の古いファイルは失敗時に削除する`() =
        runTest {
            File(directory, "KoDriver-update.msi").writeText("old")

            downloader().download(asset("/ok", sha256 = "0".repeat(64))).toList()

            assertEquals(emptyList(), directory.list().orEmpty().toList())
        }

    @Test
    fun `ダウンロードできないときDownloadFailedを流しファイルを残さない`() =
        runTest {
            listOf(
                "404" to "/missing",
                "Locationのないリダイレクト" to "/redirect-without-location",
                "リダイレクトの上限超過" to "/redirect-loop",
                "許可されないリダイレクト先" to "/redirect-disallowed",
                "接続できない" to "http://127.0.0.1:1/ok",
            ).forEach { (case, path) ->
                val installer = if (path.startsWith("http")) asset("/ok").copy(downloadUrl = path) else asset(path)
                val states = downloader().download(installer).toList()

                assertEquals(
                    AppUpdateDownloadState.Failed(AppUpdateDownloadFailure.DownloadFailed),
                    states.last(),
                    case,
                )
                assertEquals(emptyList(), directory.list().orEmpty().toList(), case)
            }
        }

    @Test
    fun `通信の失敗はエラーレポートに送らず、それ以外の失敗は送る`() =
        runTest {
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            try {
                val failure = IllegalStateException("unexpected")
                every { captureError(failure) } returns Unit
                every { captureError(match { it is IllegalStateException && it !== failure }) } returns Unit

                downloader().download(asset("/ok").copy(downloadUrl = "http://127.0.0.1:1/ok")).toList()
                directory.mkdirs() // 直前の失敗で削除されるため作り直す
                val oversized = downloader().download(asset("/oversized")).toList()
                assertEquals(AppUpdateDownloadState.Failed(AppUpdateDownloadFailure.DownloadFailed), oversized.last())
                assertEquals(emptyList(), directory.list().orEmpty().toList())
                HttpAppUpdateDownloader(
                    directory = { directory.apply { mkdirs() } },
                    openConnection = { throw failure },
                    isAllowedUri = { true },
                ).download(asset("/ok")).toList()

                verify(exactly = 1) { captureError(match { it is IllegalStateException && it !== failure }) }
                verify(exactly = 1) { captureError(failure) }
                confirmVerified(errorCapture)
            } finally {
                unmockkStatic(errorCapture)
            }
        }

    @Test
    fun `ダウンロード途中でキャンセルしたときファイルを残さない`() =
        runTest {
            val first = downloader().download(asset("/slow")).first()

            assertIs<AppUpdateDownloadState.Progress>(first)
            // 読み取り中のブロッキング read が戻った後に後始末されるため、完了を待つ
            val deadline = System.currentTimeMillis() + 10_000
            while (directory.exists() && System.currentTimeMillis() < deadline) Thread.sleep(50)
            assertEquals(emptyList(), directory.list().orEmpty().toList())
        }

    @Test
    fun `許可されないURIのとき接続せずDownloadFailedを流す`() =
        runTest {
            val downloader =
                HttpAppUpdateDownloader(
                    directory = { directory },
                    openConnection = { error("接続してはいけない: $it") },
                )

            val states = downloader.download(asset("/ok")).toList()

            assertEquals(
                listOf(AppUpdateDownloadState.Failed(AppUpdateDownloadFailure.DownloadFailed)),
                states,
            )
        }

    @Test
    fun `保存先を指定しないとき一時フォルダに保存する`() =
        runTest {
            val states =
                HttpAppUpdateDownloader(
                    isAllowedUri = { it.host == "127.0.0.1" },
                ).download(asset("/ok")).toList()

            val completed = assertIs<AppUpdateDownloadState.Completed>(states.last())
            val file = File(completed.filePath)
            try {
                assertContentEquals(content, file.readBytes())
            } finally {
                file.parentFile.deleteRecursively()
            }
        }

    @Test
    fun `GitHubのこのリポジトリのassetと配信先のhttpsだけ許可する`() {
        listOf(
            "https://github.com/ai-kurou/KoDriver/releases/download/v1.0.0/KoDriver-windows-1.0.0.msi" to true,
            "https://release-assets.githubusercontent.com/github-production-release-asset/1/a.msi?sig=x" to true,
            "https://objects.githubusercontent.com/a.msi" to true,
            "http://github.com/ai-kurou/KoDriver/releases/download/v1.0.0/a.msi" to false,
            "https://github.com/other/Repo/releases/download/v1.0.0/a.msi" to false,
            "https://github.com/ai-kurou/KoDriver/archive/main.zip" to false,
            "https://raw.githubusercontent.com/ai-kurou/KoDriver/main/a.msi" to false,
            "https://githubusercontent.com.evil.example/a.msi" to false,
            "https://evilgithubusercontent.com/a.msi" to false,
            "https://user@github.com/ai-kurou/KoDriver/releases/download/v1/a.msi" to false,
            "https://github.com:8443/ai-kurou/KoDriver/releases/download/v1/a.msi" to false,
            "https://github.com/ai-kurou/KoDriver/releases/download/v1/a.msi#x" to false,
            "mailto:a@example.com" to false,
        ).forEach { (uri, expected) ->
            assertEquals(expected, URI(uri).isAllowedAppUpdateDownloadUri(), uri)
        }
    }
}
