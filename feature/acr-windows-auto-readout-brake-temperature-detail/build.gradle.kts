plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.acrwindowsautoreadout.braketemperaturedetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:acr-windows-domain"))
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.acrwindowsautoreadout.braketemperaturedetail.generated.resources"
}
