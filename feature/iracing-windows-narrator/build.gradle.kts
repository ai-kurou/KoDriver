plugins {
    id("feature-compose")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.iracingwindowsnarrator"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:domain"))
            implementation(project(":core:iracing-windows-domain"))
            implementation(project(":core:narrator"))
        }
    }
}
