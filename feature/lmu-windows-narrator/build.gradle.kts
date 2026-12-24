plugins {
    id("feature-narrator")
    alias(libs.plugins.kotlinxSerialization)
    `java-test-fixtures`
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.lmuwindowsnarrator"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:lmu-windows-domain"))
            implementation(project(":core:debug-domain"))
            implementation(project.dependencies.platform(libs.kotlinx.serialization.bom))
            implementation(libs.kotlinx.serialization.json)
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
