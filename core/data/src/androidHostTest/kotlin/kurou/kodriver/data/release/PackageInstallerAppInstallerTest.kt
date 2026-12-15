@file:Suppress("FunctionNaming")

package kurou.kodriver.data.release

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
import kotlinx.coroutines.test.runTest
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
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PackageInstallerAppInstallerTest {
    private val application = ApplicationProvider.getApplicationContext<Application>()
    private val fakePackageManager: PackageManager = mockk()
    private val packageInstaller: PackageInstaller = mockk()
    private val session: PackageInstaller.Session = mockk(relaxUnitFun = true)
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
        every { packageInstaller.createSession(any()) } returns SESSION_ID
        every { packageInstaller.openSession(SESSION_ID) } returns session
        every { session.openWrite("base.apk", 0, 3) } returns output
    }

    @Test
    fun `未許可のとき許可画面を開いてfalseを返しセッションを作らない`() =
        runTest {
            allowInstall(false)

            assertFalse(PackageInstallerAppInstaller(context).install(apk.absolutePath))

            val intent = started.single()
            assertEquals(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, intent.action)
            assertEquals("package:${application.packageName}", intent.dataString)
            assertTrue(intent.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
            verify(exactly = 1) { fakePackageManager.canRequestPackageInstalls() }
            confirmVerified(fakePackageManager, packageInstaller, session)
        }

    @Test
    fun `未許可で許可画面を開けなくてもfalseを返す`() =
        runTest {
            allowInstall(false)
            startActivityFailure = IllegalStateException("no settings")

            assertFalse(PackageInstallerAppInstaller(context).install(apk.absolutePath))

            assertTrue(started.isEmpty())
        }

    @Test
    fun `許可済みのときAPKをセッションへ書き込みコミットしてtrueを返す`() =
        runTest {
            val output = ByteArrayOutputStream()
            allowInstall(true)
            stubSession(output)
            val sender = slot<IntentSender>()
            every { session.commit(capture(sender)) } returns Unit

            assertTrue(PackageInstallerAppInstaller(context).install(apk.absolutePath))

            assertEquals(listOf<Byte>(1, 2, 3), output.toByteArray().toList())
            assertNotNull(sender.captured)
            verify(exactly = 1) { fakePackageManager.canRequestPackageInstalls() }
            verify(exactly = 1) { fakePackageManager.packageInstaller }
            verify(exactly = 1) { packageInstaller.createSession(any()) }
            verify(exactly = 1) { packageInstaller.openSession(SESSION_ID) }
            verify(exactly = 1) { session.openWrite("base.apk", 0, 3) }
            verify(exactly = 1) { session.fsync(output) }
            verify(exactly = 1) { session.commit(sender.captured) }
            verify(exactly = 1) { session.close() }
            confirmVerified(fakePackageManager, packageInstaller, session)
        }

    @Test
    fun `Android12未満でもコミットしてtrueを返す`() =
        runTest {
            val output = ByteArrayOutputStream()
            allowInstall(true)
            stubSession(output)
            every { session.commit(any()) } returns Unit

            assertTrue(PackageInstallerAppInstaller(context, sdkInt = Build.VERSION_CODES.R).install(apk.absolutePath))

            verify(exactly = 1) { session.commit(any()) }
        }

    @Test
    fun `書き込みに失敗したときセッションを破棄してfalseを返す`() =
        runTest {
            allowInstall(true)
            every { fakePackageManager.packageInstaller } returns packageInstaller
            every { packageInstaller.createSession(any()) } returns SESSION_ID
            every { packageInstaller.openSession(SESSION_ID) } returns session
            every { session.openWrite("base.apk", 0, 3) } throws IOException("disk full")
            every { packageInstaller.abandonSession(SESSION_ID) } returns Unit

            assertFalse(PackageInstallerAppInstaller(context).install(apk.absolutePath))

            verify(exactly = 1) { packageInstaller.abandonSession(SESSION_ID) }
            verify(exactly = 1) { session.close() }
        }

    @Test
    fun `キャンセルは握りつぶさず再スローする`() =
        runTest {
            allowInstall(true)
            every { fakePackageManager.packageInstaller } returns packageInstaller
            every { packageInstaller.createSession(any()) } throws kotlinx.coroutines.CancellationException("cancel")
            every { packageInstaller.abandonSession(any()) } returns Unit

            assertFailsWith<kotlinx.coroutines.CancellationException> {
                PackageInstallerAppInstaller(context).install(apk.absolutePath)
            }
        }

    private companion object {
        const val SESSION_ID = 7
    }
}
