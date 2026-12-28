import java.io.File

/*
 * モジュール図（Graphviz の `.gv`）の組み立てと README の更新。Gradle に依存しない。
 */

private const val START_MARKER = "<!-- MODULE-GRAPH-START -->"
private const val END_MARKER = "<!-- MODULE-GRAPH-END -->"

// まとめた feature のノード名。全体図ではシミュレーター別の feature を1ノードにまとめ、それ以外の feature も1ノードにまとめる
private const val FEATURE_GROUP = ":feature"

// domain はシミュレーター別と :core:domain をそのまま表示し、それ以外を1ノードにまとめる
private const val DOMAIN_GROUP = ":core:*-domain"

// data も同様に、シミュレーター別と :core:data をそのまま表示し、それ以外を1ノードにまとめる
private const val DATA_GROUP = ":core:*-data"

// モジュール種別ごとの塗り色・枠色（nowinandroid のモジュール図を参考にした色分け）
private val moduleFillColors =
    mapOf(
        "app" to "#FFE0B2",
        "feature" to "#C8E6C9",
        "core" to "#BBDEFB",
        "support" to "#FFF9C4",
        "domain" to "#E1BEE7",
        "server" to "#F8BBD0",
        "other" to "#EEEEEE",
    )

private val moduleStrokeColors =
    mapOf(
        "app" to "#FB8C00",
        "feature" to "#43A047",
        "core" to "#1E88E5",
        "support" to "#F9A825",
        "domain" to "#8E24AA",
        "server" to "#D81B60",
        "other" to "#9E9E9E",
    )

private val simulatorFeatureGroups =
    listOf(
        ":feature:lmu-windows" to ":feature:lmu-windows*",
        ":feature:ace-windows" to ":feature:ace-windows*",
        ":feature:acr-windows" to ":feature:acr-windows*",
        ":feature:iracing-windows" to ":feature:iracing-windows*",
        ":feature:gt7-ps5" to ":feature:gt7-ps5*",
    )

private val ungroupedDomains =
    setOf(
        ":core:domain",
        ":core:lmu-windows-domain",
        ":core:ace-windows-domain",
        ":core:acr-windows-domain",
        ":core:iracing-windows-domain",
        ":core:gt7-ps5-domain",
    )

private val ungroupedData =
    setOf(
        ":core:data",
        ":core:lmu-windows-data",
        ":core:lmu-windows-rest-api-data",
        ":core:ace-windows-data",
        ":core:acr-windows-data",
        ":core:iracing-windows-data",
        ":core:gt7-ps5-data",
    )

// 依存の向き（左→右）に合わせて列を構成する。新規モジュールは必要に応じて追加し、未列挙のモジュールは dot に配置させる。
private val overviewColumns: List<List<String>> =
    listOf(
        listOf(":app:androidApp", ":app:desktopApp"),
        listOf(":app:shared", ":server"),
        listOf(
            FEATURE_GROUP,
            ":feature:ace-windows*",
            ":feature:acr-windows*",
            ":feature:iracing-windows*",
            ":feature:lmu-windows*",
            ":feature:gt7-ps5*",
            ":core:data",
            ":core:ace-windows-data",
            ":core:acr-windows-data",
            ":core:iracing-windows-data",
            ":core:lmu-windows-data",
            ":core:gt7-ps5-data",
            ":core:lmu-windows-rest-api-data",
            DATA_GROUP,
        ),
        listOf(":core:narrator", ":core:designsystem", ":core:windows-shared-memory"),
        listOf(
            ":core:lmu-windows-domain",
            ":core:ace-windows-domain",
            ":core:acr-windows-domain",
            ":core:iracing-windows-domain",
            ":core:gt7-ps5-domain",
            DOMAIN_GROUP,
        ),
        listOf(":core:domain"),
    )

private fun moduleCategory(module: String): String =
    when {
        module.startsWith(":app:") -> "app"

        module.startsWith(":feature:") -> "feature"

        module.startsWith(":core:") && module.endsWith("domain") -> "domain"

        module.startsWith(":core:") && module.endsWith("data") -> "core"

        // data でも domain でもない :core（narrator・designsystem・windows-shared-memory）
        module.startsWith(":core:") -> "support"

        module.startsWith(":server") -> "server"

        else -> "other"
    }

private fun moduleFillColor(module: String): String = moduleFillColors.getValue(moduleCategory(module))

private fun moduleStrokeColor(module: String): String = moduleStrokeColors.getValue(moduleCategory(module))

private fun overviewNode(module: String): String =
    when {
        moduleCategory(module) == "domain" && module !in ungroupedDomains -> {
            DOMAIN_GROUP
        }

        moduleCategory(module) == "core" && module !in ungroupedData -> {
            DATA_GROUP
        }

        !module.startsWith(":feature:") -> {
            module
        }

        else -> {
            simulatorFeatureGroups.firstOrNull { (prefix, _) -> module.startsWith(prefix) }?.second
                ?: FEATURE_GROUP
        }
    }

private fun allModules(edges: List<Pair<String, String>>): Set<String> =
    (edges.map { it.first } + edges.map { it.second }).toSet()

/** `docs/graphs/` に出力するモジュールのファイル名（拡張子なし）。 */
internal fun moduleGraphFileName(module: String): String = module.removePrefix(":").replace(":", "-")

/**
 * [graphsDir] の依存図（`.gv` と `.svg`）のうち、名前が [generatedNames] にないものを削除し、削除したファイル名を返す。
 *
 * モジュールの削除や改名で生成されなくなった図が残り続けないようにする。
 */
internal fun deleteStaleModuleGraphs(
    graphsDir: File,
    generatedNames: Set<String>,
): List<String> =
    graphsDir
        .listFiles()
        .orEmpty()
        .filter { it.extension in setOf("gv", "svg") && it.nameWithoutExtension !in generatedNames }
        .sortedBy { it.name }
        .onEach { check(it.delete()) { "削除できませんでした: $it" } }
        .map { it.name }

/** 全体図の `.gv`。[edges] は依存元と依存先のモジュールパスの組。 */
internal fun buildOverviewGraph(edges: List<Pair<String, String>>): String {
    // まとめたノードごとのモジュール数
    val groupNodeCounts =
        allModules(edges)
            .filter { overviewNode(it) != it }
            .groupingBy(::overviewNode)
            .eachCount()

    // まとめた feature のノード名は種別を判定できる形ではないため、:feature: 配下として扱う
    fun overviewCategory(node: String): String =
        if (node in groupNodeCounts && node != DOMAIN_GROUP && node != DATA_GROUP) ":feature:x" else node

    val overviewEdges =
        edges
            .map { (from, to) -> overviewNode(from) to overviewNode(to) }
            .filter { (from, to) -> from != to }
            .toSet()
            .sortedWith(compareBy<Pair<String, String>> { it.first }.thenBy { it.second })

    val overviewNodes =
        (overviewEdges.flatMap { (from, to) -> listOf(from, to) } + groupNodeCounts.keys)
            .toSet()
            .sorted()

    return buildString {
        appendLine("digraph G {")
        appendLine("  rankdir=LR")
        appendLine("  graph [ranksep=1.0, nodesep=0.12]")
        // 箱の寸法をそろえて列を整える。width と height は最小値で、収まらないラベルの箱は広がる。
        appendLine(
            "  node [shape=box, style=\"rounded,filled\", fontname=\"Helvetica\", " +
                "fontsize=16, width=3.2, height=0.42]",
        )
        appendLine("  edge [arrowsize=0.6, penwidth=0.9]")
        overviewNodes.forEach { node ->
            val moduleCount = groupNodeCounts[node]
            val category = overviewCategory(node)
            val fillColor = moduleFillColor(category)
            val strokeColor = moduleStrokeColor(category)
            val label =
                when (moduleCount) {
                    null -> node
                    1 -> "$node\\n1 module"
                    else -> "$node\\n$moduleCount modules"
                }
            appendLine("  \"$node\" [label=\"$label\", fillcolor=\"$fillColor\", color=\"$strokeColor\"]")
        }
        // どの種別から出た依存かを追えるよう、線は依存元の枠色を半透明（末尾の 80）にして描く。
        overviewEdges.forEach { (from, to) ->
            val strokeColor = moduleStrokeColor(overviewCategory(from))
            appendLine("  \"$from\" -> \"$to\" [color=\"${strokeColor}80\"]")
        }

        val existingColumns = overviewColumns.map { column -> column.filter { it in overviewNodes } }
        existingColumns.filter { it.isNotEmpty() }.forEach { column ->
            appendLine("  { rank=same; ${column.joinToString("; ") { "\"$it\"" }}; }")
        }
        existingColumns.mapNotNull { it.firstOrNull() }.zipWithNext().forEach { (from, to) ->
            appendLine("  \"$from\" -> \"$to\" [style=invis]")
        }
        // 3列目（feature と data）は列内の順序も固定する
        existingColumns[2].takeIf { it.size > 1 }?.let { column ->
            appendLine("  ${column.joinToString(" -> ") { "\"$it\"" }} [style=invis]")
        }
        append("}")
    }
}

/** モジュールごとの周辺図の `.gv`。キーはモジュールパスで、[edges] に現れる順に並ぶ。 */
internal fun buildModuleGraphs(edges: List<Pair<String, String>>): Map<String, String> =
    allModules(edges).associateWith { module -> buildModuleGraph(module, edges) }

private fun buildModuleGraph(
    module: String,
    edges: List<Pair<String, String>>,
): String {
    val neighborhood =
        edges
            .filter { (from, to) -> from == module || to == module }
            .flatMap { (from, to) -> listOf(from, to) }
            .toSet()
    val subEdges = edges.filter { (from, to) -> from in neighborhood && to in neighborhood }

    return buildString {
        appendLine("digraph G {")
        appendLine("  rankdir=TB")
        appendLine("  node [shape=box, style=\"rounded,filled\"]")
        neighborhood.sorted().forEach { node ->
            val penWidth = if (node == module) "2.5" else "1"
            appendLine(
                "  \"$node\" [fillcolor=\"${moduleFillColor(node)}\", color=\"${moduleStrokeColor(node)}\", " +
                    "penwidth=$penWidth]",
            )
        }
        subEdges.forEach { (from, to) -> appendLine("  \"$from\" -> \"$to\"") }
        append("}")
    }
}

/**
 * [readmeFile] のマーカーで囲まれたモジュール図を差し替える。マーカーがなければ末尾に追記し、
 * ファイルがなければディレクトリ名を見出しにして作成する。
 */
internal fun upsertModuleGraphReadme(
    readmeFile: File,
    svgFile: File,
    heading: String,
) {
    val svgRelativePath =
        readmeFile.parentFile
            .toPath()
            .relativize(svgFile.toPath())
            .toString()
            .replace('\\', '/')
    val block = "$START_MARKER\n$heading\n\n![Module Graph]($svgRelativePath)\n$END_MARKER"
    val content =
        if (readmeFile.exists()) {
            val original = readmeFile.readText()
            if (original.contains(START_MARKER)) {
                original.replace(Regex("""$START_MARKER.*?$END_MARKER""", RegexOption.DOT_MATCHES_ALL), block)
            } else {
                original.trimEnd() + "\n\n$block\n"
            }
        } else {
            "# ${readmeFile.parentFile.name}\n\n$block\n"
        }
    readmeFile.writeText(content)
}
