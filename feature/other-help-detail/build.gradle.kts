plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.otherhelpdetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.material.symbols)
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.otherhelpdetail.generated.resources"
}
