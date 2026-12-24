plugins {
    id("feature-narrator")
    alias(libs.plugins.kotlinxSerialization)
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.acrwindowsnarrator"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:acr-windows-domain"))
            implementation(project.dependencies.platform(libs.kotlinx.serialization.bom))
            implementation(libs.kotlinx.serialization.json)
        }
    }
}
