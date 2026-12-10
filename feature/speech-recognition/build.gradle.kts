plugins {
    id("feature-compose-screenshot")
    `java-test-fixtures`
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.speechrecognition"
        withHostTest {
            isIncludeAndroidResources = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.domain)
            implementation(projects.core.manualReadoutDomain)
            implementation(projects.core.microphoneDomain)
            implementation(projects.core.speechRecognitionDomain)
            implementation(projects.core.gt7Ps5Domain)
            implementation(projects.core.aceWindowsDomain)
            implementation(projects.core.acrWindowsDomain)
            implementation(projects.core.lmuWindowsDomain)
            implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
            implementation(libs.kotlinx.coroutinesCore)
            implementation(projects.core.designsystem)
            implementation(libs.compose.material.symbols)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
        jvmTest.dependencies {
            implementation(libs.kotlin.testJunit)
            implementation(libs.junit)
            implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
            implementation(libs.kotlinx.coroutinesTest)
            implementation(libs.mockk)
        }
        named("androidHostTest") {
            dependencies {
                implementation(libs.kotlin.testJunit)
                implementation(libs.junit)
                implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
                implementation(libs.kotlinx.coroutinesTest)
                implementation(libs.mockk)
            }
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.speechrecognition.generated.resources"
    publicResClass = true
}

dependencies {
    testFixturesImplementation(projects.core.speechRecognitionDomain)
    testFixturesImplementation(platform(libs.koin.bom))
    testFixturesImplementation(libs.koin.core)
    testFixturesImplementation(platform(libs.kotlinx.coroutines.bom))
    testFixturesImplementation(libs.kotlinx.coroutinesCore)
    testFixturesImplementation(projects.core.domain)
}
