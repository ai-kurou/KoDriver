plugins {
    // 各サブプロジェクトのクラスローダーでプラグインが多重に読み込まれるのを避けるため、
    // ルートでは apply false で宣言のみ行う。
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidTest) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.detekt)
    alias(libs.plugins.dokka)
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kover)
    alias(libs.plugins.ktor) apply false
    alias(libs.plugins.modulesGraphAssert)
    alias(libs.plugins.kotlinxSerialization) apply false
    alias(libs.plugins.androidxBaselineProfile) apply false
}

data class RoborazziAggregateTask(
    val aggregateTaskName: String,
    val childTaskName: String,
    val requiredTaskName: String,
)

val roborazziAggregateTasks = listOf(
    RoborazziAggregateTask("recordRoborazziJvmTests", "recordRoborazziJvmTest", "jvmTest"),
    RoborazziAggregateTask("verifyRoborazziJvmTests", "verifyRoborazziJvmTest", "jvmTest"),
    RoborazziAggregateTask("recordRoborazziAndroidHostTests", "recordRoborazziAndroidHostTest", "testAndroidHostTest"),
    RoborazziAggregateTask("verifyRoborazziAndroidHostTests", "verifyRoborazziAndroidHostTest", "testAndroidHostTest"),
)

detekt {
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
    allRules = false
}

// カバレッジ集計から除く対象。各モジュールのレポートとルートの統合レポートで共通に使う
fun kotlinx.kover.gradle.plugin.dsl.KoverReportFilter.excludeCommonCoverageTargets() {
    annotatedBy("androidx.compose.ui.tooling.preview.Preview")
    classes("*ComposableSingletons\$*")
    // server の空実装（private object Empty*Repository）のみ。ドメインの *EmptyReadoutTextUseCase は本番コードのため対象外
    classes("kurou.kodriver.Empty*")
    classes("*PreviewKt")
    classes("*PreviewKt\$*")
    classes("*PreviewParameterProvider")
    // Koin モジュール定義ファイル（*DataModule.kt）。登録の配線が中心で、計算ロジックは持たない。
    // `if (isWindows) 実装 else NoOp` のような OS 分岐も除外に含まれる。
    // 登録漏れ・型不一致は DesktopKoinModuleGraphTest / AndroidKoinModuleGraphTest が検証するが、
    // lmuWindowsDataModule / aceWindowsDataModule は両テストでダミーに差し替え・除外されるため、実体は解決されない
    classes("*DataModuleKt", "*DataModuleKt\$*")
    // Room（KSP）が生成する DAO / Database 実装（TelemetryLogDao_Impl など）。手書きのロジックではない
    classes("*Dao_Impl", "*Dao_Impl\$*", "*Database_Impl", "*Database_Impl\$*")
    // テストダブル（jvmTestFixtures に置く Fake*）。テスト用の実装なので集計対象にしない
    classes("*.Fake*")
    packages("*.generated.resources")
}

subprojects {
    // macOS でテスト用 JVM が Dock に表示されて画面フォーカスが奪われるのを防ぐ
    tasks.withType<Test>().configureEach {
        jvmArgs("-Dapple.awt.UIElement=true")
        // CI で flaky テストの失敗原因（メッセージ・スタックトレース）を把握できるよう、例外を省略せず全文表示する
        testLogging {
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        }
        // Robolectric 4.17 の公式推奨設定: JDK 17 以降で内部 API へのアクセスを許可する
        if (name.contains("AndroidHostTest", ignoreCase = true) || name.endsWith("UnitTest")) {
            jvmArgs(
                "--add-opens=java.base/java.lang=ALL-UNNAMED",
                "--add-opens=java.base/java.util=ALL-UNNAMED",
                "--add-opens=java.base/java.io=ALL-UNNAMED",
                "--add-opens=java.base/java.net=ALL-UNNAMED",
                "--add-opens=java.base/java.security=ALL-UNNAMED",
                "--add-opens=java.base/java.text=ALL-UNNAMED",
                "--add-opens=java.base/jdk.internal.access=ALL-UNNAMED",
                "--add-opens=java.desktop/java.awt.font=ALL-UNNAMED",
                "--add-opens=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED",
            )
        }
    }
    // Kotlin コンパイラの警告を増やさないため、全モジュールで警告をエラー扱いにする
    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask<*>>().configureEach {
        compilerOptions.allWarningsAsErrors.set(true)
        // Kotlin 2.5 で既定になった未使用の戻り値チェックは、既存コードに多数の警告を出すため無効にする
        compilerOptions.freeCompilerArgs.add("-Xreturn-value-checker=disable")
        // 同じく 2.5 で追加された、app が直接依存しない型を既定値で使う呼び出しへの警告も、
        // モジュール依存の制約（moduleGraphAssert）を保つため無効にする
        compilerOptions.freeCompilerArgs.add(
            "-Xwarning-level=MISSING_DEPENDENCY_CLASS_IN_PARAMETER_WITH_DEFAULT_VALUE:disabled",
        )
    }
    apply(plugin = "io.gitlab.arturbosch.detekt")
    apply(plugin = "org.jetbrains.dokka")
    // androidBenchmark は計測専用、:app/:core/:feature の中間ディレクトリはソースを持たないため対象から除く
    if (path != ":app:androidBenchmark" && buildFile.exists()) {
        rootProject.dependencies.add("dokka", rootProject.dependencies.project(path))
    }
    apply(plugin = "org.jlleitschuh.gradle.ktlint")
    extensions.configure<org.jlleitschuh.gradle.ktlint.KtlintExtension> {
        version.set(rootProject.libs.versions.ktlintCore.get())
    }
    tasks.withType<org.jlleitschuh.gradle.ktlint.tasks.BaseKtLintCheckTask>().configureEach {
        exclude { it.file.path.replace(File.separatorChar, '/').contains("/build/generated/") }
    }
    tasks.withType<io.gitlab.arturbosch.detekt.Detekt>().configureEach {
        ignoreFailures = false
        exclude { it.file.absolutePath.replace(File.separatorChar, '/').contains("/build/generated/") }
    }
    // KMP では commonMain のソースセットは detektMetadataCommonMain タスクで解析される。
    // detekt タスクがこれを依存に含めないと commonMain が未検査になるため明示的に追加する。
    afterEvaluate {
        tasks.findByName("detekt")?.dependsOn(
            tasks.withType<io.gitlab.arturbosch.detekt.Detekt>()
                .matching { it.name != "detekt" },
        )
    }
    dependencies {
        "detektPlugins"(rootProject.libs.detekt.composeRules)
    }
    pluginManager.withPlugin("org.jetbrains.kotlinx.kover") {
        // kover を適用したモジュールをルートの集計対象に自動で加える
        rootProject.dependencies.add("kover", rootProject.dependencies.project(path))
        extensions.configure<kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension> {
            reports {
                filters {
                    excludes {
                        excludeCommonCoverageTargets()
                    }
                }
            }
        }
    }
}

moduleGraphAssert {
    maxHeight = 4
    configurations = setOf(
        // JVM・Android プロジェクトの標準依存関係
        "api",
        "implementation",
        "testImplementation",
        "testFixturesApi",
        "testFixturesImplementation",
        // Kotlin Multiplatform の本番 source set
        "commonMainApi",
        "commonMainImplementation",
        "androidMainApi",
        "androidMainImplementation",
        "jvmMainApi",
        "jvmMainImplementation",
        "nonAndroidMainApi",
        "nonAndroidMainImplementation",
        "jvmAndroidMainApi",
        "jvmAndroidMainImplementation",
        // Kotlin Multiplatform のテスト source set
        "commonTestApi",
        "commonTestImplementation",
        "androidHostTestApi",
        "androidHostTestImplementation",
        "androidUnitTestApi",
        "androidUnitTestImplementation",
        "jvmTestApi",
        "jvmTestImplementation",
        "nonAndroidTestApi",
        "nonAndroidTestImplementation",
        "jvmAndroidTestApi",
        "jvmAndroidTestImplementation",
    )
    allowed = arrayOf(
        // app エントリーポイント → app:shared
        ":app:.*App -> :app:shared",
        // app エントリーポイント → core:data 系（composition root で DI バインドするための参照）
        // .*data にマッチ: core:data, core:*-data。core:domain / core:designsystem は除外される
        ":app:.*App -> :core:.*data",
        // Desktop app → server（同一プロセスで Ktor サーバーを起動するため）
        ":app:desktopApp -> :server",
        // app:shared → feature
        ":app:shared -> :feature:.*",
        // feature → core:domain
        ":feature:.* -> :core:domain",
        // feature → core:designsystem（共通 UI コンポーネントの利用）
        ":feature:.* -> :core:designsystem",
        // core:data 系 → core:domain（.*data にマッチ: core:data, core:*-data。core:designsystem は除外される）
        ":core:.*data -> :core:domain",
        // KoDriver サーバーの WebSocket へ接続する data モジュール → core:websocket-client（再接続付きクライアントの共通基盤）
        ":core:(lmu-windows-|ace-windows-|acr-windows-|iracing-windows-)?data -> :core:websocket-client",
        // data モジュール → core:datastore（Proto DataStore の共通実装。プロジェクト内のどのモジュールにも依存しない葉）
        ":core:(lmu-windows-|ace-windows-|acr-windows-|iracing-windows-|gt7-ps5-)?data -> :core:datastore",
        // LMU / ACE / ACR / iRacing の Windows 共有メモリ系データモジュール → core:windows-shared-memory（Windows共有メモリI/Oの共通基盤）
        ":core:(lmu|ace|acr|iracing)-windows-data -> :core:windows-shared-memory",
        // narrator系featureモジュール → core:narrator（開始音のWAV再生・TTS読み上げ制御・SoundPlayer・NarratorEngineの共通基盤。
        // core:narrator自体はcore:domainに依存させず、SpeechEvent等はfeature側が型パラメータとして渡す）
        ":feature:.*narrator -> :core:narrator",
        ":server -> :core:domain",
        // シミュレーター固有ドメイン → core:domain（共有型 ReadoutItemKey / SpeechEvent 等を参照するため）
        ":core:.+-domain -> :core:domain",
        // シミュレーター固有ドメインを参照できるモジュール（他シミュレーターのドメインへの依存は restricted で禁止）
        ":feature:.* -> :core:.+-domain",
        ":core:.*data -> :core:.+-domain",
        // server は WebSocket 配信対象の LMU / ACE / ACR / iRacing のみ（GT7 は参照しない）
        ":server -> :core:(lmu|ace|acr|iracing)-windows-domain",
    )
    // restricted は allowed に含まれない依存を禁止するための補助ルール。
    // allowed がホワイトリストで、上記以外の依存は allowed に合致せず失敗する。
    // restricted は allowed の `.+-domain` が広いため、シミュレーター間の参照（cross-sim）だけを追加で禁止する。
    restricted = arrayOf(
        // シミュレーター固有の data は、他シミュレーターのドメインに依存しない
        ":core:lmu-windows-.*data -X> :core:(ace-windows|acr-windows|iracing-windows|gt7-ps5)-domain",
        ":core:ace-windows-.*data -X> :core:(lmu-windows|acr-windows|iracing-windows|gt7-ps5)-domain",
        ":core:acr-windows-.*data -X> :core:(lmu-windows|ace-windows|iracing-windows|gt7-ps5)-domain",
        ":core:iracing-windows-.*data -X> :core:(lmu-windows|ace-windows|acr-windows|gt7-ps5)-domain",
        ":core:gt7-ps5-.*data -X> :core:(lmu-windows|ace-windows|acr-windows|iracing-windows)-domain",
        // シミュレーター固有の feature は、他シミュレーターのドメインに依存しない
        // （feature:main や feature:other-* のように複数シミュレーターを扱うモジュールは対象外）
        ":feature:lmu-windows-.* -X> :core:(ace-windows|acr-windows|iracing-windows|gt7-ps5)-domain",
        ":feature:ace-windows-.* -X> :core:(lmu-windows|acr-windows|iracing-windows|gt7-ps5)-domain",
        ":feature:acr-windows-.* -X> :core:(lmu-windows|ace-windows|iracing-windows|gt7-ps5)-domain",
        ":feature:iracing-windows-.* -X> :core:(lmu-windows|ace-windows|acr-windows|gt7-ps5)-domain",
        ":feature:gt7-ps5-.* -X> :core:(lmu-windows|ace-windows|acr-windows|iracing-windows)-domain",
    )
}

// docs/architecture.md のモジュール一覧表への記載漏れ（#911 で発生した CLAUDE.md 側の漏れを機械的に検出する
// 仕組みの後継。モジュール構成の正を docs/architecture.md に一本化したため、対象をそちらへ切り替えた）を検出するタスク。
// settings.gradle.kts の include() 一覧と docs/architecture.md の表内に列挙されたモジュール名を突き合わせる。
tasks.register("assertArchitectureDocModuleList") {
    group = "verification"
    description = "Verifies settings.gradle.kts modules and docs/architecture.md's module table are in sync."

    val settingsFile = layout.projectDirectory.file("settings.gradle.kts").asFile
    val architectureDocFile = layout.projectDirectory.file("docs/architecture.md").asFile
    inputs.file(settingsFile)
    inputs.file(architectureDocFile)

    doLast {
        val settingsModules = settingsFile
            .readLines()
            .mapNotNull { line -> Regex("""include\("([^"]+)"\)""").find(line)?.groupValues?.get(1) }
            .toSet()

        val documentedModules = architectureDocFile
            .readLines()
            .mapNotNull { line -> Regex("""^\| `(:[^`]+)`""").find(line)?.groupValues?.get(1) }
            .toSet()

        val missingFromDoc = settingsModules - documentedModules
        val staleInDoc = documentedModules - settingsModules
        check(missingFromDoc.isEmpty() && staleInDoc.isEmpty()) {
            buildString {
                appendLine("docs/architecture.md のモジュール一覧表と settings.gradle.kts が一致していません。")
                if (missingFromDoc.isNotEmpty()) {
                    appendLine("  docs/architecture.md に記載がないモジュール: ${missingFromDoc.sorted()}")
                }
                if (staleInDoc.isNotEmpty()) {
                    appendLine("  settings.gradle.kts に存在しない記載: ${staleInDoc.sorted()}")
                }
            }
        }
    }
}

tasks.register("generateModuleGraphImages") {
    group = "documentation"
    description = "Generates SVG module dependency graphs and updates each module's README.md"
    notCompatibleWithConfigurationCache("Uses Project references at execution time")

    doLast {
        val dotBinary = listOf("/opt/homebrew/bin/dot", "/usr/bin/dot", "/usr/local/bin/dot")
            .firstOrNull { File(it).exists() }
            ?: error(
                "Graphviz 'dot' not found. " +
                    "Install: brew install graphviz (Mac) / apt-get install graphviz (Linux)",
            )

        val graphsDir = file("docs/graphs")
        graphsDir.mkdirs()

        fun runCommand(args: List<String>, dir: File = rootDir) {
            val result = ProcessBuilder(args)
                .directory(dir)
                .inheritIO()
                .start()
                .waitFor()
            check(result == 0) { "Command failed (exit $result): ${args.joinToString(" ")}" }
        }

        // Gradle プロジェクト構造から直接依存を収集（KMP sourceSets の依存も正しく検出）
        val seen = mutableSetOf<Pair<String, String>>()
        val parsedEdges = mutableListOf<Triple<String, String, String>>()
        rootProject.subprojects.forEach { proj ->
            proj.configurations.forEach { config ->
                config.dependencies
                    .filterIsInstance<org.gradle.api.artifacts.ProjectDependency>()
                    .forEach { dep ->
                        val from = proj.path
                        val to = dep.path
                        if (from != to && seen.add(Pair(from, to))) {
                            parsedEdges.add(Triple(from, to, ""))
                        }
                    }
            }
        }

        val allModules = (parsedEdges.map { it.first } + parsedEdges.map { it.second }).toSet()

        fun moduleCountLabel(count: Int): String = if (count == 1) "1 module" else "$count modules"

        // モジュール種別ごとの塗り色・枠色（nowinandroid のモジュール図を参考にした色分け）
        val moduleFillColors = mapOf(
            "app" to "#FFE0B2",
            "feature" to "#C8E6C9",
            "core" to "#BBDEFB",
            "support" to "#FFF9C4",
            "domain" to "#E1BEE7",
            "server" to "#F8BBD0",
            "other" to "#EEEEEE",
        )
        val moduleStrokeColors = mapOf(
            "app" to "#FB8C00",
            "feature" to "#43A047",
            "core" to "#1E88E5",
            "support" to "#F9A825",
            "domain" to "#8E24AA",
            "server" to "#D81B60",
            "other" to "#9E9E9E",
        )

        fun moduleCategory(module: String): String = when {
            module.startsWith(":app:") -> "app"
            module.startsWith(":feature:") -> "feature"
            module.startsWith(":core:") && module.endsWith("domain") -> "domain"
            module.startsWith(":core:") && module.endsWith("data") -> "core"
            // data でも domain でもない :core（narrator・designsystem・windows-shared-memory）
            module.startsWith(":core:") -> "support"
            module.startsWith(":server") -> "server"
            else -> "other"
        }

        fun moduleFillColor(module: String): String = moduleFillColors.getValue(moduleCategory(module))

        fun moduleStrokeColor(module: String): String = moduleStrokeColors.getValue(moduleCategory(module))

        // 全体図ではシミュレーター別の feature を1ノードにまとめ、それ以外の feature も1ノードにまとめる
        val featureGroup = ":feature"
        val simulatorFeatureGroups = listOf(
            ":feature:lmu-windows" to ":feature:lmu-windows*",
            ":feature:ace-windows" to ":feature:ace-windows*",
            ":feature:acr-windows" to ":feature:acr-windows*",
            ":feature:iracing-windows" to ":feature:iracing-windows*",
            ":feature:gt7-ps5" to ":feature:gt7-ps5*",
        )

        // domain はシミュレーター別と :core:domain をそのまま表示し、それ以外を1ノードにまとめる
        val domainGroup = ":core:*-domain"
        val ungroupedDomains = setOf(
            ":core:domain",
            ":core:lmu-windows-domain",
            ":core:ace-windows-domain",
            ":core:acr-windows-domain",
            ":core:iracing-windows-domain",
            ":core:gt7-ps5-domain",
        )

        // data も同様に、シミュレーター別と :core:data をそのまま表示し、それ以外を1ノードにまとめる
        val dataGroup = ":core:*-data"
        val ungroupedData = setOf(
            ":core:data",
            ":core:lmu-windows-data",
            ":core:lmu-windows-rest-api-data",
            ":core:ace-windows-data",
            ":core:acr-windows-data",
            ":core:iracing-windows-data",
            ":core:gt7-ps5-data",
        )

        fun overviewNode(module: String): String = when {
            moduleCategory(module) == "domain" && module !in ungroupedDomains -> domainGroup
            moduleCategory(module) == "core" && module !in ungroupedData -> dataGroup
            !module.startsWith(":feature:") -> module
            else -> simulatorFeatureGroups.firstOrNull { (prefix, _) -> module.startsWith(prefix) }?.second
                ?: featureGroup
        }

        // まとめたノードごとのモジュール数
        val groupNodeCounts = allModules.filter { overviewNode(it) != it }.groupingBy(::overviewNode).eachCount()

        // まとめた feature のノード名は種別を判定できる形ではないため、:feature: 配下として扱う
        fun overviewCategory(node: String): String =
            if (node in groupNodeCounts && node != domainGroup && node != dataGroup) ":feature:x" else node

        val overviewEdges = parsedEdges
            .map { (from, to, _) -> overviewNode(from) to overviewNode(to) }
            .filter { (from, to) -> from != to }
            .toSet()
            .sortedWith(compareBy<Pair<String, String>> { it.first }.thenBy { it.second })

        val overviewNodes = (overviewEdges.flatMap { (from, to) -> listOf(from, to) } + groupNodeCounts.keys)
            .toSet()
            .sorted()

        val fullGvFile = file("$graphsDir/full-graph.gv")
        fullGvFile.writeText(
            buildString {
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
                    val label = if (moduleCount != null) "$node\\n${moduleCountLabel(moduleCount)}" else node
                    appendLine(
                        "  \"$node\" [label=\"$label\", fillcolor=\"$fillColor\", color=\"$strokeColor\"]",
                    )
                }
                // どの種別から出た依存かを追えるよう、線は依存元の枠色を半透明（末尾の 80）にして描く。
                overviewEdges.forEach { (from, to) ->
                    val strokeColor = moduleStrokeColor(overviewCategory(from))
                    appendLine("  \"$from\" -> \"$to\" [color=\"${strokeColor}80\"]")
                }

                // 依存の向き（左→右）に合わせて列を構成する。新規モジュールは必要に応じて追加し、未列挙のモジュールは dot に配置させる。
                val overviewColumns = listOf(
                    listOf(":app:androidApp", ":app:desktopApp"),
                    listOf(":app:shared", ":server"),
                    buildList {
                        add(featureGroup)
                        addAll(
                            listOf(
                                ":feature:ace-windows",
                                ":feature:acr-windows",
                                ":feature:iracing-windows",
                                ":feature:lmu-windows",
                                ":feature:gt7-ps5",
                            )
                                .map { prefix -> simulatorFeatureGroups.first { it.first == prefix }.second },
                        )
                        addAll(
                            listOf(
                                ":core:data",
                                ":core:ace-windows-data",
                                ":core:acr-windows-data",
                                ":core:iracing-windows-data",
                                ":core:lmu-windows-data",
                                ":core:gt7-ps5-data",
                                ":core:lmu-windows-rest-api-data",
                                dataGroup,
                            ),
                        )
                    },
                    listOf(":core:narrator", ":core:designsystem", ":core:windows-shared-memory"),
                    listOf(
                        ":core:lmu-windows-domain",
                        ":core:ace-windows-domain",
                        ":core:acr-windows-domain",
                        ":core:iracing-windows-domain",
                        ":core:gt7-ps5-domain",
                        domainGroup,
                    ),
                    listOf(":core:domain"),
                )
                val existingOverviewColumns = overviewColumns.map { column -> column.filter { it in overviewNodes } }
                existingOverviewColumns.filter { it.isNotEmpty() }.forEach { column ->
                    appendLine("  { rank=same; ${column.joinToString("; ") { "\"$it\"" }}; }")
                }
                val columnHeads = existingOverviewColumns.mapNotNull { it.firstOrNull() }
                columnHeads.zipWithNext().forEach { (from, to) ->
                    appendLine("  \"$from\" -> \"$to\" [style=invis]")
                }
                existingOverviewColumns[2].zipWithNext().takeIf { it.isNotEmpty() }?.let { edges ->
                    appendLine(
                        "  ${edges.joinToString(" -> ") { (from, _) -> "\"$from\"" }} -> " +
                            "\"${edges.last().second}\" [style=invis]",
                    )
                }
                append("}")
            },
        )

        runCommand(listOf(dotBinary, "-Tsvg", fullGvFile.absolutePath, "-o", "$graphsDir/full-graph.svg"))
        println("Generated: docs/graphs/full-graph.svg")

        allModules.forEach { module ->
            val neighborhood = parsedEdges
                .filter { (f, t, _) -> f == module || t == module }
                .flatMap { (f, t, _) -> listOf(f, t) }
                .toSet()
            val subEdges = parsedEdges.filter { (f, t, _) -> f in neighborhood && t in neighborhood }

            val gvContent = buildString {
                appendLine("digraph G {")
                appendLine("  rankdir=TB")
                appendLine("  node [shape=box, style=\"rounded,filled\"]")
                neighborhood.sorted().forEach { node ->
                    val fillColor = moduleFillColor(node)
                    val strokeColor = moduleStrokeColor(node)
                    val penWidth = if (node == module) "2.5" else "1"
                    appendLine(
                        "  \"$node\" [fillcolor=\"$fillColor\", color=\"$strokeColor\", penwidth=$penWidth]",
                    )
                }
                subEdges.forEach { (from, to, attrs) ->
                    val attrPart = if (attrs.isNotEmpty()) " $attrs" else ""
                    appendLine("  \"$from\" -> \"$to\"$attrPart")
                }
                append("}")
            }

            val svgName = module.removePrefix(":").replace(":", "-")
            val moduleGvFile = file("$graphsDir/$svgName.gv")
            moduleGvFile.writeText(gvContent)

            runCommand(listOf(dotBinary, "-Tsvg", moduleGvFile.absolutePath, "-o", "$graphsDir/$svgName.svg"))
            println("Generated: docs/graphs/$svgName.svg")
        }

        val startMarker = "<!-- MODULE-GRAPH-START -->"
        val endMarker = "<!-- MODULE-GRAPH-END -->"

        fun upsertReadme(readmeFile: File, svgRelativePath: String, heading: String) {
            val imgTag = "![Module Graph]($svgRelativePath)"
            val block = "$startMarker\n$heading\n\n$imgTag\n$endMarker"
            if (readmeFile.exists()) {
                val original = readmeFile.readText()
                val updated = if (original.contains(startMarker)) {
                    original.replace(
                        Regex("""$startMarker.*?$endMarker""", RegexOption.DOT_MATCHES_ALL),
                        block,
                    )
                } else {
                    original.trimEnd() + "\n\n$block\n"
                }
                readmeFile.writeText(updated)
            } else {
                readmeFile.writeText("# ${readmeFile.parentFile.name}\n\n$block\n")
            }
        }

        upsertReadme(file("README.md"), "docs/graphs/full-graph.svg", "## Module Graph")
        println("Updated: README.md")

        rootProject.subprojects.forEach { proj ->
            val svgName = proj.path.removePrefix(":").replace(":", "-")
            val svgFile = file("$graphsDir/$svgName.svg")
            if (!svgFile.exists()) return@forEach

            val readmeFile = proj.file("README.md")
            val relPath = readmeFile.parentFile.toPath()
                .relativize(svgFile.toPath())
                .toString()
                .replace('\\', '/')

            upsertReadme(readmeFile, relPath, "## Module Dependencies")
            println("Updated: ${proj.path}/README.md")
        }

        println("\nDone. Commit docs/graphs/ and any updated README.md files.")
    }
}

roborazziAggregateTasks.forEach { roborazziTask ->
    val aggregateTask = tasks.register(roborazziTask.aggregateTaskName) {
        group = "roborazzi"
        description = "Runs ${roborazziTask.childTaskName} for all projects that define it."
    }

    gradle.projectsEvaluated {
        aggregateTask.configure {
            dependsOn(
                subprojects
                    .filter { project -> project.tasks.findByName(roborazziTask.requiredTaskName) != null }
                    .map { project ->
                        project.tasks.matching { it.name == roborazziTask.childTaskName }
                    },
            )
        }
    }
}

// 完了報告・PR 作成前に必須のチェック一式を 1 コマンドに集約する。
// CLAUDE.md「コード変更時の必須確認」に対応: 全モジュールの detekt・ktlint、
// モジュールグラフ検証、全ユニットテスト（Kover カバレッジ付き）、
// Android lint、Android 実機テスト（androidTest）のコンパイル、Android / デスクトップアプリのビルド、デスクトップアプリの統合テスト。
val preSubmitChecks = tasks.register("preSubmitChecks") {
    group = "verification"
    description = "Runs all mandatory pre-merge checks (detekt, ktlint, Android lint, Android test compilation, " +
        "module graph, tests with coverage, app builds)."
    dependsOn(
        ":assertModuleGraph",
        ":assertArchitectureDocModuleList",
        ":koverXmlReport",
        ":app:androidApp:lintDebug",
        ":app:androidApp:compileDebugAndroidTestKotlin",
        ":app:androidApp:assembleDebug",
        ":app:desktopApp:jar",
        ":app:desktopApp:test",
    )
}

gradle.projectsEvaluated {
    preSubmitChecks.configure {
        dependsOn(allprojects.map { project -> project.tasks.matching { it.name == "detekt" } })
        dependsOn(allprojects.map { project -> project.tasks.matching { it.name == "ktlintCheck" } })
        // build-logic は includeBuild のため allprojects に含まれない。別途 ktlintCheck を依存に加える。
        dependsOn(gradle.includedBuild("build-logic").task(":ktlintCheck"))
    }
}

dokka {
    moduleName.set("KoDriver")
    dokkaPublications.html {
        outputDirectory.set(rootDir.resolve("docs/api"))
    }
}

kover {
    reports {
        filters {
            excludes {
                excludeCommonCoverageTargets()
                classes("kurou.kodriver.core.windowshotkeydata.JnaHotkeyNativeApi")
                classes("kurou.kodriver.core.windowsstartupdata.windows.JnaStartupRegistryApi")
                // デスクトップのエントリーポイント。ウィンドウ・Sentry・サーバー起動は実機依存でユニットテストできない。
                // 同じ Koin 構成は AppTest / DesktopKoinModuleGraphTest が検証する
                classes("kurou.kodriver.MainKt", "kurou.kodriver.MainKt\$*")
                // Android のエントリーポイント（MainActivity・KoDriverApplication）。Sentry 初期化・startKoin など実機依存の起動処理で、
                // onCreate() はユニットテストで実行できない。Koin 構成の等価性は AndroidKoinModuleGraphTest が検証する。
                // MainActivity は計装テスト MainActivityTest が起動する。
                classes(
                    "kurou.kodriver.MainActivity",
                    "kurou.kodriver.MainActivity\$*",
                    "kurou.kodriver.KoDriverApplication",
                    "kurou.kodriver.KoDriverApplication\$*",
                )
                // デスクトップのナレーターオーバーレイのウィンドウ（NarratorOverlayWindow.kt）。実ウィンドウの生成が必要でユニットテストできない。
                // 位置復元の画面内判定は OverlayWindowBoundsScreenCheckTest が検証する。
                // NarratorOverlayWindowGeometry は同ファイル内の private data class で、別クラスとして出力される。
                classes(
                    "kurou.kodriver.NarratorOverlayWindowKt",
                    "kurou.kodriver.NarratorOverlayWindowKt\$*",
                    "kurou.kodriver.NarratorOverlayWindowGeometry",
                )
            }
        }
    }
}
