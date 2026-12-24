plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.manualreadoutdetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:gt7-ps5-domain"))
            implementation(project(":core:manual-readout-domain"))
            implementation(project(":core:speech-recognition-domain"))
            implementation(project(":core:ace-windows-domain"))
            implementation(project(":core:acr-windows-domain"))
            implementation(project(":core:lmu-windows-domain"))
            implementation(libs.compose.animation)
            implementation(libs.compose.material.symbols)
            implementation(libs.reorderable)
            implementation(libs.androidx.lifecycle.runtimeCompose)
        }
        jvmTest.dependencies {
            implementation(project(":core:iracing-windows-domain"))
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.manualreadoutdetail.generated.resources"
}
