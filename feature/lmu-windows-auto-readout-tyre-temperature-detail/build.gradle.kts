plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.lmuwindowsautoreadout.tyretemperaturedetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:lmu-windows-domain"))
            implementation(libs.compose.material.symbols)
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.lmuwindowsautoreadout.tyretemperaturedetail.generated.resources"
}
