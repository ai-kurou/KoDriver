plugins {
    id("kmp-library")
}

kotlin {
    android {
        namespace = "kurou.kodriver.core.acrwindowsdomain"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.domain)
        }
    }
}
