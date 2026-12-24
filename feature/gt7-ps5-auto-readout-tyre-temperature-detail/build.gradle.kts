plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.gt7ps5autoreadout.tyretemperaturedetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:gt7-ps5-domain"))
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.gt7ps5autoreadout.tyretemperaturedetail.generated.resources"
}
