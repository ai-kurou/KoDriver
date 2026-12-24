plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.othervoicespeeddetail"
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.othervoicespeeddetail.generated.resources"
}
