@file:Suppress("FunctionNaming")

package kurou.kodriver.core.appupdatedata

import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageInstaller
import androidx.test.core.app.ApplicationProvider
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.model.AppInstallFailure
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppInstallResultReceiverTest {
    private val application = ApplicationProvider.getApplicationContext<Application>()
    private val started = mutableListOf<Intent>()
    private var startActivityFailure: RuntimeException? = null
    private val context: Context =
        object : ContextWrapper(application) {
            override fun startActivity(intent: Intent) {
                startActivityFailure?.let { throw it }
                started += intent
            }
        }
    private val receiver = AppInstallResultReceiver()
    private val files = mutableListOf<File>()

    @After
    fun tearDown() {
        AppInstallFailureChannel.failures.tryReceive()
        files.forEach { it.delete() }
    }

    private fun apk(directory: File): File {
        val file = File.createTempFile("KoDriver-update", ".apk", directory)
        files += file
        return file
    }

    private fun result(
        status: Int,
        file: File? = null,
        confirmation: Intent? = null,
    ) = Intent()
        .putExtra(PackageInstaller.EXTRA_STATUS, status)
        .also { intent ->
            file?.let { intent.putExtra(EXTRA_INSTALLER_FILE_PATH, it.absolutePath) }
            confirmation?.let { intent.putExtra(Intent.EXTRA_INTENT, it) }
        }

    @Test
    fun `確認が必要なとき確認画面を新しいタスクで起動する`() {
        val confirmation = Intent("test.CONFIRM")

        receiver.onReceive(context, result(PackageInstaller.STATUS_PENDING_USER_ACTION, confirmation = confirmation))

        val intent = started.single()
        assertEquals("test.CONFIRM", intent.action)
        assertTrue(intent.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
    }

    @Test
    fun `確認が必要でも確認画面のIntentがなければ何もしない`() {
        receiver.onReceive(context, result(PackageInstaller.STATUS_PENDING_USER_ACTION))

        assertTrue(started.isEmpty())
    }

    @Test
    fun `確認画面を起動できなくても例外を投げない`() {
        startActivityFailure = IllegalStateException("blocked")

        receiver.onReceive(
            context,
            result(PackageInstaller.STATUS_PENDING_USER_ACTION, confirmation = Intent("test.CONFIRM")),
        )

        assertTrue(started.isEmpty())
    }

    @Test
    fun `成功と失敗ではキャッシュ領域のAPKを削除する`() {
        listOf(PackageInstaller.STATUS_SUCCESS, PackageInstaller.STATUS_FAILURE).forEach { status ->
            val file = apk(application.cacheDir)

            receiver.onReceive(context, result(status, file))

            assertFalse(file.exists(), "status=$status")
        }
    }

    @Test
    fun `キャッシュ領域の外のファイルは削除しない`() {
        val outside = apk(File(requireNotNull(System.getProperty("java.io.tmpdir"))))

        receiver.onReceive(context, result(PackageInstaller.STATUS_SUCCESS, outside))

        assertTrue(outside.exists())
    }

    @Test
    fun `ファイルパスがなければ削除せず終了する`() {
        receiver.onReceive(context, result(PackageInstaller.STATUS_SUCCESS))

        assertTrue(started.isEmpty())
    }

    @Test
    fun `失敗は理由を分類して待機側へ通知する`() {
        mapOf(
            PackageInstaller.STATUS_FAILURE_CONFLICT to AppInstallFailure.SignatureMismatch,
            PackageInstaller.STATUS_FAILURE_INCOMPATIBLE to AppInstallFailure.Other,
            PackageInstaller.STATUS_FAILURE_ABORTED to AppInstallFailure.Other,
        ).forEach { (status, expected) ->
            receiver.onReceive(context, result(status))

            assertEquals(expected, AppInstallFailureChannel.failures.tryReceive().getOrNull(), "status=$status")
        }
    }

    @Test
    fun `利用者のキャンセルはエラーレポートに送らず、それ以外の失敗は送る`() {
        val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
        mockkStatic(errorCapture)
        try {
            every { captureError(match { it.message.orEmpty().contains("status=") }) } returns Unit

            receiver.onReceive(context, result(PackageInstaller.STATUS_FAILURE_ABORTED))
            receiver.onReceive(context, result(PackageInstaller.STATUS_FAILURE))

            verify(exactly = 1) {
                captureError(match { it.message.orEmpty().contains("status=${PackageInstaller.STATUS_FAILURE}）") })
            }
            confirmVerified(errorCapture)
        } finally {
            unmockkStatic(errorCapture)
        }
    }

    @Test
    fun `成功と確認待ちでは失敗を通知しない`() {
        receiver.onReceive(context, result(PackageInstaller.STATUS_SUCCESS))
        receiver.onReceive(context, result(PackageInstaller.STATUS_PENDING_USER_ACTION))

        assertTrue(AppInstallFailureChannel.failures.tryReceive().isFailure)
    }
}
