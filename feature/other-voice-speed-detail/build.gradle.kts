plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.othervoicespeeddetail"
    }

    sourceSets {
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.othervoicespeeddetail.generated.resources"
}
