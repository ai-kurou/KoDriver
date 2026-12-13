plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.kover)
}

dependencies {
    implementation(libs.jna)
    implementation(libs.jna.platform)
    implementation(platform(libs.kotlinx.coroutines.bom))
    implementation(libs.kotlinx.coroutinesCore)

    testImplementation(libs.kotlin.testJunit)
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutinesTest)
    testImplementation(platform(libs.kotlinx.coroutines.bom))
}

val testArtifacts: Configuration = configurations.create("testArtifacts")

val testJar =
    tasks.register<Jar>("testJar") {
        archiveClassifier.set("test")
        from(sourceSets["test"].output)
    }

artifacts {
    add("testArtifacts", testJar)
}

kotlin {
    explicitApi()
}
