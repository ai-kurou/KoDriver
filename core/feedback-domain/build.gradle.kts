plugins {
    id("core-domain")
}

kotlin {
    android {
        namespace = "kurou.kodriver.core.feedbackdomain"
    }

    sourceSets {
        getByName("jvmTest") {
            dependencies {
                implementation(project.dependencies.platform(libs.sentry.bom))
                implementation(libs.sentry)
            }
        }
    }
}
