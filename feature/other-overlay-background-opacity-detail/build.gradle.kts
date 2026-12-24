plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.otheroverlaybackgroundopacitydetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:overlay-domain"))
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.otheroverlaybackgroundopacitydetail.generated.resources"
}
