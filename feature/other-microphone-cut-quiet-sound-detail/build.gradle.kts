plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.othermicrophonecutquietsounddetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:microphone-domain"))
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.othermicrophonecutquietsounddetail.generated.resources"
}
