plugins {
    id("kmp-jvm-android")
}

kotlin {
    android {
        namespace = "kurou.kodriver.core.feedbackdata"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:feedback-domain"))
            implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
            implementation(libs.kotlinx.coroutinesCore)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
        }
        named("jvmAndroidMain") {
            dependencies {
                implementation(project.dependencies.platform(libs.sentry.bom))
                implementation(libs.sentry)
            }
        }
        jvmTest.dependencies {
            implementation(libs.kotlin.testJunit)
            implementation(libs.junit)
            implementation(project.dependencies.platform(libs.kotlinx.coroutines.bom))
            implementation(libs.kotlinx.coroutinesTest)
        }
    }
}
