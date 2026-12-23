plugins {
    id("feature-compose-screenshot")
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:iracing-windows-domain"))
            implementation(project(":core:designsystem"))
        }
        jvmTest.dependencies {
            implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
            implementation(libs.kotlinx.coroutinesTest)
            implementation(libs.mockk)
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources"
}
