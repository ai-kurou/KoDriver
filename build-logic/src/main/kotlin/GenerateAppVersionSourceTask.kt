import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

/**
 * Gradleプロパティ `appVersion` を埋め込んだKotlinソースを生成する。
 *
 * [outputDir] の下に `packageName` をディレクトリにした階層で [fileName] を書き出す。
 * [objectName] を指定すると、定数を `internal object objectName` の中に置く。
 * 生成先をソースセットに渡せば、Gradleが生成タスクへの依存を推論する。
 */
abstract class GenerateAppVersionSourceTask : DefaultTask() {
    @get:Input
    abstract val appVersion: Property<String>

    @get:Input
    abstract val packageName: Property<String>

    @get:Input
    abstract val fileName: Property<String>

    @get:Input
    abstract val constantName: Property<String>

    @get:Input
    @get:Optional
    abstract val objectName: Property<String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val root = outputDir.get().asFile
        // 生成先やファイル名を変えたとき、以前の生成ファイルが残って二重定義にならないようにする
        check(!root.exists() || root.deleteRecursively()) { "以前の生成ファイルを削除できませんでした: $root" }
        val directory = root.resolve(packageName.get().replace('.', '/'))
        directory.mkdirs()
        directory.resolve(fileName.get()).writeText(
            renderAppVersionSource(
                packageName = packageName.get(),
                constantName = constantName.get(),
                appVersion = appVersion.get(),
                objectName = if (objectName.isPresent) objectName.get() else null,
            ),
        )
    }
}

/** バージョン定数を含むKotlinソースの文字列を組み立てる。末尾は改行1つ。 */
fun renderAppVersionSource(
    packageName: String,
    constantName: String,
    appVersion: String,
    objectName: String?,
): String {
    val constant = "const val $constantName = \"$appVersion\""
    val body =
        if (objectName == null) {
            "internal $constant"
        } else {
            "internal object $objectName {\n    $constant\n}"
        }
    return "package $packageName\n\n$body\n"
}
