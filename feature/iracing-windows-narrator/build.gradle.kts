plugins {
    id("feature-narrator")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.iracingwindowsnarrator"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:debug-domain"))
            implementation(project(":core:iracing-windows-domain"))
        }
    }
}
