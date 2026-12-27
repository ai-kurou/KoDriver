import com.android.build.api.variant.HasHostTestsBuilder
import com.android.build.api.variant.HostTestBuilder
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    id("vosk-model")
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kover)
    alias(libs.plugins.androidxBaselineProfile)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}
dependencies {
    implementation(project(":app:shared"))
    implementation(project(":core:data"))
    implementation(project(":core:app-update-data"))
    implementation(project(":core:telemetry-log-data"))
    implementation(project(":core:feedback-data"))
    implementation(project(":core:ace-windows-data"))
    implementation(project(":core:acr-windows-data"))
    implementation(project(":core:iracing-windows-data"))
    implementation(project(":core:gt7-ps5-data"))
    implementation(project(":core:lmu-windows-data"))
    implementation(project(":core:device-volume-data"))
    implementation(project(":core:server-discovery-data"))
    implementation(project(":core:speech-recognition-data"))
    implementation(project(":core:text-to-speech-data"))
    // JVM 専用モジュール経由の JNA JAR が vosk-android の JNA AAR と重複するため除外する
    implementation(project(":core:windows-startup-data")) {
        exclude(group = "net.java.dev.jna")
    }

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.profileinstaller)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    implementation(platform(libs.sentry.bom))
    implementation(libs.sentry.android)

    debugImplementation(libs.compose.uiTooling)

    androidTestImplementation(libs.androidx.testExt.junit)
    androidTestImplementation(libs.compose.uiTestJunit4)
    androidTestImplementation(testFixtures(project(":app:shared")))
    debugImplementation(libs.compose.uiTest)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.testExt.junit)
    testImplementation(platform(libs.koin.bom))
    testImplementation(libs.koin.test)

    baselineProfile(project(":app:androidBenchmark"))
}

android {
    namespace = "kurou.kodriver"
    compileSdk {
        version =
            release(
                libs.versions.android.compileSdk
                    .get()
                    .toInt(),
            ) {
                minorApiLevel =
                    libs.versions.android.compileSdkMinor
                        .get()
                        .toInt()
            }
    }
    base.archivesName = "KoDriver-android-${providers.gradleProperty("appVersion").get()}"

    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        applicationId = "kurou.kodriver"
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
        targetSdk =
            libs.versions.android.targetSdk
                .get()
                .toInt()
        versionCode = providers.gradleProperty("androidVersionCode").get().toInt()
        versionName = providers.gradleProperty("appVersion").get()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    val localProps =
        Properties().apply {
            val f = rootProject.file("local.properties")
            if (f.exists()) f.inputStream().use { load(it) }
        }
    val storeFile = System.getenv("STORE_FILE") ?: localProps.getProperty("STORE_FILE")
    val storePassword = System.getenv("STORE_PASSWORD") ?: localProps.getProperty("STORE_PASSWORD")
    val keyAlias = System.getenv("KEY_ALIAS") ?: localProps.getProperty("KEY_ALIAS")
    val keyPassword = System.getenv("KEY_PASSWORD") ?: localProps.getProperty("KEY_PASSWORD")

    if (storeFile != null && storePassword != null && keyAlias != null && keyPassword != null) {
        signingConfigs {
            create("release") {
                this.storeFile = rootProject.file(storeFile)
                this.storePassword = storePassword
                this.keyAlias = keyAlias
                this.keyPassword = keyPassword
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            val releaseConfig = signingConfigs.findByName("release")
            if (releaseConfig != null) signingConfig = releaseConfig
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    lint {
        abortOnError = true
        warningsAsErrors = false
        // minSdk 未満の API を SDK_INT ガードなしで使うと古い端末でのみクラッシュするため、重大度を error に固定する（方針は docs/coding-conventions.md）
        error += setOf("NewApi", "InlinedApi")
    }
}

// AGP 9.5 は compose が有効だと全バリアントで Compose Preview 用タスクを作り、その作成にはユニットテストと Android リソースが必要になる。
// release 系バリアントはユニットテストが無効になっているため、ここで有効に戻す
androidComponents {
    beforeVariants { variantBuilder ->
        (variantBuilder as HasHostTestsBuilder).hostTests[HostTestBuilder.UNIT_TEST_TYPE]?.apply {
            enable = true
            includeAndroidResources = true
        }
    }
}

// Voskの日本語モデルを全ビルドのassetsへ同梱する。OSの音声認識（SpeechRecognizer）は認識の開始ごとに開始音が鳴るため使わない
val prepareVoskModel =
    tasks.named<PrepareVoskModelTask>("prepareVoskModel") {
        modelPath.set("vosk-model-ja")
        outputDir.set(layout.buildDirectory.dir("voskModelAssets"))
    }
androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(prepareVoskModel, PrepareVoskModelTask::outputDir)
    }
}

// 上で有効にしたのは Compose Preview のタスク作成を通すためで、debug 以外のバリアントのユニットテストは実行しない
tasks.configureEach {
    if (name.startsWith("test") && name.endsWith("UnitTest") && name != "testDebugUnitTest") {
        enabled = false
    }
}

baselineProfile {
    // 起動時間短縮のため、Macrobenchmark実行時にBaseline Profileの再生成もあわせて行う
    automaticGenerationDuringBuild = false
    saveInSrc = true
}

kotlin {
    explicitApi()
}
