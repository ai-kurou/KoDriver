plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.acewindowsdebugstatedetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:debug-domain"))
            implementation(project(":core:ace-windows-domain"))
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.acewindowsdebugstatedetail.generated.resources"
}
