plugins {
    id("feature-compose-screenshot")
    `java-test-fixtures`
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.otherreadoutstartsounddetail"
    }

    sourceSets {
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.otherreadoutstartsounddetail.generated.resources"
}

dependencies {
    testFixturesImplementation(project(":core:domain"))
    testFixturesImplementation(platform(libs.koin.bom))
    testFixturesImplementation(libs.koin.core)
    testFixturesImplementation(platform(libs.kotlinx.coroutines.bom))
    testFixturesImplementation(libs.kotlinx.coroutinesCore)
}
