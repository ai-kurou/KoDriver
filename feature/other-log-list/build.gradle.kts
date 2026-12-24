plugins {
    id("feature-compose-screenshot")
    `java-test-fixtures`
}

kotlin {
    android {
        namespace = "kurou.kodriver.feature.otherloglist"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:designsystem"))
            implementation(project(":core:telemetry-log-domain"))
            implementation(project(":core:ace-windows-domain"))
            implementation(project(":core:lmu-windows-domain"))
            implementation(project(":core:gt7-ps5-domain"))
            implementation(libs.compose.material.symbols)
            implementation(libs.androidx.lifecycle.runtimeCompose)
        }
        jvmTest.dependencies {
            implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
            implementation(libs.kotlinx.coroutinesTest)
            implementation(libs.mockk)
        }
    }
}

compose.resources {
    packageOfResClass = "kurou.kodriver.feature.otherloglist.generated.resources"
}

dependencies {
    testFixturesImplementation(project(":core:domain"))
    // testFixturesApi の行は、app のテストコンパイルに型を中継するために必要
    testFixturesApi(project(":core:telemetry-log-domain"))
    testFixturesImplementation(platform(libs.koin.bom))
    testFixturesImplementation(libs.koin.core)
    testFixturesImplementation(platform(libs.kotlinx.coroutines.bom))
    testFixturesImplementation(libs.kotlinx.coroutinesCore)
}
