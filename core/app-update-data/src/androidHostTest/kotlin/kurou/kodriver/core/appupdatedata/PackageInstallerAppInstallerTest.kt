@file:Suppress("FunctionNaming")

package kurou.kodriver.core.appupdatedata

import android.app.Application
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.AppInstallFailure
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PackageInstallerAppInstallerTest {
    private val application = ApplicationProvider.getApplicationContext<Application>()
    private val fakePackageManager: PackageManager = mockk()
    private val packageInstaller: PackageInstaller = mockk()
    private val session: PackageInstaller.Session = mockk(relaxUnitFun = true)
    private val sessionParams = slot<PackageInstaller.SessionParams>()
    private val commitSender = slot<IntentSender>()
    private val started = mutableListOf<Intent>()
    private var startActivityFailure: RuntimeException? = null
    private val context =
        object : ContextWrapper(application) {
            override fun getPackageManager(): PackageManager = fakePackageManager

            override fun startActivity(intent: Intent) {
                startActivityFailure?.let { throw it }
                started += intent
            }
        }
    private lateinit var apk: File

    @Before
    fun setUp() {
        apk = File.createTempFile("KoDriver-update", ".apk").apply { writeBytes(byteArrayOf(1, 2, 3)) }
    }

    @After
    fun tearDown() {
        apk.delete()
    }

    private fun allowInstall(allowed: Boolean) {
        every { fakePackageManager.canRequestPackageInstalls() } returns allowed
    }

    private fun stubSession(output: ByteArrayOutputStream) {
        every { fakePackageManager.packageInstaller } returns packageInstaller
        every { packageInstaller.createSession(capture(sessionParams)) } returns SESSION_ID
        every { packageInstaller.openSession(SESSION_ID) } returns session
        every { session.openWrite("base.apk", 0, 3) } returns output
        every { session.commit(capture(commitSender)) } returns Unit
    }

    private fun verifyCommitted(output: ByteArrayOutputStream) {
        assertEquals(listOf<Byte>(1, 2, 3), output.toByteArray().toList())
        verify(exactly = 1) { fakePackageManager.canRequestPackageInstalls() }
        verify(exactly = 1) { fakePackageManager.packageInstaller }
        verify(exactly = 1) { packageInstaller.createSession(sessionParams.captured) }
        verify(exactly = 1) { packageInstaller.openSession(SESSION_ID) }
        verify(exactly = 1) { session.openWrite("base.apk", 0, 3) }
        verify(exactly = 1) { session.fsync(output) }
        verify(exactly = 1) { session.commit(commitSender.captured) }
        verify(exactly = 1) { session.close() }
        confirmVerified(fakePackageManager, packageInstaller, session)
    }

    @Test
    fun `installは前回の失敗を捨て今回の失敗だけを待機側へ渡す`() =
        runTest {
            allowInstall(true)
            stubSession(ByteArrayOutputStream())
            AppInstallFailureChannel.failures.trySend(AppInstallFailure.Other)
            val installer = PackageInstallerAppInstaller(context)

            assertTrue(installer.install(apk.absolutePath))
            AppInstallFailureChannel.failures.trySend(AppInstallFailure.SignatureMismatch)

            assertEquals(AppInstallFailure.SignatureMismatch, installer.awaitInstallFailure())
        }

    @Test
    fun `未許可のときinstallはfalseを返し許可画面を開かずセッションも作らない`() =
        runTest {
            allowInstall(false)

            assertFalse(PackageInstallerAppInstaller(context).install(apk.absolutePath))

            assertTrue(started.isEmpty())
            verify(exactly = 1) { fakePackageManager.canRequestPackageInstalls() }
            confirmVerified(fakePackageManager, packageInstaller, session)
        }

    @Test
    fun `許可状態をそのまま返す`() =
        runTest {
            every { fakePackageManager.canRequestPackageInstalls() } returnsMany listOf(false, true)
            val installer = PackageInstallerAppInstaller(context)

            assertFalse(installer.isInstallPermitted())
            assertTrue(installer.isInstallPermitted())

            verify(exactly = 2) { fakePackageManager.canRequestPackageInstalls() }
            confirmVerified(fakePackageManager, packageInstaller, session)
        }

    @Test
    fun `許可の要求で提供元不明アプリの許可画面を開く`() {
        PackageInstallerAppInstaller(context).requestInstallPermission()

        val intent = started.single()
        assertEquals(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, intent.action)
        assertEquals("package:${application.packageName}", intent.dataString)
        assertTrue(intent.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
        confirmVerified(fakePackageManager, packageInstaller, session)
    }

    @Test
    fun `許可画面を開けなくても例外にしない`() {
        startActivityFailure = IllegalStateException("no settings")

        PackageInstallerAppInstaller(context).requestInstallPermission()

        assertTrue(started.isEmpty())
        confirmVerified(fakePackageManager, packageInstaller, session)
    }

    @Test
    fun `許可済みのときAPKをセッションへ書き込みコミットしてtrueを返す`() =
        runTest {
            val output = ByteArrayOutputStream()
            allowInstall(true)
            stubSession(output)

            assertTrue(PackageInstallerAppInstaller(context).install(apk.absolutePath))

            verifyCommitted(output)
        }

    @Test
    fun `Android12未満でもコミットしてtrueを返す`() =
        runTest {
            val output = ByteArrayOutputStream()
            allowInstall(true)
            stubSession(output)

            assertTrue(PackageInstallerAppInstaller(context, sdkInt = Build.VERSION_CODES.R).install(apk.absolutePath))

            verifyCommitted(output)
        }

    @Test
    fun `書き込みに失敗したときセッションを破棄してfalseを返す`() =
        runTest {
            allowInstall(true)
            every { fakePackageManager.packageInstaller } returns packageInstaller
            every { packageInstaller.createSession(capture(sessionParams)) } returns SESSION_ID
            every { packageInstaller.openSession(SESSION_ID) } returns session
            every { session.openWrite("base.apk", 0, 3) } throws IOException("disk full")
            every { packageInstaller.abandonSession(SESSION_ID) } returns Unit

            assertFalse(PackageInstallerAppInstaller(context).install(apk.absolutePath))

            verify(exactly = 1) { fakePackageManager.canRequestPackageInstalls() }
            verify(exactly = 1) { fakePackageManager.packageInstaller }
            verify(exactly = 1) { packageInstaller.createSession(sessionParams.captured) }
            verify(exactly = 1) { packageInstaller.openSession(SESSION_ID) }
            verify(exactly = 1) { session.openWrite("base.apk", 0, 3) }
            verify(exactly = 1) { packageInstaller.abandonSession(SESSION_ID) }
            verify(exactly = 1) { session.close() }
            confirmVerified(fakePackageManager, packageInstaller, session)
        }

    @Test
    fun `キャンセルは握りつぶさず再スローする`() =
        runTest {
            allowInstall(true)
            every { fakePackageManager.packageInstaller } returns packageInstaller
            every { packageInstaller.createSession(capture(sessionParams)) } throws CancellationException("cancel")

            assertFailsWith<CancellationException> {
                PackageInstallerAppInstaller(context).install(apk.absolutePath)
            }

            verify(exactly = 1) { fakePackageManager.canRequestPackageInstalls() }
            verify(exactly = 1) { fakePackageManager.packageInstaller }
            verify(exactly = 1) { packageInstaller.createSession(sessionParams.captured) }
            confirmVerified(fakePackageManager, packageInstaller, session)
        }

    private companion object {
        const val SESSION_ID = 7
    }
}
