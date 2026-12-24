import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    id("feature-compose-screenshot")
    id("android-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.otherandroidaudiousagedetail"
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
            implementation(libs.compose.material.symbols)
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources"
}
