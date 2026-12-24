// narrator モジュールの共通設定。シミュレーター固有の依存は各モジュールで追加する
plugins {
    id("feature-compose")
}

private val libs = versionCatalogs.named("libs")

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:auto-readout-domain"))
            implementation(project(":core:manual-readout-domain"))
            implementation(project(":core:narrator"))
            implementation(project(":core:telemetry-log-domain"))
            implementation(project.dependencies.platform(libs.findLibrary("kotlinx-coroutines-bom").get()))
            implementation(libs.findLibrary("kotlinx-coroutinesCore").get())
        }
        jvmTest.dependencies {
            implementation(libs.findLibrary("kotlin-testJunit").get())
            implementation(libs.findLibrary("junit").get())
            implementation(project.dependencies.platform(libs.findLibrary("kotlinx-coroutines-bom").get()))
            implementation(libs.findLibrary("kotlinx-coroutinesTest").get())
            implementation(libs.findLibrary("mockk").get())
        }
    }
}
