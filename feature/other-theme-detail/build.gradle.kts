plugins {
    id("feature-compose-screenshot")
    `java-test-fixtures`
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.otherthemedetail"
    }

    sourceSets {
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.otherthemedetail.generated.resources"
}

dependencies {
    // testFixturesApi の行は、app のテストコンパイルに型を中継するために必要
    testFixturesApi(project(":core:domain"))
    testFixturesImplementation(platform(libs.koin.bom))
    testFixturesImplementation(libs.koin.core)
    testFixturesImplementation(platform(libs.kotlinx.coroutines.bom))
    testFixturesImplementation(libs.kotlinx.coroutinesCore)
}
