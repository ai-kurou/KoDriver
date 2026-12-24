import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType

plugins {
    id("kmp-library")
    alias(libs.plugins.kotlinxSerialization)
}

kotlin {
    android {
        namespace = "kurou.kodriver.core.iracingwindowsdata"
        withHostTest { isIncludeAndroidResources = true }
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
        named("jvmAndroidMain") {
            dependencies {
                implementation(project(":core:datastore"))
                implementation(project(":core:domain"))
                implementation(project(":core:iracing-windows-domain"))
                implementation(project(":core:auto-readout-domain"))
                implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
                implementation(libs.kotlinx.coroutinesCore)
                implementation(project.dependencies.platform(libs.koin.bom))
                implementation(libs.koin.core)
                implementation(libs.androidx.datastore.core)
                implementation(project.dependencies.platform(libs.kotlinx.serialization.bom))
                implementation(libs.kotlinx.serialization.protobuf)
                implementation(libs.kotlinx.serialization.json)
            }
        }
        androidMain {
            dependencies {
                implementation(project(":core:websocket-client"))
                implementation(project(":core:server-connection-domain"))
                implementation(project.dependencies.platform(libs.kotlinx.serialization.bom))
                implementation(libs.kotlinx.serialization.json)
                implementation(project.dependencies.platform(libs.ktor.bom))
                implementation(libs.ktor.clientCore)
            }
        }
        jvmMain {
            dependencies {
                implementation(project(":core:windows-shared-memory"))
            }
        }
        jvmTest.dependencies {
            implementation(libs.mockk)
            implementation(libs.androidx.datastore.core)
            implementation(libs.kotlin.testJunit)
            implementation(libs.junit)
            implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
            implementation(libs.kotlinx.coroutinesTest)
        }
        named("androidHostTest") {
            dependencies {
                implementation(libs.kotlin.testJunit)
                implementation(libs.junit)
                implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
                implementation(libs.kotlinx.coroutinesTest)
                implementation(project.dependencies.platform(libs.okhttp.bom))
                implementation(libs.okhttp)
                implementation(libs.okhttp.mockwebserver)
            }
        }
    }
}
