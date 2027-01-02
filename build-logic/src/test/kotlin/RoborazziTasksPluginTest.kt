import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

/** roborazzi-tasks plugin を実際の Gradle 実行で確認する。Roborazzi の代わりに、正解画像を読み書きするテストを使う */
class RoborazziTasksPluginTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val root by lazy { temporaryFolder.root }

    private fun write(
        path: String,
        text: String,
    ) = root.resolve(path).apply {
        parentFile.mkdirs()
        writeText(text)
    }

    private fun jarOf(type: Class<*>) =
        File(
            type.protectionDomain.codeSource.location
                .toURI(),
        ).invariantSeparatorsPath

    private fun createModule(name: String) {
        val junit = jarOf(org.junit.Test::class.java)
        val hamcrest = jarOf(org.hamcrest.Matcher::class.java)
        write(
            "$name/build.gradle.kts",
            """
            plugins {
                java
                id("roborazzi-tasks")
            }
            dependencies {
                testImplementation(files("$junit", "$hamcrest"))
            }
            tasks.register<Test>("jvmTest") {
                testClassesDirs = sourceSets.test.get().output.classesDirs
                classpath = sourceSets.test.get().runtimeClasspath
            }
            """.trimIndent(),
        )
        write(
            "$name/src/test/java/GoldenScreenshotTest.java",
            """
            import java.nio.file.Files;
            import java.nio.file.Path;
            import org.junit.Assert;
            import org.junit.Test;

            public class GoldenScreenshotTest {
                @Test
                public void golden() throws Exception {
                    Path image = Path.of(System.getProperty("roborazzi.output.dir", "unused"), "a.png");
                    if (Boolean.getBoolean("roborazzi.test.record")) Files.writeString(image, "golden");
                    if (Boolean.getBoolean("roborazzi.test.verify")) Assert.assertEquals("golden", Files.readString(image));
                }
            }
            """.trimIndent(),
        )
        write("$name/src/jvmTest/snapshots/a.png", "golden")
    }

    private fun runner(vararg tasks: String) =
        GradleRunner
            .create()
            .withProjectDir(root)
            .withPluginClasspath()
            .withArguments(*tasks, "--configuration-cache", "--build-cache")

    private fun BuildResult.outcome(path: String) = task(path)?.outcome

    @Test
    fun `正解画像の変更と省略タスク名を取りこぼさず他のプロジェクトにはモードを適用しない`() {
        write(
            "settings.gradle.kts",
            """
            buildCache { local { directory = file("build-cache") } }
            include("a", "b")
            """.trimIndent(),
        )
        createModule("a")
        createModule("b")
        val image = root.resolve("a/src/jvmTest/snapshots/a.png")
        val otherImage = root.resolve("b/src/jvmTest/snapshots/a.png")

        runner(":a:verifyRoborazziJvmTest").build()
        assertEquals(TaskOutcome.UP_TO_DATE, runner(":a:verifyRoborazziJvmTest").build().outcome(":a:jvmTest"))

        image.writeText("broken")
        assertEquals(TaskOutcome.FAILED, runner(":a:verifyRoborazziJvmT").buildAndFail().outcome(":a:jvmTest"))

        // 同じ入力で record 済みでも、UP-TO-DATE やビルドキャッシュを使わず書き直す
        repeat(2) {
            image.writeText("broken")
            assertEquals(TaskOutcome.SUCCESS, runner(":a:recordRoborazziJvmTest").build().outcome(":a:jvmTest"))
            assertEquals("golden", image.readText())
        }

        otherImage.writeText("untouched")
        runner(":a:recordRoborazziJvmTest", ":b:jvmTest").build()
        assertEquals("untouched", otherImage.readText())
    }
}
