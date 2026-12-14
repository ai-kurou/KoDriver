plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.kover)
}

dependencies {
    implementation(project(":core:domain"))
    implementation(platform(libs.kotlinx.coroutines.bom))
    implementation(libs.kotlinx.coroutinesCore)
    implementation(libs.jna)
    implementation(libs.jna.platform)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)

    testImplementation(libs.kotlin.testJunit)
    testImplementation(libs.junit)
    testImplementation(platform(libs.kotlinx.coroutines.bom))
    testImplementation(libs.kotlinx.coroutinesTest)
}

kover {
    reports {
        filters {
            excludes {
                classes("kurou.kodriver.core.windowsstartupdata.windows.JnaStartupRegistryApi")
                classes("kurou.kodriver.core.windowsstartupdata.WindowsStartupDataModuleKt*")
                classes("kurou.kodriver.core.windowsstartupdata.NoOpStartupEnabledRepository")
            }
        }
    }
}

kotlin {
    explicitApi()
}
