plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.lmuwindowsdebugstatedetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:debug-domain"))
            implementation(project(":core:lmu-windows-domain"))
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.lmuwindowsdebugstatedetail.generated.resources"
}
