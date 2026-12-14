plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.speechrecognitionlist"
        withHostTest {
            isIncludeAndroidResources = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:domain"))
            implementation(project(":core:manual-readout-domain"))
            implementation(project(":core:speech-recognition-domain"))
            implementation(project(":core:designsystem"))
            implementation(libs.compose.material.symbols)
        }
        jvmTest.dependencies {
            implementation(project(":core:ace-windows-domain"))
            implementation(project(":core:acr-windows-domain"))
            implementation(project(":core:gt7-ps5-domain"))
            implementation(project(":core:lmu-windows-domain"))
            implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
            implementation(libs.kotlinx.coroutinesTest)
            implementation(libs.mockk)
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.speechrecognitionlist.generated.resources"
}
