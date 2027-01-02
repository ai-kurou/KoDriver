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
    alias(libs.plugins.ktlint)
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kover)
    alias(libs.plugins.ktor) apply false
    alias(libs.plugins.modulesGraphAssert)
    alias(libs.plugins.kotlinxSerialization) apply false
    alias(libs.plugins.androidxBaselineProfile) apply false
    // モジュール依存図の生成タスク generateModuleGraphImages を登録する（build-logic）
    id("module-graph")
}

// ルートの build.gradle.kts と settings.gradle.kts を検査する。サブプロジェクトには下の subprojects で適用する
ktlint {
    version.set(libs.versions.ktlintCore.get())
}

data class RoborazziAggregateTask(
    val aggregateTaskName: String,
    val childTaskName: String,
    val requiredTaskName: String,
)

val roborazziAggregateTasks =
    listOf(
        RoborazziAggregateTask("recordRoborazziJvmTests", "recordRoborazziJvmTest", "jvmTest"),
        RoborazziAggregateTask("verifyRoborazziJvmTests", "verifyRoborazziJvmTest", "jvmTest"),
        RoborazziAggregateTask(
            "recordRoborazziAndroidHostTests",
            "recordRoborazziAndroidHostTest",
            "testAndroidHostTest",
        ),
        RoborazziAggregateTask(
            "verifyRoborazziAndroidHostTests",
            "verifyRoborazziAndroidHostTest",
            "testAndroidHostTest",
        ),
    )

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
    // ルートの detekt {} はサブプロジェクトに引き継がれないため、各モジュールで設定する
    extensions.configure<io.gitlab.arturbosch.detekt.extensions.DetektExtension> {
        config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
        buildUponDefaultConfig = true
        allRules = false
    }
    apply(plugin = "org.jetbrains.dokka")
    // androidBenchmark は計測専用、:app/:core/:feature の中間ディレクトリはソースを持たないため対象から除く
    if (path != ":app:androidBenchmark" && buildFile.exists()) {
        rootProject.dependencies.add("dokka", rootProject.dependencies.project(path))
    }
    apply(plugin = "org.jlleitschuh.gradle.ktlint")
    extensions.configure<org.jlleitschuh.gradle.ktlint.KtlintExtension> {
        version.set(
            rootProject.libs.versions.ktlintCore
                .get(),
        )
    }
    tasks.withType<org.jlleitschuh.gradle.ktlint.tasks.BaseKtLintCheckTask>().configureEach {
        exclude {
            it.file.path
                .replace(File.separatorChar, '/')
                .contains("/build/generated/")
        }
    }
    tasks.withType<io.gitlab.arturbosch.detekt.Detekt>().configureEach {
        ignoreFailures = false
        exclude {
            it.file.absolutePath
                .replace(File.separatorChar, '/')
                .contains("/build/generated/")
        }
    }
    // KMP では commonMain のソースセットは detektMetadataCommonMain タスクで解析される。
    // detekt タスクがこれを依存に含めないと commonMain が未検査になるため明示的に追加する。
    afterEvaluate {
        tasks.findByName("detekt")?.dependsOn(
            tasks
                .withType<io.gitlab.arturbosch.detekt.Detekt>()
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
    configurations =
        setOf(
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
    allowed =
        arrayOf(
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
    restricted =
        arrayOf(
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
        val settingsModules =
            settingsFile
                .readLines()
                .mapNotNull { line -> Regex("""include\("([^"]+)"\)""").find(line)?.groupValues?.get(1) }
                .toSet()

        val documentedModules =
            architectureDocFile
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

roborazziAggregateTasks.forEach { roborazziTask ->
    val aggregateTask =
        tasks.register(roborazziTask.aggregateTaskName) {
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
val preSubmitChecks =
    tasks.register("preSubmitChecks") {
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
        // app:androidApp:lintDebug はライブラリモジュールの androidMain を解析しないため、各モジュールでも lint する
        dependsOn(allprojects.map { project -> project.tasks.matching { it.name == "lintAndroidMain" } })
        // build-logic は includeBuild のため allprojects に含まれない。別途 ktlintCheck と test を依存に加える。
        dependsOn(gradle.includedBuild("build-logic").task(":ktlintCheck"))
        dependsOn(gradle.includedBuild("build-logic").task(":test"))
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
