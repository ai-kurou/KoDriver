import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

val generatedAppVersionDir = layout.buildDirectory.dir("generated/source/appVersion/commonMain/kotlin")
val generatedAppVersionFile =
    generatedAppVersionDir.map {
        it.file("kurou/kodriver/feature/main/GeneratedAppVersion.kt")
    }
val generateAppVersionSource =
    tasks.register("generateAppVersionSource") {
        val appVersion = providers.gradleProperty("appVersion").get()
        val outputFile = generatedAppVersionFile.get().asFile

        inputs.property("appVersion", appVersion)
        outputs.file(outputFile)

        doLast {
            outputFile.parentFile.mkdirs()
            outputFile.writeText(
                """
                package kurou.kodriver.feature.main

                internal const val GENERATED_APP_VERSION = "$appVersion"
                """.trimIndent() + "\n",
            )
        }
    }

plugins {
    id("feature-compose-screenshot")
    `java-test-fixtures`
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
            kotlin.srcDir(generatedAppVersionDir)
        }
        commonMain.dependencies {
            implementation(project(":core:domain"))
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
            implementation(project(":core:designsystem"))
            implementation(libs.compose.material3.adaptive.layout)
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

tasks.withType<KotlinCompilationTask<*>>().configureEach {
    dependsOn(generateAppVersionSource)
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
