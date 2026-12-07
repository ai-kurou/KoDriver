import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType

plugins {
    id("kmp-library")
}

kotlin {
    android {
        namespace = "kurou.kodriver.core.acrwindowsdata"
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
                implementation(projects.core.domain)
                implementation(projects.core.acrWindowsDomain)
            }
        }
        jvmMain {
            dependencies { implementation(projects.core.windowsSharedMemory) }
        }
    }
}
