plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.narratoroverlay"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:designsystem"))
            implementation(project(":core:domain"))
            implementation(project(":core:overlay-domain"))
            implementation(project(":core:telemetry-log-domain"))
            implementation(project(":core:speech-recognition-domain"))
            implementation(libs.koin.compose)
        }
        jvmTest.dependencies {
            implementation(project(":core:ace-windows-domain"))
            implementation(libs.mockk)
            implementation(libs.kotlinx.coroutinesTest)
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.narratoroverlay.generated.resources"
}
