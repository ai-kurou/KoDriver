plugins {
    id("jvm-library")
    alias(libs.plugins.ktor)
    alias(libs.plugins.kotlinxSerialization)
}

group = "kurou.kodriver"
version = "1.0.0"
application {
    mainClass = "kurou.kodriver.ApplicationKt"
}

val generateBuildConfig =
    tasks.register<GenerateAppVersionSourceTask>("generateBuildConfig") {
        appVersion.set(providers.gradleProperty("appVersion"))
        packageName.set("kurou.kodriver")
        fileName.set("BuildConfig.kt")
        constantName.set("APP_VERSION")
        objectName.set("BuildConfig")
        outputDir.set(layout.buildDirectory.dir("generated/buildConfig"))
    }

kotlin.sourceSets.main {
    kotlin.srcDir(generateBuildConfig.flatMap { it.outputDir })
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
