plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:acr-windows-domain"))
            implementation(project(":core:auto-readout-domain"))
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources"
}
