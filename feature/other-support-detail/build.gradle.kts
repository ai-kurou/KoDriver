plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.othersupportdetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:designsystem"))
        }
        jvmTest.dependencies {
            implementation(libs.mockk)
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.othersupportdetail.generated.resources"
}
