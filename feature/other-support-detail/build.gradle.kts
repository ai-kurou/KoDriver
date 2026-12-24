plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.othersupportdetail"
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.othersupportdetail.generated.resources"
}
