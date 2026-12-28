import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.process.ExecOperations
import org.gradle.work.DisableCachingByDefault
import java.io.File
import javax.inject.Inject

/**
 * モジュール依存図（SVG）を`docs/graphs/`へ生成し、ルートと各モジュールの`README.md`を更新する。
 * 生成されなくなった依存図は削除する。
 *
 * 生成物を作業ツリーへ直接書き込むため出力を宣言せず、毎回実行する。
 */
@DisableCachingByDefault(because = "作業ツリーの README を書き換えるため")
abstract class GenerateModuleGraphImagesTask
    @Inject
    constructor(
        private val execOperations: ExecOperations,
    ) : DefaultTask() {
        /** 依存元と依存先のモジュールパスの組。 */
        @get:Input
        abstract val edges: ListProperty<Pair<String, String>>

        /** モジュールパスから、そのモジュールのディレクトリの絶対パスへの対応。 */
        @get:Internal
        abstract val moduleDirectories: MapProperty<String, String>

        @get:Internal
        abstract val rootDirectory: DirectoryProperty

        @TaskAction
        fun generate() {
            val dotBinary =
                listOf("/opt/homebrew/bin/dot", "/usr/bin/dot", "/usr/local/bin/dot")
                    .firstOrNull { File(it).exists() }
                    ?: error(
                        "Graphviz 'dot' not found. " +
                            "Install: brew install graphviz (Mac) / apt-get install graphviz (Linux)",
                    )
            val rootDir = rootDirectory.get().asFile
            val graphsDir = rootDir.resolve("docs/graphs")
            graphsDir.mkdirs()

            fun render(
                name: String,
                content: String,
            ) {
                val gvFile = graphsDir.resolve("$name.gv")
                gvFile.writeText(content)
                execOperations.exec {
                    workingDir(rootDir)
                    commandLine(dotBinary, "-Tsvg", gvFile.absolutePath, "-o", "$graphsDir/$name.svg")
                }
                println("Generated: docs/graphs/$name.svg")
            }

            render("full-graph", buildOverviewGraph(edges.get()))
            val moduleGraphs = buildModuleGraphs(edges.get())
            moduleGraphs.forEach { (module, content) ->
                render(moduleGraphFileName(module), content)
            }

            val generatedNames = moduleGraphs.map { (module, _) -> moduleGraphFileName(module) }.toSet() + "full-graph"
            deleteStaleModuleGraphs(graphsDir, generatedNames).forEach { println("Deleted: docs/graphs/$it") }

            upsertModuleGraphReadme(
                rootDir.resolve("README.md"),
                graphsDir.resolve("full-graph.svg"),
                "## Module Graph",
            )
            println("Updated: README.md")

            moduleDirectories.get().forEach { (module, directory) ->
                val svgFile = graphsDir.resolve("${moduleGraphFileName(module)}.svg")
                if (!svgFile.exists()) return@forEach
                upsertModuleGraphReadme(File(directory, "README.md"), svgFile, "## Module Dependencies")
                println("Updated: $module/README.md")
            }

            println("\nDone. Commit docs/graphs/ and any updated README.md files.")
        }
    }
