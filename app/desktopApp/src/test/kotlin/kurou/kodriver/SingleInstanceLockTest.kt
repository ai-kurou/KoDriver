package kurou.kodriver

import java.io.File
import java.io.IOException
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SingleInstanceLockTest {
    private val directory: File = Files.createTempDirectory("kodriver-lock-test").toFile()
    private val locks = mutableListOf<SingleInstanceLock>()

    private fun newLock(dir: File = directory): SingleInstanceLock = SingleInstanceLock(dir).also { locks += it }

    @AfterTest
    fun tearDown() {
        locks.forEach { it.release() }
        directory.deleteRecursively()
    }

    @Test
    fun `最初の取得は成功する`() {
        assertTrue(newLock().tryAcquire())
    }

    @Test
    fun `保持中に別のロックが取得しようとすると失敗する`() {
        assertTrue(newLock().tryAcquire())

        assertFalse(newLock().tryAcquire())
    }

    @Test
    fun `取得済みの同じロックが再度取得しても成功する`() {
        val lock = newLock()
        assertTrue(lock.tryAcquire())

        assertTrue(lock.tryAcquire())
    }

    @Test
    fun `解放すると別のロックが取得できる`() {
        val first = newLock()
        assertTrue(first.tryAcquire())
        first.release()

        assertTrue(newLock().tryAcquire())
    }

    @Test
    fun `取得していないロックの解放は何もしない`() {
        newLock().release()
    }

    @Test
    fun `存在しないディレクトリは作成してから取得する`() {
        val nested = File(directory, "a/b")

        assertTrue(newLock(nested).tryAcquire())
        assertTrue(File(nested, "kodriver.lock").exists())
    }

    @Test
    fun `ディレクトリを作れない場合はIOExceptionを投げる`() {
        val blocker = File(directory, "file").apply { writeText("x") }

        assertFailsWith<IOException> { newLock(File(blocker, "child")).tryAcquire() }
    }
}
