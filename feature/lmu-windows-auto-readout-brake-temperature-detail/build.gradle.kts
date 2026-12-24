plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:auto-readout-domain"))
            implementation(project(":core:lmu-windows-domain"))
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources"
}
