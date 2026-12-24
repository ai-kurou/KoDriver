plugins {
    id("feature-compose-screenshot")
    `java-test-fixtures`
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.otheroverlaytextcolordetail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:overlay-domain"))
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.otheroverlaytextcolordetail.generated.resources"
}

dependencies {
    testFixturesImplementation(project(":core:domain"))
    testFixturesImplementation(project(":core:overlay-domain"))
    testFixturesImplementation(platform(libs.koin.bom))
    testFixturesImplementation(libs.koin.core)
    testFixturesImplementation(platform(libs.kotlinx.coroutines.bom))
    testFixturesImplementation(libs.kotlinx.coroutinesCore)
}
