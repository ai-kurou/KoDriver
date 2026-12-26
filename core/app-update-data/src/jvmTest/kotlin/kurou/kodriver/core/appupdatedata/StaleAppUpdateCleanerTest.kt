package kurou.kodriver.core.appupdatedata

import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class StaleAppUpdateCleanerTest {
    @Test
    fun `更新用の一時フォルダだけを中身ごと削除する`() {
        val tempDir = Files.createTempDirectory("cleaner-test").toFile()
        try {
            val stale = File(tempDir, "kodriver-update123").apply { mkdir() }
            File(stale, "KoDriver-update.msi").writeText("msi")
            File(tempDir, "other").mkdir()
            File(tempDir, "kodriver-update.txt").writeText("file")

            cleanupStaleAppUpdateFiles(tempDir)

            assertEquals(listOf("kodriver-update.txt", "other"), tempDir.list()?.sorted())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `引数を省くとOSの一時フォルダから削除する`() {
        val tempDir = Files.createTempDirectory("cleaner-test").toFile()
        val original = System.getProperty("java.io.tmpdir")
        try {
            val stale = File(tempDir, "kodriver-update123").apply { mkdir() }
            System.setProperty("java.io.tmpdir", tempDir.absolutePath)

            cleanupStaleAppUpdateFiles()

            assertFalse(stale.exists())
        } finally {
            System.setProperty("java.io.tmpdir", original)
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `一時フォルダが存在しなくても何もしない`() {
        val missing = File(Files.createTempDirectory("cleaner-test").toFile().apply { delete() }, "missing")

        cleanupStaleAppUpdateFiles(missing)

        assertFalse(missing.exists())
    }
}
