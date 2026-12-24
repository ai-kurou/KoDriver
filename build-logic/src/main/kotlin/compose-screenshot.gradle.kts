// Compose のプレビューと Desktop スクリーンショットテストの共通設定。feature 以外のモジュールからも適用する
plugins {
    id("kmp-library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
    id("roborazzi-tasks")
}

private val libs = versionCatalogs.named("libs")

kotlin {
    sourceSets {
        jvmTest.dependencies {
            implementation(libs.findLibrary("mockk").get())
            implementation(libs.findLibrary("compose-uiTest").get())
            implementation(libs.findLibrary("compose-uiTestJunit4").get())
            implementation(libs.findLibrary("kotlin-testJunit").get())
            implementation(compose.desktop.currentOs)
            implementation(libs.findLibrary("roborazzi-composeDesktop").get())
        }
        jvmTest {
            kotlin.srcDir(
                rootProject.layout.projectDirectory.dir("build-logic/src/featureComposeScreenshotJvmTest/kotlin"),
            )
        }
    }
}

tasks.named("compileTestKotlinJvm") {
    (this as org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask<*>).compilerOptions {
        freeCompilerArgs.add("-opt-in=androidx.compose.ui.test.ExperimentalTestApi")
    }
}

// commonMain の @Preview は IDE が Android ターゲットで描画するため、ツーリングは Android 側にだけ追加する
dependencies {
    "androidRuntimeClasspath"(libs.findLibrary("compose-uiTooling").get())
}
