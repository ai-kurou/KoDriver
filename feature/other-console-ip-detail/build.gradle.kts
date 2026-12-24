plugins {
    id("feature-compose-screenshot")
    id("android-screenshot")
    `java-test-fixtures`
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.otherconsoleipdetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:server-connection-domain"))
            implementation(project(":core:gt7-ps5-domain"))
            implementation(libs.compose.material.symbols)
        }
        named("androidHostTest") {
            dependencies {
                implementation(libs.androidx.activity.compose)
                implementation(libs.mockk)
            }
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.otherconsoleipdetail.generated.resources"
}

dependencies {
    testFixturesImplementation(project(":core:domain"))
    testFixturesImplementation(project(":core:server-connection-domain"))
    testFixturesImplementation(project(":core:gt7-ps5-domain"))
    testFixturesImplementation(platform(libs.koin.bom))
    testFixturesImplementation(libs.koin.core)
    testFixturesImplementation(platform(libs.kotlinx.coroutines.bom))
    testFixturesImplementation(libs.kotlinx.coroutinesCore)
}
