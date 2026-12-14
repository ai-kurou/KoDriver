plugins {
    id("feature-compose")
    alias(libs.plugins.kotlinxSerialization)
    `java-test-fixtures`
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.lmuwindowsnarrator"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:auto-readout-domain"))
            implementation(project(":core:telemetry-log-domain"))
            implementation(project(":core:lmu-windows-domain"))
            implementation(project(":core:domain"))
            implementation(project(":core:debug-domain"))
            implementation(project(":core:manual-readout-domain"))
            implementation(project(":core:narrator"))
            implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
            implementation(libs.kotlinx.coroutinesCore)
            implementation(project.dependencies.platform(libs.kotlinx.serialization.bom))
            implementation(libs.kotlinx.serialization.json)
        }
        jvmTest.dependencies {
            implementation(libs.kotlin.testJunit)
            implementation(libs.junit)
            implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
            implementation(libs.kotlinx.coroutinesTest)
            implementation(libs.mockk)
        }
    }
}

dependencies {
    testFixturesImplementation(project(":core:domain"))
    testFixturesImplementation(project(":core:manual-readout-domain"))
    testFixturesImplementation(project(":core:lmu-windows-domain"))
    testFixturesImplementation(platform(libs.koin.bom))
    testFixturesImplementation(libs.koin.core)
}
