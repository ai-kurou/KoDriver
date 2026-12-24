plugins {
    id("feature-compose")
    id("compose-screenshot")
}

private val libs = versionCatalogs.named("libs")

kotlin {
    android {
        androidResources {
            enable = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:designsystem"))
            implementation(libs.findLibrary("compose-foundation").get())
            implementation(libs.findLibrary("compose-material3").get())
            implementation(libs.findLibrary("compose-uiToolingPreview").get())
            implementation(libs.findLibrary("compose-components-resources").get())
        }
        jvmTest.dependencies {
            implementation(project.dependencies.platform(libs.findLibrary("kotlinx-coroutines-bom").get()))
            implementation(libs.findLibrary("kotlinx-coroutinesTest").get())
        }
    }
}
