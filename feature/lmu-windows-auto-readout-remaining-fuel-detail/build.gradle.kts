plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android { namespace = "kurou.kodriver.feature.lmuwindowsautoreadout.remainingfueldetail" }
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:auto-readout-domain"))
            implementation(project(":core:lmu-windows-domain"))
        }
    }
}

compose.resources {
    packageOfResClass =
        "kurou.kodriver.feature.lmuwindowsautoreadout.remainingfueldetail.generated.resources"
}
