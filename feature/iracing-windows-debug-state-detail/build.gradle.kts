plugins {
    id("feature-compose")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.iracingwindowsdebugstatedetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:designsystem"))
            implementation(project(":core:domain"))
            implementation(project(":core:iracing-windows-domain"))
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources"
}
