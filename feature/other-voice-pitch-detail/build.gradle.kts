plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.othervoicepitchdetail"
    }

    sourceSets {
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.othervoicepitchdetail.generated.resources"
}
