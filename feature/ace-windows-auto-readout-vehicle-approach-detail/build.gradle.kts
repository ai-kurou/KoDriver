plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.acewindowsautoreadout.vehicleapproachdetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:ace-windows-domain"))
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.acewindowsautoreadout.vehicleapproachdetail.generated.resources"
}
