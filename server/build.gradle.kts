plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.ktor)
    alias(libs.plugins.kotlinxSerialization)
    alias(libs.plugins.kover)
}

group = "kurou.kodriver"
version = "1.0.0"
application {
    mainClass = "kurou.kodriver.ApplicationKt"
}

val generateBuildConfig =
    tasks.register("generateBuildConfig") {
        val appVersion = providers.gradleProperty("appVersion")
        val outputDir = layout.buildDirectory.dir("generated/buildConfig")
        inputs.property("appVersion", appVersion)
        outputs.dir(outputDir)
        doLast {
            val dir = outputDir.get().asFile.resolve("kurou/kodriver")
            dir.mkdirs()
            dir.resolve("BuildConfig.kt").writeText(
                """
                package kurou.kodriver

                internal object BuildConfig {
                    const val APP_VERSION = "${appVersion.get()}"
                }
                """.trimIndent(),
            )
        }
    }

kotlin.sourceSets.main {
    kotlin.srcDir(generateBuildConfig.map { layout.buildDirectory.dir("generated/buildConfig") })
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:ace-windows-domain"))
    implementation(project(":core:acr-windows-domain"))
    implementation(project(":core:iracing-windows-domain"))
    implementation(project(":core:lmu-windows-domain"))
    implementation(libs.logback)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    implementation(platform(libs.kotlinx.serialization.bom))
    implementation(libs.kotlinx.serialization.json)
    implementation(platform(libs.ktor.bom))
    implementation(libs.ktor.serverCore)
    implementation(libs.ktor.serverNetty)
    implementation(libs.ktor.serverWebsockets)
    implementation(libs.jmdns)
    implementation(platform(libs.sentry.bom))
    implementation(libs.sentry)
    testImplementation(platform(libs.ktor.bom))
    testImplementation(libs.ktor.clientWebsockets)
    testImplementation(libs.ktor.serverTestHost)
    testImplementation(platform(libs.kotlinx.coroutines.bom))
    testImplementation(libs.kotlinx.coroutinesTest)
    testImplementation(libs.kotlin.testJunit)
    testImplementation(libs.mockk)
}

kotlin {
    explicitApi()
}
