plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.othersharedmemorypollingintervaldetail"
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.othersharedmemorypollingintervaldetail.generated.resources"
}
