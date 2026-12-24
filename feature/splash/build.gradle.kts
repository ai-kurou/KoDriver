plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.splash"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.animation)
            implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
            implementation(libs.kotlinx.coroutinesCore)
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.splash.generated.resources"
}
