import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleGraphTest {
    private val directory: File = Files.createTempDirectory("module-graph").toFile()

    @AfterTest
    fun tearDown() {
        directory.deleteRecursively()
    }

    @Test
    fun `全体図はまとめるモジュールを1ノードにして列を固定する`() {
        val edges =
            listOf(
                ":app:desktopApp" to ":app:shared",
                ":app:shared" to ":feature:main",
                ":app:shared" to ":feature:other-list",
                ":app:shared" to ":feature:lmu-windows-narrator",
                ":feature:main" to ":core:theme-domain",
                ":feature:lmu-windows-narrator" to ":core:narrator",
                ":core:theme-data" to ":core:theme-domain",
                ":server" to ":core:domain",
                ":feature:main" to ":feature:other-list",
            )

        val expected =
            """
            digraph G {
              rankdir=LR
              graph [ranksep=1.0, nodesep=0.12]
              node [shape=box, style="rounded,filled", fontname="Helvetica", fontsize=16, width=3.2, height=0.42]
              edge [arrowsize=0.6, penwidth=0.9]
              ":app:desktopApp" [label=":app:desktopApp", fillcolor="#FFE0B2", color="#FB8C00"]
              ":app:shared" [label=":app:shared", fillcolor="#FFE0B2", color="#FB8C00"]
              ":core:*-data" [label=":core:*-data\n1 module", fillcolor="#BBDEFB", color="#1E88E5"]
              ":core:*-domain" [label=":core:*-domain\n1 module", fillcolor="#E1BEE7", color="#8E24AA"]
              ":core:domain" [label=":core:domain", fillcolor="#E1BEE7", color="#8E24AA"]
              ":core:narrator" [label=":core:narrator", fillcolor="#FFF9C4", color="#F9A825"]
              ":feature" [label=":feature\n2 modules", fillcolor="#C8E6C9", color="#43A047"]
              ":feature:lmu-windows*" [label=":feature:lmu-windows*\n1 module", fillcolor="#C8E6C9", color="#43A047"]
              ":server" [label=":server", fillcolor="#F8BBD0", color="#D81B60"]
              ":app:desktopApp" -> ":app:shared" [color="#FB8C0080"]
              ":app:shared" -> ":feature" [color="#FB8C0080"]
              ":app:shared" -> ":feature:lmu-windows*" [color="#FB8C0080"]
              ":core:*-data" -> ":core:*-domain" [color="#1E88E580"]
              ":feature" -> ":core:*-domain" [color="#43A04780"]
              ":feature:lmu-windows*" -> ":core:narrator" [color="#43A04780"]
              ":server" -> ":core:domain" [color="#D81B6080"]
              { rank=same; ":app:desktopApp"; }
              { rank=same; ":app:shared"; ":server"; }
              { rank=same; ":feature"; ":feature:lmu-windows*"; ":core:*-data"; }
              { rank=same; ":core:narrator"; }
              { rank=same; ":core:*-domain"; }
              { rank=same; ":core:domain"; }
              ":app:desktopApp" -> ":app:shared" [style=invis]
              ":app:shared" -> ":feature" [style=invis]
              ":feature" -> ":core:narrator" [style=invis]
              ":core:narrator" -> ":core:*-domain" [style=invis]
              ":core:*-domain" -> ":core:domain" [style=invis]
              ":feature" -> ":feature:lmu-windows*" -> ":core:*-data" [style=invis]
            }
            """.trimIndent()
        assertEquals(expected, buildOverviewGraph(edges))
    }

    @Test
    fun `周辺図は対象モジュールと隣接モジュールを描く`() {
        val graphs =
            buildModuleGraphs(
                listOf(
                    ":feature:main" to ":core:domain",
                    ":feature:main" to ":core:windows-shared-memory",
                    ":core:domain" to ":other",
                ),
            )

        assertEquals(
            listOf(":feature:main", ":core:domain", ":core:windows-shared-memory", ":other"),
            graphs.keys.toList(),
        )
        val expected =
            """
            digraph G {
              rankdir=TB
              node [shape=box, style="rounded,filled"]
              ":core:domain" [fillcolor="#E1BEE7", color="#8E24AA", penwidth=2.5]
              ":feature:main" [fillcolor="#C8E6C9", color="#43A047", penwidth=1]
              ":other" [fillcolor="#EEEEEE", color="#9E9E9E", penwidth=1]
              ":feature:main" -> ":core:domain"
              ":core:domain" -> ":other"
            }
            """.trimIndent()
        assertEquals(expected, graphs.getValue(":core:domain"))
    }

    @Test
    fun `READMEは作成・追記・差し替えのいずれかで更新する`() {
        val readme = directory.resolve("module/README.md").apply { parentFile.mkdirs() }
        val svg = directory.resolve("docs/graphs/${moduleGraphFileName(":core:domain")}.svg")

        fun block(heading: String) =
            "<!-- MODULE-GRAPH-START -->\n$heading\n\n" +
                "![Module Graph](../docs/graphs/core-domain.svg)\n<!-- MODULE-GRAPH-END -->"

        upsertModuleGraphReadme(readme, svg, "## A")
        assertEquals("# module\n\n${block("## A")}\n", readme.readText())

        readme.writeText("# 説明\n\n\n")
        upsertModuleGraphReadme(readme, svg, "## B")
        assertEquals("# 説明\n\n${block("## B")}\n", readme.readText())

        readme.writeText("# 説明\n\n${block("## 古い")}\n\n後続\n")
        upsertModuleGraphReadme(readme, svg, "## C")
        assertEquals("# 説明\n\n${block("## C")}\n\n後続\n", readme.readText())
    }

    @Test
    fun `生成対象にない依存図だけを削除する`() {
        listOf("full-graph.gv", "full-graph.svg", "feature-removed.gv", "feature-removed.svg", "memo.md")
            .forEach { directory.resolve(it).writeText("") }

        val deleted = deleteStaleModuleGraphs(directory, setOf("full-graph"))

        assertEquals(listOf("feature-removed.gv", "feature-removed.svg"), deleted)
        assertEquals(listOf("full-graph.gv", "full-graph.svg", "memo.md"), directory.list().orEmpty().sorted())
    }
}
