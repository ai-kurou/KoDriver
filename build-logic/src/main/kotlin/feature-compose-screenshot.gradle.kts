plugins {
    id("feature-compose")
}

private val libs = versionCatalogs.named("libs")

kotlin {
    android {
        androidResources {
            enable = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:designsystem"))
            implementation(libs.findLibrary("compose-foundation").get())
            implementation(libs.findLibrary("compose-material3").get())
            implementation(libs.findLibrary("compose-uiToolingPreview").get())
            implementation(libs.findLibrary("compose-components-resources").get())
        }
        jvmMain.dependencies {
            implementation(libs.findLibrary("compose-uiTooling").get())
        }
        jvmTest.dependencies {
            implementation(project.dependencies.platform(libs.findLibrary("kotlinx-coroutines-bom").get()))
            implementation(libs.findLibrary("kotlinx-coroutinesTest").get())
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

dependencies {
    "androidRuntimeClasspath"(libs.findLibrary("compose-uiTooling").get())
}

apply(from = rootProject.file("gradle/roborazzi.gradle.kts"))
