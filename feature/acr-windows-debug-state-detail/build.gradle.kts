plugins {
    id("feature-compose")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.acrwindowsdebugstatedetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.designsystem)
            implementation(projects.core.domain)
            implementation(projects.core.acrWindowsDomain)
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources"
}
