// JVM 専用モジュールの共通設定
plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlinx.kover")
}

kotlin {
    explicitApi()
}
