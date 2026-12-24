import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType

plugins {
    id("kmp-library")
    alias(libs.plugins.kotlinxSerialization)
}

kotlin {
    android {
        namespace = "kurou.kodriver.core.data"
        withHostTest {
            isIncludeAndroidResources = true
        }
    }

    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    applyDefaultHierarchyTemplate {
        common {
            group("jvmAndroid") {
                withJvm()
                withCompilations { it.target.platformType == KotlinPlatformType.androidJvm }
            }
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:gt7-ps5-domain"))
            implementation(project(":core:domain"))
            implementation(project(":core:ace-windows-domain"))
            implementation(project(":core:acr-windows-domain"))
            implementation(project(":core:iracing-windows-domain"))
            implementation(project(":core:lmu-windows-domain"))
            implementation(project(":core:auto-readout-domain"))
            implementation(project(":core:server-connection-domain"))
            implementation(project(":core:manual-readout-domain"))
            implementation(project(":core:microphone-domain"))
            implementation(project(":core:overlay-domain"))
            implementation(project(":core:speech-recognition-domain"))
            implementation(project(":core:feedback-domain"))
            implementation(project(":core:debug-domain"))
            implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
            implementation(libs.kotlinx.coroutinesCore)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
        }
        named("jvmAndroidMain") {
            dependencies {
                implementation(project(":core:datastore"))
                implementation(libs.androidx.datastore.core)
                implementation(project.dependencies.platform(libs.kotlinx.serialization.bom))
                implementation(libs.kotlinx.serialization.protobuf)
                implementation(libs.kotlinx.serialization.json)
            }
        }
        jvmMain {
            dependencies {
                implementation(libs.androidx.datastore.preferences)
            }
        }
        androidMain {
            dependencies {
                implementation(project(":core:websocket-client"))
                implementation(libs.androidx.datastore.preferences.android)
                implementation(libs.androidx.core.ktx)
                implementation(project.dependencies.platform(libs.ktor.bom))
                implementation(libs.ktor.clientCore)
                implementation(libs.ktor.clientOkhttp)
            }
        }
        jvmTest.dependencies {
            implementation(libs.mockk)
            implementation(libs.kotlin.testJunit)
            implementation(libs.junit)
            implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
            implementation(libs.kotlinx.coroutinesTest)
            implementation(project(":core:telemetry-log-domain"))
        }
        named("androidHostTest") {
            dependencies {
                implementation(libs.kotlin.testJunit)
                implementation(libs.junit)
                implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
                implementation(libs.kotlinx.coroutinesTest)
                implementation(libs.androidx.datastore.preferences)
                implementation(project.dependencies.platform(libs.okhttp.bom))
                implementation(libs.okhttp)
                implementation(libs.okhttp.mockwebserver)
                implementation(libs.robolectric)
                implementation(libs.androidx.testExt.junit)
                implementation(libs.mockk)
            }
        }
    }
}
