plugins {
    id("feature-compose")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.acrwindowsnarrator"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.domain)
            implementation(projects.core.acrWindowsDomain)
            implementation(projects.core.narrator)
        }
    }
}
