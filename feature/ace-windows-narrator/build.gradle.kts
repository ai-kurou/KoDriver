plugins {
    id("feature-narrator")
    alias(libs.plugins.kotlinxSerialization)
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.acewindowsnarrator"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:ace-windows-domain"))
            implementation(project(":core:debug-domain"))
            implementation(project.dependencies.platform(libs.kotlinx.serialization.bom))
            implementation(libs.kotlinx.serialization.json)
        }
    }
}
