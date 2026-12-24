plugins {
    id("kmp-library")
}

private val libs = versionCatalogs.named("libs")

kotlin {
    sourceSets {
        commonMain.dependencies {
            // :core:domain 自身にも適用するため、自己依存は追加しない
            if (project.path != ":core:domain") {
                implementation(project(":core:domain"))
            }
            implementation(project.dependencies.platform(libs.findLibrary("kotlinx-coroutines-bom").get()))
            implementation(libs.findLibrary("kotlinx-coroutinesCore").get())
        }
        jvmTest.dependencies {
            implementation(libs.findLibrary("kotlin-testJunit").get())
            implementation(project.dependencies.platform(libs.findLibrary("kotlinx-coroutines-bom").get()))
            implementation(libs.findLibrary("kotlinx-coroutinesTest").get())
            implementation(libs.findLibrary("mockk").get())
        }
    }
}
