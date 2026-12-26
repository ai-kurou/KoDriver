@file:Suppress("FunctionNaming")

package kurou.kodriver.core.appupdatedata

import android.content.Context
import android.content.ContextWrapper
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StaleAppUpdateCleanerTest {
    @Test
    fun `更新用の一時フォルダだけを中身ごと削除し、それ以外は残す`() {
        val cacheDir = Files.createTempDirectory("cache").toFile()
        try {
            val stale = File(cacheDir, "${APP_UPDATE_DIRECTORY_PREFIX}123").apply { mkdirs() }
            File(stale, "KoDriver-update.apk").writeText("apk")
            val other = File(cacheDir, "other").apply { mkdirs() }
            val sameNameFile = File(cacheDir, "${APP_UPDATE_DIRECTORY_PREFIX}-file").apply { writeText("keep") }
            val context: Context =
                object : ContextWrapper(null) {
                    override fun getCacheDir(): File = cacheDir
                }

            cleanupStaleAppUpdateFiles(context)

            assertFalse(stale.exists())
            assertTrue(other.exists())
            assertTrue(sameNameFile.exists())
        } finally {
            cacheDir.deleteRecursively()
        }
    }

    @Test
    fun `キャッシュ領域が存在しなくても失敗しない`() {
        cleanupStaleAppUpdateFiles(File("/nonexistent/kodriver-cache"))
    }
}
