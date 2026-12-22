plugins {
    id("kmp-library")
}

kotlin {
    android {
        namespace = "kurou.kodriver.core.iracingwindowsdomain"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:domain"))
        }
    }
}
