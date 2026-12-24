plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.lmuwindowsautoreadout.vehicledamagedetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:lmu-windows-domain"))
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.lmuwindowsautoreadout.vehicledamagedetail.generated.resources"
}
