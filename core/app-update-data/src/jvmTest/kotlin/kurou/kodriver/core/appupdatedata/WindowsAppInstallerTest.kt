package kurou.kodriver.core.appupdatedata

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import kurou.kodriver.domain.captureError
import java.io.IOException
import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WindowsAppInstallerTest {
    private fun installer(
        isWindows: Boolean = true,
        appPath: String? = "C:\\Users\\a b\\KoDriver\\KoDriver.exe",
        exitRequester: AppExitRequester = AppExitRequester(),
        startProcess: (List<String>) -> Unit = {},
    ) = WindowsAppInstaller(isWindows, 1234L, appPath, exitRequester, startProcess)

    @Test
    fun `Windows以外ではプロセスを起動せず終了も依頼しない`() =
        runTest {
            var started = false
            val requester = AppExitRequester()

            assertFalse(installer(isWindows = false, exitRequester = requester) { started = true }.install("a.msi"))
            assertFalse(started)
            assertNull(withTimeoutOrNull(1) { requester.requests.first() })
        }

    @Test
    fun `起動できたらランチャーを起動して終了を依頼する`() =
        runTest {
            var command: List<String> = emptyList()
            val requester = AppExitRequester()

            assertTrue(installer(exitRequester = requester) { command = it }.install("C:\\tmp\\KoDriver.msi"))

            assertEquals("powershell.exe", command.first())
            assertEquals("-EncodedCommand", command[command.size - 2])
            val script = String(Base64.getDecoder().decode(command.last()), Charsets.UTF_16LE)
            assertEquals(installer().buildScript("C:\\tmp\\KoDriver.msi"), script)
            assertEquals(Unit, requester.requests.first())
        }

    @Test
    fun `スクリプトはPID待機とmsiexecと再起動を含み引用符を二重にする`() {
        val script = installer(appPath = "C:\\it's\\KoDriver.exe").buildScript("C:\\tmp\\it's.msi")

        assertTrue(script.contains("Wait-Process -Id 1234"))
        assertTrue(script.contains("'/i', '\"C:\\tmp\\it''s.msi\"', '/passive', '/norestart'"))
        val appPath = "'C:\\it''s\\KoDriver.exe'"
        assertTrue(script.contains("-eq 3010"))
        // 終了コードに関係なく exe が残っていれば起動し直し、失敗時だけ引数を付ける
        val start = "Start-Process -FilePath $appPath"
        assertTrue(
            script.contains(
                "if (Test-Path -LiteralPath $appPath) { if (\$ok) { $start } else { $start -ArgumentList '--update-failed' } }",
            ),
        )
    }

    @Test
    fun `再起動するexeが不明ならmsiexecだけを実行する`() {
        assertFalse(installer(appPath = null).buildScript("a.msi").contains("Test-Path"))
    }

    @Test
    fun `プロセスを起動できなければfalseを返し終了を依頼しない`() =
        runTest {
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            try {
                listOf(IOException("fail"), SecurityException("denied")).forEach { error ->
                    every { captureError(error) } returns Unit
                    val requester = AppExitRequester()

                    assertFalse(installer(exitRequester = requester) { throw error }.install("a.msi"))
                    assertNull(withTimeoutOrNull(1) { requester.requests.first() })
                    verify(exactly = 1) { captureError(error) }
                }
                confirmVerified(errorCapture)
            } finally {
                unmockkStatic(errorCapture)
            }
        }
}
