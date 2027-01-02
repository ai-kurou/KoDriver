import org.gradle.testfixtures.ProjectBuilder
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class GenerateAppVersionSourceTaskTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun `出力先に残った以前の生成ファイルを削除して書き出す`() {
        val project = ProjectBuilder.builder().withProjectDir(temporaryFolder.root).build()
        val output = temporaryFolder.newFolder("output")
        val stale = output.resolve("AppVersion.kt").apply { writeText("stale") }
        val task =
            project.tasks.register("generate", GenerateAppVersionSourceTask::class.java).get().apply {
                appVersion.set("1.2.3")
                packageName.set("kurou.kodriver")
                fileName.set("AppVersion.kt")
                constantName.set("APP_VERSION")
                outputDir.set(output)
            }

        task.generate()

        assertFalse(stale.exists())
        assertEquals(
            "package kurou.kodriver\n\ninternal const val APP_VERSION = \"1.2.3\"\n",
            output.resolve("kurou/kodriver/AppVersion.kt").readText(),
        )
    }

    @Test
    fun `objectNameの有無に応じてトップレベル定数またはobject内の定数を生成する`() {
        assertEquals(
            "package kurou.kodriver.feature.main\n\ninternal const val GENERATED_APP_VERSION = \"1.2.3\"\n",
            renderAppVersionSource(
                packageName = "kurou.kodriver.feature.main",
                constantName = "GENERATED_APP_VERSION",
                appVersion = "1.2.3",
                objectName = null,
            ),
        )
        assertEquals(
            "package kurou.kodriver\n\ninternal object BuildConfig {\n    const val APP_VERSION = \"1.2.3\"\n}\n",
            renderAppVersionSource(
                packageName = "kurou.kodriver",
                constantName = "APP_VERSION",
                appVersion = "1.2.3",
                objectName = "BuildConfig",
            ),
        )
    }
}
