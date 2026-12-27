plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.otherlogdetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:telemetry-log-domain"))
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.compose.material.symbols)
        }
        jvmTest.dependencies {
            implementation(project(":core:ace-windows-domain"))
            implementation(project(":core:lmu-windows-domain"))
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.otherlogdetail.generated.resources"
}
