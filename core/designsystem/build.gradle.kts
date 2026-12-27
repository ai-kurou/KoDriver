import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    id("compose-screenshot")
    id("android-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.core.designsystem"
        androidResources {
            enable = true
        }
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
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.animation)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.material3.adaptive.layout)
            implementation(libs.compose.material.symbols)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.components.resources)
            implementation(libs.reorderable)
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.core.designsystem.generated.resources"
    publicResClass = true
}
