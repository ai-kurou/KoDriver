rootProject.name = "KoDriver"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

include(":app:androidApp")
include(":app:androidBenchmark")
include(":app:desktopApp")
include(":app:shared")
include(":core:domain")
include(":core:lmu-windows-domain")
include(":core:ace-windows-domain")
include(":core:gt7-ps5-domain")
include(":core:auto-readout-domain")
include(":core:telemetry-log-domain")
include(":core:server-connection-domain")
include(":core:overlay-domain")
include(":core:manual-readout-domain")
include(":core:microphone-domain")
include(":core:speech-recognition-domain")
include(":core:feedback-domain")
include(":core:debug-domain")
include(":core:data")
include(":core:lmu-windows-data")
include(":core:lmu-windows-rest-api-data")
include(":core:gt7-ps5-data")
include(":core:ace-windows-data")
include(":core:device-volume-data")
include(":core:server-discovery-data")
include(":core:speech-recognition-data")
include(":core:text-to-speech-data")
include(":core:windows-startup-data")
include(":core:windows-hotkey-data")
include(":core:windows-shared-memory")
include(":core:designsystem")
include(":core:narrator")
include(":feature:main")
include(":feature:speech-recognition")
include(":feature:server-connection")
include(":feature:splash")
include(":feature:lmu-windows-narrator")
include(":feature:other-license-detail")
include(":feature:other-android-audio-usage-detail")
include(":feature:other-list")
include(":feature:other-server-ip-detail")
include(":feature:other-console-ip-detail")
include(":feature:other-overlay-text-size-detail")
include(":feature:other-overlay-text-color-detail")
include(":feature:other-overlay-background-opacity-detail")
include(":feature:other-microphone-cut-quiet-sound-detail")
include(":feature:other-wake-word-hotkey-detail")
include(":feature:other-readout-start-sound-detail")
include(":feature:other-theme-detail")
include(":feature:other-volume-detail")
include(":feature:other-voice-detail")
include(":feature:other-voice-speed-detail")
include(":feature:other-voice-pitch-detail")
include(":feature:other-feedback-detail")
include(":feature:auto-readout-list")
include(":feature:manual-readout-list")
include(":feature:manual-readout-detail")
include(":feature:speech-recognition-list")
include(":feature:lmu-windows-auto-readout-vehicle-approach-detail")
include(":feature:lmu-windows-auto-readout-flag-detail")
include(":feature:lmu-windows-auto-readout-my-best-lap-detail")
include(":feature:lmu-windows-auto-readout-pit-timing-detail")
include(":feature:lmu-windows-auto-readout-vehicle-damage-detail")
include(":feature:lmu-windows-auto-readout-tyre-temperature-detail")
include(":feature:lmu-windows-auto-readout-remaining-virtual-energy-detail")
include(":feature:lmu-windows-auto-readout-remaining-fuel-detail")
include(":feature:lmu-windows-auto-readout-tyre-wear-detail")
include(":feature:lmu-windows-auto-readout-brake-temperature-detail")
include(":feature:lmu-windows-auto-readout-brake-wear-detail")
include(":feature:gt7-ps5-auto-readout-my-best-lap-detail")
include(":feature:gt7-ps5-auto-readout-remaining-fuel-detail")
include(":feature:gt7-ps5-auto-readout-remaining-fuel-laps-detail")
include(":feature:gt7-ps5-auto-readout-tyre-temperature-detail")
include(":feature:gt7-ps5-narrator")
include(":feature:ace-windows-narrator")
include(":feature:ace-windows-auto-readout-remaining-fuel-detail")
include(":feature:ace-windows-auto-readout-flag-detail")
include(":feature:ace-windows-auto-readout-tyre-temperature-detail")
include(":feature:ace-windows-auto-readout-vehicle-approach-detail")
include(":feature:ace-windows-auto-readout-my-best-lap-detail")
include(":feature:ace-windows-auto-readout-remaining-fuel-laps-detail")
include(":feature:ace-windows-auto-readout-brake-temperature-detail")
include(":feature:ace-windows-auto-readout-ffb-clipping-detail")
include(":feature:other-log-list")
include(":feature:other-log-detail")
include(":feature:lmu-windows-debug-state-detail")
include(":feature:ace-windows-debug-state-detail")
include(":feature:gt7-ps5-debug-state-detail")
include(":feature:narrator-overlay")
include(":server")
