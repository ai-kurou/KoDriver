plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.speechrecognitionlist"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:manual-readout-domain"))
            implementation(project(":core:speech-recognition-domain"))
            implementation(libs.compose.material3.adaptive.layout)
            implementation(libs.compose.material.symbols)
        }
        jvmTest.dependencies {
            implementation(project(":core:ace-windows-domain"))
            implementation(project(":core:acr-windows-domain"))
            implementation(project(":core:gt7-ps5-domain"))
            implementation(project(":core:iracing-windows-domain"))
            implementation(project(":core:lmu-windows-domain"))
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.speechrecognitionlist.generated.resources"
}
