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
            implementation(projects.core.domain)
            implementation(projects.core.manualReadoutDomain)
            implementation(projects.core.speechRecognitionDomain)
            implementation(projects.core.designsystem)
            implementation(libs.compose.material.symbols)
        }
        jvmTest.dependencies {
            implementation(projects.core.aceWindowsDomain)
            implementation(projects.core.acrWindowsDomain)
            implementation(projects.core.gt7Ps5Domain)
            implementation(projects.core.lmuWindowsDomain)
            implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
            implementation(libs.kotlinx.coroutinesTest)
            implementation(libs.mockk)
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.speechrecognitionlist.generated.resources"
}
