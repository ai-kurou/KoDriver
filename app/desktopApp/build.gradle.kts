import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    id("vosk-model")
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kover)
}

dependencies {
    implementation(project(":app:shared"))
    implementation(project(":core:data"))
    implementation(project(":core:telemetry-log-data"))
    implementation(project(":core:feedback-data"))
    implementation(project(":core:lmu-windows-data"))
    implementation(project(":core:lmu-windows-rest-api-data"))
    implementation(project(":core:gt7-ps5-data"))
    implementation(project(":core:ace-windows-data"))
    implementation(project(":core:acr-windows-data"))
    implementation(project(":core:iracing-windows-data"))
    implementation(project(":core:device-volume-data"))
    implementation(project(":core:server-discovery-data"))
    implementation(project(":core:speech-recognition-data"))
    implementation(project(":core:text-to-speech-data"))
    implementation(project(":core:windows-startup-data"))
    implementation(project(":core:windows-hotkey-data"))
    implementation(project(":server"))

    implementation(compose.desktop.currentOs)
    implementation(platform(libs.kotlinx.coroutines.bom))
    implementation(libs.kotlinx.coroutinesSwing)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    testImplementation(platform(libs.koin.bom))
    testImplementation(libs.koin.test)
    implementation(platform(libs.sentry.bom))
    implementation(libs.sentry)

    testImplementation(libs.kotlin.testJunit)
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(platform(libs.kotlinx.coroutines.bom))
    testImplementation(libs.kotlinx.coroutinesTest)
    testImplementation(libs.compose.uiTest)
    testImplementation(libs.compose.uiTestJunit4)
    testImplementation(compose.desktop.currentOs)
    testImplementation(testFixtures(project(":app:shared")))

    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.compose.components.resources)
}

compose.resources {
    packageOfResClass = "kurou.kodriver.generated.resources"
}

// Compose Desktopのcommon配下に置くと、全OS共通のリソースとしてインストール先へ同梱される
val prepareVoskModel =
    tasks.named<PrepareVoskModelTask>("prepareVoskModel") {
        modelPath.set("common/vosk-model-ja")
        outputDir.set(layout.buildDirectory.dir("voskModel"))
    }

val generateAppVersion =
    tasks.register("generateAppVersion") {
        val version = providers.gradleProperty("appVersion")
        val outputDir = layout.buildDirectory.dir("generated/appVersion/kotlin")
        inputs.property("appVersion", version)
        outputs.dir(outputDir)
        doLast {
            val dir = outputDir.get().asFile
            dir.mkdirs()
            File(dir, "AppVersion.kt").writeText(
                """
                package kurou.kodriver

                internal const val APP_VERSION = "${version.get()}"
                """.trimIndent(),
            )
        }
    }

kotlin.sourceSets.main {
    kotlin.srcDirs(generateAppVersion)
}

tasks.withType<Test>().configureEach {
    systemProperty("skiko.renderApi", "SOFTWARE_FAST")
}

tasks.named("compileTestKotlin") {
    (this as org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask<*>).compilerOptions {
        freeCompilerArgs.add("-opt-in=androidx.compose.ui.test.ExperimentalTestApi")
    }
}

compose.desktop {
    application {
        mainClass = "kurou.kodriver.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "KoDriver"
            packageVersion = providers.gradleProperty("appVersion").get()
            // Voskの日本語モデルをインストール先へ同梱する（common配下は全OS共通のリソースになる）
            appResourcesRootDir.set(prepareVoskModel.flatMap { it.outputDir })
            windows {
                shortcut = true
                perUserInstall = true
                iconFile.set(project.file("src/main/resources/launcher.ico"))
                upgradeUuid = "885EA480-3A3E-49DF-BB86-558A47B331D7"
            }
        }

        // リリースビルドは ProGuard で未使用クラスを除く（縮小のみ。難読化・最適化はしない）
        buildTypes.release.proguard {
            isEnabled.set(true)
            // Compose 1.13 同梱の ProGuard 7.8.0 は Kotlin 2.4 のメタデータを読めないため新しい版を指定する
            version.set("7.10.0")
            obfuscate.set(false)
            optimize.set(false)
            configurationFiles.from(project.file("proguard-rules.pro"))
        }
    }
}

kotlin {
    explicitApi()
}
