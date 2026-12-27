plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:iracing-windows-domain"))
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail.generated.resources"
}
