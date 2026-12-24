plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.othersupportdetail"
    }

    sourceSets {
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.othersupportdetail.generated.resources"
}
