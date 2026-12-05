# デスクトップのリリースビルド（ProGuard 縮小のみ。難読化・最適化は行わない）の keep ルール。
# 縮小は到達可能性で判定するため、リフレクション・JNI・ServiceLoader・シリアライザ経由で
# 参照されるクラスだけをここに残す。新しいリフレクション依存を足したら、このファイルを確認すること。

-dontobfuscate
-dontoptimize
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,AnnotationDefault

# メインクラスとアプリ本体（ServiceLoader・Koin モジュール定義はリフレクションで参照される）
-keep class kurou.kodriver.MainKt { *; }

# JNA: Native.register / Library の interface 実装とコールバック、Structure はリフレクションでフィールドを読む
-keep class com.sun.jna.** { *; }
-keep interface * extends com.sun.jna.Library { *; }
-keep interface * extends com.sun.jna.Callback { *; }
-keep class * extends com.sun.jna.Structure { *; }
-keep class * extends com.sun.jna.Callback { *; }
-dontwarn com.sun.jna.**

# Vosk: LibVosk は JNA の Library interface、ネイティブ側の Java コールバックも含む
-keep class org.vosk.** { *; }
-dontwarn org.vosk.**

# kotlinx.serialization: @Serializable のシリアライザ生成クラスと companion の serializer() を残す
-keepclassmembers class kurou.kodriver.** {
    *** Companion;
}
-keepclasseswithmembers class kurou.kodriver.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class kurou.kodriver.**$$serializer { *; }
-keepclassmembers @kotlinx.serialization.Serializable class kurou.kodriver.** {
    static **$$serializer INSTANCE;
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}

# Room / androidx.sqlite (bundled) : 生成される *_Impl と JNI 側から参照されるクラス
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep class **_Impl { *; }
-keep class androidx.sqlite.driver.bundled.** { *; }
-keep class androidx.sqlite.** { native <methods>; }
-dontwarn androidx.sqlite.**

# Ktor server (Netty) / client: エンジンは ServiceLoader と Netty のリフレクションで解決される
-keep class io.ktor.** { *; }
-keep class io.netty.** { *; }
-keep class kotlinx.coroutines.** { *; }
-dontwarn io.netty.**
-dontwarn io.ktor.**
-dontwarn org.slf4j.**

# logback / slf4j: 設定ファイルとサービスローダーで解決される
-keep class ch.qos.logback.** { *; }
-keep class org.slf4j.** { *; }
-dontwarn ch.qos.logback.**

# jmDNS: ServiceInfo.create などが EnumMap(enum のクラス) を使う。縮小で enum の values() が除かれると
# EnumMap の keyUniverse が null になり NullPointerException で mDNS 広告が失敗する
-keep class javax.jmdns.** { *; }
-dontwarn javax.jmdns.**

# Sentry: SDK 内部のリフレクションとシリアライザ
-keep class io.sentry.** { *; }
-dontwarn io.sentry.**

# Koin: 型引数をリフレクションで解決する箇所がある
-keep class org.koin.** { *; }
-dontwarn org.koin.**

# DataStore / Compose / Kotlin のメタデータ
-keep class androidx.datastore.** { *; }
-dontwarn androidx.datastore.**
-keep class kotlin.Metadata { *; }
-keep class kotlin.reflect.** { *; }
-dontwarn kotlin.reflect.**

# 任意依存の参照先: OkHttp（Sentry / Ktor クライアント経由）が Conscrypt・BouncyCastle・OpenJSSE・GraalVM を
# 任意に参照する。いずれも未同梱でも実行時は分岐で回避されるため警告のみ抑止する。
-dontwarn okhttp3.internal.**
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
-dontwarn org.graalvm.**
# Kotlin stdlib の新しい API（atomics / uuid）と内部アノテーションへの参照（実行経路では使われない）
-dontwarn kotlin.concurrent.atomics.**
-dontwarn kotlin.uuid.**
-dontwarn kotlin.jvm.internal.EnhancedNullability
