import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

val generatedAppVersionDir = layout.buildDirectory.dir("generated/source/appVersion/commonMain/kotlin")
val generatedAppVersionFile =
    generatedAppVersionDir.map {
        it.file("kurou/kodriver/feature/otherlist/GeneratedAppVersion.kt")
    }
val generateAppVersionSource =
    tasks.register("generateAppVersionSource") {
        val appVersion = providers.gradleProperty("appVersion").get()
        val outputFile = generatedAppVersionFile.get().asFile

        inputs.property("appVersion", appVersion)
        outputs.file(outputFile)

        doLast {
            outputFile.parentFile.mkdirs()
            outputFile.writeText(
                """
                package kurou.kodriver.feature.otherlist

                internal const val GENERATED_APP_VERSION = "$appVersion"
                """.trimIndent() + "\n",
            )
        }
    }

plugins {
    id("feature-compose-screenshot")
    `java-test-fixtures`
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.otherlist"
        withHostTest {
            isIncludeAndroidResources = true
        }
    }

    sourceSets {
        commonMain {
            kotlin.srcDir(generatedAppVersionDir)
        }
        commonMain.dependencies {
            implementation(projects.core.domain)
            implementation(projects.core.autoReadoutDomain)
            implementation(projects.core.telemetryLogDomain)
            implementation(projects.core.serverConnectionDomain)
            implementation(projects.core.manualReadoutDomain)
            implementation(projects.core.microphoneDomain)
            implementation(projects.core.speechRecognitionDomain)
            implementation(projects.core.overlayDomain)
            implementation(projects.core.gt7Ps5Domain)
            implementation(projects.core.designsystem)
            implementation(libs.compose.material.symbols)
            implementation(libs.compose.material3.adaptive.layout)
            implementation(libs.compose.material3.adaptive.navigation)
        }
        jvmTest.dependencies {
            implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
            implementation(libs.kotlinx.coroutinesTest)
            implementation(libs.mockk)
        }
        named("androidHostTest") {
            kotlin.srcDir(
                rootProject.layout.projectDirectory.dir(
                    "build-logic/src/featureComposeScreenshotAndroidHostTest/kotlin",
                ),
            )
            dependencies {
                implementation(libs.kotlin.testJunit)
                implementation(libs.junit)
                implementation(libs.compose.uiTest)
                implementation(libs.compose.uiTestJunit4)
                implementation(libs.roborazzi.compose)
                implementation(libs.robolectric)
                implementation(libs.roborazzi.core)
                implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
                implementation(libs.kotlinx.coroutinesTest)
                implementation(libs.mockk)
            }
        }
    }
}

tasks.withType<KotlinCompilationTask<*>>().configureEach {
    dependsOn(generateAppVersionSource)
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.otherlist.generated.resources"
    publicResClass = true
}

dependencies {
    testFixturesImplementation(projects.core.domain)
    // testFixturesApi の行は、app のテストコンパイルに型を中継するために必要
    testFixturesApi(projects.core.autoReadoutDomain)
    testFixturesImplementation(projects.core.telemetryLogDomain)
    testFixturesApi(projects.core.serverConnectionDomain)
    testFixturesApi(projects.core.manualReadoutDomain)
    testFixturesApi(projects.core.microphoneDomain)
    testFixturesImplementation(projects.core.gt7Ps5Domain)
    testFixturesImplementation(platform(libs.koin.bom))
    testFixturesImplementation(libs.koin.core)
    testFixturesImplementation(platform(libs.kotlinx.coroutines.bom))
    testFixturesImplementation(libs.kotlinx.coroutinesCore)
}
