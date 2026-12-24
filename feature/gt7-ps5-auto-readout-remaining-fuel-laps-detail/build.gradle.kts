plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.gt7ps5autoreadout.remainingfuellapsdetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:auto-readout-domain"))
            implementation(project(":core:gt7-ps5-domain"))
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.gt7ps5autoreadout.remainingfuellapsdetail.generated.resources"
}
