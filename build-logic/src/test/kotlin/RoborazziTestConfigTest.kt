import org.gradle.api.tasks.testing.Test
import org.gradle.testfixtures.ProjectBuilder
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test as JUnitTest

class RoborazziTestConfigTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val project by lazy { ProjectBuilder.builder().withProjectDir(temporaryFolder.root).build() }

    private fun testTask(
        name: String,
        vararg scheduled: String,
        exclude: Boolean = false,
    ): Test =
        project.tasks.register(name, Test::class.java).get().apply {
            configureRoborazzi(scheduled.toSet(), exclude)
        }

    private fun snapshot(sourceSet: String) =
        temporaryFolder.root
            .resolve("src/$sourceSet/snapshots/a.png")
            .apply {
                parentFile.mkdirs()
                writeText("png")
            }.canonicalFile

    private fun Test.inputFiles() = inputs.files.files.map { it.canonicalFile }

    @JUnitTest
    fun `verifyでは対象の正解画像を入力にしてスクリーンショットテストだけを実行する`() {
        val jvmImage = snapshot("jvmTest")
        val androidImage = snapshot("androidHostTest")

        val jvm = testTask("jvmTest", "verifyRoborazziJvmTest", exclude = true)
        val android = testTask("testAndroidHostTest", "verifyRoborazziAndroidHostTest")

        assertTrue(jvmImage in jvm.inputFiles())
        assertTrue(androidImage in android.inputFiles())
        assertEquals("true", jvm.systemProperties["roborazzi.test.verify"])
        assertEquals("true", android.systemProperties["roborazzi.test.verify"])
        assertEquals(setOf("*ScreenshotTest"), jvm.filter.includePatterns)
        assertTrue(jvm.filter.excludePatterns.isEmpty())
    }

    @JUnitTest
    fun `recordでは対象のプラットフォームだけを記録モードにする`() {
        val jvm = testTask("jvmTest", "recordRoborazziJvmTest")
        val android = testTask("testAndroidHostTest", "recordRoborazziJvmTest")

        assertEquals("true", jvm.systemProperties["roborazzi.test.record"])
        assertFalse("roborazzi.test.record" in android.systemProperties)
        assertEquals(setOf("*ScreenshotTest"), android.filter.includePatterns)
    }

    @JUnitTest
    fun `recordもverifyもなければ除外指定があるときだけスクリーンショットテストを除外する`() {
        val image = snapshot("jvmTest")

        val normal = testTask("jvmTest", "jvmTest")
        val excluded = testTask("otherJvmTest", "otherJvmTest", exclude = true)

        assertTrue(normal.filter.includePatterns.isEmpty())
        assertTrue(normal.filter.excludePatterns.isEmpty())
        assertFalse(image in normal.inputFiles())
        assertEquals(setOf("*ScreenshotTest"), excluded.filter.excludePatterns)
    }
}
