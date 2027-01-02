plugins {
    id("feature-compose-screenshot")
    `java-test-fixtures`
}

val generateAppVersionSource =
    tasks.register<GenerateAppVersionSourceTask>("generateAppVersionSource") {
        appVersion.set(providers.gradleProperty("appVersion"))
        packageName.set("kurou.kodriver.feature.main")
        fileName.set("GeneratedAppVersion.kt")
        constantName.set("GENERATED_APP_VERSION")
        outputDir.set(layout.buildDirectory.dir("generated/source/appVersion/commonMain/kotlin"))
    }

kotlin {
    android {
        namespace = "kurou.kodriver.feature.main"
        withHostTest {
            isIncludeAndroidResources = true
        }
    }

    sourceSets {
        commonMain {
            kotlin.srcDir(generateAppVersionSource.flatMap { it.outputDir })
        }
        commonMain.dependencies {
            implementation(project(":core:server-connection-domain"))
            implementation(project(":core:gt7-ps5-domain"))
            implementation(project(":core:ace-windows-domain"))
            implementation(project(":core:acr-windows-domain"))
            implementation(project(":core:iracing-windows-domain"))
            implementation(project(":core:lmu-windows-domain"))
            implementation(project(":core:manual-readout-domain"))
            implementation(project(":core:speech-recognition-domain"))
            implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
            implementation(libs.kotlinx.coroutinesCore)
            implementation(libs.compose.material3.adaptive.layout)
            implementation(libs.compose.material.symbols)
        }
        jvmTest.dependencies {
            implementation(libs.junit)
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
    packageOfResClass = "kurou.kodriver.feature.main.generated.resources"
    publicResClass = true
}

dependencies {
    testFixturesImplementation(project(":core:domain"))
    testFixturesImplementation(project(":core:gt7-ps5-domain"))
    // testFixturesApi の行は、app のテストコンパイルに型を中継するために必要
    testFixturesApi(project(":core:ace-windows-domain"))
    testFixturesApi(project(":core:debug-domain"))
    testFixturesImplementation(platform(libs.koin.bom))
    testFixturesImplementation(libs.koin.core)
    testFixturesImplementation(platform(libs.kotlinx.coroutines.bom))
    testFixturesImplementation(libs.kotlinx.coroutinesCore)
}
