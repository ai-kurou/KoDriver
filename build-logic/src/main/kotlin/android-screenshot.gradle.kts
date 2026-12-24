// Android スクリーンショットテスト（androidHostTest）の共通設定
plugins {
    id("kmp-library")
}

private val libs = versionCatalogs.named("libs")

kotlin {
    android {
        withHostTest {
            isIncludeAndroidResources = true
        }
    }

    sourceSets {
        named("androidHostTest") {
            kotlin.srcDir(
                rootProject.layout.projectDirectory.dir(
                    "build-logic/src/featureComposeScreenshotAndroidHostTest/kotlin",
                ),
            )
            dependencies {
                implementation(libs.findLibrary("kotlin-testJunit").get())
                implementation(libs.findLibrary("junit").get())
                implementation(libs.findLibrary("compose-uiTest").get())
                implementation(libs.findLibrary("compose-uiTestJunit4").get())
                implementation(libs.findLibrary("robolectric").get())
                implementation(libs.findLibrary("roborazzi-compose").get())
                implementation(libs.findLibrary("roborazzi-core").get())
            }
        }
    }
}
