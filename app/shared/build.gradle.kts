plugins {
    id("kmp-library")
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    `java-test-fixtures`
}

kotlin {
    android {
        namespace = "kurou.kodriver.app.shared"
        androidResources {
            enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
    }

    sourceSets {
        jvmMain.dependencies {
            implementation(libs.compose.uiTooling)
        }
        commonMain.dependencies {
            implementation(project(":feature:splash"))
            implementation(project(":feature:main"))
            implementation(project(":feature:speech-recognition"))
            implementation(project(":feature:server-connection"))
            implementation(project(":feature:lmu-windows-narrator"))
            implementation(project(":feature:gt7-ps5-narrator"))
            implementation(project(":feature:ace-windows-narrator"))
            implementation(project(":feature:acr-windows-narrator"))
            implementation(project(":feature:iracing-windows-narrator"))
            implementation(project(":feature:narrator-overlay"))
            implementation(project(":feature:lmu-windows-debug-state-detail"))
            implementation(project(":feature:gt7-ps5-debug-state-detail"))
            implementation(project(":feature:ace-windows-debug-state-detail"))
            implementation(project(":feature:acr-windows-debug-state-detail"))
            implementation(project(":feature:iracing-windows-debug-state-detail"))
            implementation(project(":feature:other-license-detail"))
            implementation(project(":feature:other-android-audio-usage-detail"))
            implementation(project(":feature:other-list"))
            implementation(project(":feature:other-feedback-detail"))
            implementation(project(":feature:other-support-detail"))
            implementation(project(":feature:other-help-detail"))
            implementation(project(":feature:other-server-ip-detail"))
            implementation(project(":feature:other-console-ip-detail"))
            implementation(project(":feature:other-readout-start-sound-detail"))
            implementation(project(":feature:other-theme-detail"))
            implementation(project(":feature:other-overlay-text-color-detail"))
            implementation(project(":feature:other-overlay-text-size-detail"))
            implementation(project(":feature:other-overlay-background-opacity-detail"))
            implementation(project(":feature:other-microphone-cut-quiet-sound-detail"))
            implementation(project(":feature:other-wake-word-hotkey-detail"))
            implementation(project(":feature:other-volume-detail"))
            implementation(project(":feature:other-voice-detail"))
            implementation(project(":feature:other-voice-speed-detail"))
            implementation(project(":feature:other-voice-pitch-detail"))
            implementation(project(":feature:other-log-list"))
            implementation(project(":feature:other-log-detail"))
            implementation(project(":feature:auto-readout-list"))
            implementation(project(":feature:manual-readout-list"))
            implementation(project(":feature:manual-readout-detail"))
            implementation(project(":feature:speech-recognition-list"))
            implementation(project(":feature:lmu-windows-auto-readout-vehicle-approach-detail"))
            implementation(project(":feature:lmu-windows-auto-readout-flag-detail"))
            implementation(project(":feature:lmu-windows-auto-readout-ffb-clipping-detail"))
            implementation(project(":feature:lmu-windows-auto-readout-my-best-lap-detail"))
            implementation(project(":feature:lmu-windows-auto-readout-vehicle-damage-detail"))
            implementation(project(":feature:lmu-windows-auto-readout-tyre-temperature-detail"))
            implementation(project(":feature:lmu-windows-auto-readout-pit-timing-detail"))
            implementation(project(":feature:lmu-windows-auto-readout-remaining-virtual-energy-detail"))
            implementation(project(":feature:lmu-windows-auto-readout-remaining-fuel-detail"))
            implementation(project(":feature:lmu-windows-auto-readout-tyre-wear-detail"))
            implementation(project(":feature:lmu-windows-auto-readout-brake-temperature-detail"))
            implementation(project(":feature:lmu-windows-auto-readout-brake-wear-detail"))
            implementation(project(":feature:gt7-ps5-auto-readout-my-best-lap-detail"))
            implementation(project(":feature:gt7-ps5-auto-readout-remaining-fuel-detail"))
            implementation(project(":feature:gt7-ps5-auto-readout-remaining-fuel-laps-detail"))
            implementation(project(":feature:gt7-ps5-auto-readout-tyre-temperature-detail"))
            implementation(project(":feature:ace-windows-auto-readout-remaining-fuel-detail"))
            implementation(project(":feature:ace-windows-auto-readout-flag-detail"))
            implementation(project(":feature:iracing-windows-auto-readout-flag-detail"))
            implementation(project(":feature:iracing-windows-auto-readout-vehicle-approach-detail"))
            implementation(project(":feature:ace-windows-auto-readout-tyre-temperature-detail"))
            implementation(project(":feature:ace-windows-auto-readout-vehicle-approach-detail"))
            implementation(project(":feature:ace-windows-auto-readout-my-best-lap-detail"))
            implementation(project(":feature:ace-windows-auto-readout-remaining-fuel-laps-detail"))
            implementation(project(":feature:ace-windows-auto-readout-brake-temperature-detail"))
            implementation(project(":feature:acr-windows-auto-readout-brake-temperature-detail"))
            implementation(project(":feature:acr-windows-auto-readout-tyre-pressure-detail"))
            implementation(project(":feature:acr-windows-auto-readout-remaining-distance-detail"))
            implementation(project(":feature:ace-windows-auto-readout-ffb-clipping-detail"))
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.material3.adaptive.navigation.suite)
            implementation(libs.compose.material3.adaptive.layout)
            implementation(libs.compose.material3.adaptive.navigation)
            implementation(libs.navigation3.ui)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.compose.material.symbols)
            implementation(libs.koin.compose.viewmodel)
        }
        jvmTest.dependencies {
            implementation(libs.mockk)
            implementation(libs.compose.uiTest)
            implementation(libs.compose.uiTestJunit4)
            implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
            implementation(libs.kotlinx.coroutinesTest)
            implementation(libs.kotlin.testJunit)
            implementation(compose.desktop.currentOs)
            implementation(libs.roborazzi.composeDesktop)
            implementation(libs.compose.material3.adaptive.layout)
        }
        jvmTest {
            kotlin.srcDir(
                rootProject.layout.projectDirectory.dir("build-logic/src/featureComposeScreenshotJvmTest/kotlin"),
            )
            kotlin.srcDir(
                rootProject.layout.projectDirectory.dir("build-logic/src/paneDirectiveJvmTest/kotlin"),
            )
        }
        named("androidHostTest") {
            kotlin.srcDir(
                rootProject.layout.projectDirectory.dir(
                    "build-logic/src/featureComposeScreenshotAndroidHostTest/kotlin",
                ),
            )
            kotlin.srcDir(
                rootProject.layout.projectDirectory.dir(
                    "build-logic/src/paneDirectiveAndroidHostTest/kotlin",
                ),
            )
            dependencies {
                implementation(libs.compose.uiTest)
                implementation(libs.mockk)
                implementation(libs.kotlin.testJunit)
                implementation(libs.junit)
                implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
                implementation(libs.kotlinx.coroutinesTest)
                implementation(libs.compose.uiTestJunit4)
                implementation(libs.androidx.activity.compose)
                implementation(libs.roborazzi.compose)
                implementation(libs.compose.material3.adaptive.layout)
                implementation(libs.robolectric)
                implementation(libs.roborazzi.core)
            }
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
    add("jvmTestImplementation", testFixtures(project(":feature:lmu-windows-narrator")))
    add("jvmTestImplementation", testFixtures(project(":feature:gt7-ps5-narrator")))
    add("jvmTestImplementation", testFixtures(project(":feature:auto-readout-list")))
    add("jvmTestImplementation", testFixtures(project(":feature:other-log-list")))
    add("jvmTestImplementation", testFixtures(project(":feature:main")))
    add("jvmTestImplementation", testFixtures(project(":feature:speech-recognition")))
    add("jvmTestImplementation", testFixtures(project(":feature:other-theme-detail")))
    add("jvmTestImplementation", testFixtures(project(":feature:other-readout-start-sound-detail")))
    add("jvmTestImplementation", testFixtures(project(":feature:other-console-ip-detail")))
    add("jvmTestImplementation", testFixtures(project(":feature:other-volume-detail")))
    add("jvmTestImplementation", testFixtures(project(":feature:other-voice-detail")))
    add("jvmTestImplementation", testFixtures(project(":feature:other-list")))
    add("jvmTestImplementation", testFixtures(project(":feature:other-wake-word-hotkey-detail")))
    add("androidHostTestImplementation", testFixtures(project(":feature:other-theme-detail")))
    add("androidHostTestImplementation", testFixtures(project(":feature:other-list")))
    testFixturesApi(testFixtures(project(":feature:lmu-windows-narrator")))
    testFixturesApi(testFixtures(project(":feature:gt7-ps5-narrator")))
    testFixturesApi(testFixtures(project(":feature:auto-readout-list")))
    testFixturesApi(testFixtures(project(":feature:other-log-list")))
    testFixturesApi(testFixtures(project(":feature:main")))
    testFixturesApi(testFixtures(project(":feature:speech-recognition")))
    testFixturesApi(testFixtures(project(":feature:other-overlay-text-color-detail")))
    testFixturesApi(testFixtures(project(":feature:other-theme-detail")))
    testFixturesApi(testFixtures(project(":feature:other-readout-start-sound-detail")))
    testFixturesApi(testFixtures(project(":feature:other-console-ip-detail")))
    testFixturesApi(testFixtures(project(":feature:other-volume-detail")))
    testFixturesApi(testFixtures(project(":feature:other-voice-detail")))
    testFixturesApi(testFixtures(project(":feature:other-list")))
}

compose.resources {
    packageOfResClass = "kurou.kodriver.app.shared.generated.resources"
}

tasks.named("compileTestKotlinJvm") {
    (this as org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask<*>).compilerOptions {
        freeCompilerArgs.add("-opt-in=androidx.compose.ui.test.ExperimentalTestApi")
    }
}

apply(from = rootProject.file("gradle/roborazzi.gradle.kts"))
