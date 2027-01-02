import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    id("feature-compose-screenshot")
    id("android-screenshot")
    `java-test-fixtures`
}

val generateAppVersionSource =
    tasks.register<GenerateAppVersionSourceTask>("generateAppVersionSource") {
        appVersion.set(providers.gradleProperty("appVersion"))
        packageName.set("kurou.kodriver.feature.otherlist")
        fileName.set("GeneratedAppVersion.kt")
        constantName.set("GENERATED_APP_VERSION")
        outputDir.set(layout.buildDirectory.dir("generated/source/appVersion/commonMain/kotlin"))
    }

kotlin {
    android {
        namespace = "kurou.kodriver.feature.otherlist"
    }

    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    applyDefaultHierarchyTemplate {
        common {
            group("nonAndroid") {
                withJvm()
            }
        }
    }

    sourceSets {
        commonMain {
            kotlin.srcDir(generateAppVersionSource.flatMap { it.outputDir })
        }
        commonMain.dependencies {
            implementation(project(":core:auto-readout-domain"))
            implementation(project(":core:telemetry-log-domain"))
            implementation(project(":core:server-connection-domain"))
            implementation(project(":core:manual-readout-domain"))
            implementation(project(":core:microphone-domain"))
            implementation(project(":core:speech-recognition-domain"))
            implementation(project(":core:overlay-domain"))
            implementation(project(":core:gt7-ps5-domain"))
            implementation(libs.compose.material.symbols)
            implementation(libs.compose.material3.adaptive.layout)
            implementation(libs.compose.material3.adaptive.navigation)
        }
        named("androidHostTest") {
            dependencies {
                implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
                implementation(libs.kotlinx.coroutinesTest)
                implementation(libs.mockk)
            }
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.otherlist.generated.resources"
    publicResClass = true
}

dependencies {
    testFixturesImplementation(project(":core:domain"))
    // testFixturesApi の行は、app のテストコンパイルに型を中継するために必要
    testFixturesApi(project(":core:auto-readout-domain"))
    testFixturesImplementation(project(":core:telemetry-log-domain"))
    testFixturesApi(project(":core:server-connection-domain"))
    testFixturesApi(project(":core:manual-readout-domain"))
    testFixturesApi(project(":core:microphone-domain"))
    testFixturesImplementation(project(":core:gt7-ps5-domain"))
    testFixturesImplementation(platform(libs.koin.bom))
    testFixturesImplementation(libs.koin.core)
    testFixturesImplementation(platform(libs.kotlinx.coroutines.bom))
    testFixturesImplementation(libs.kotlinx.coroutinesCore)
}
