package kurou.kodriver

import android.annotation.SuppressLint
import android.app.Application
import android.provider.Settings
import io.sentry.Sentry
import io.sentry.android.core.SentryAndroid
import io.sentry.protocol.User
import kurou.kodriver.core.acewindowsdata.androidAceWindowsDataModule
import kurou.kodriver.core.acrwindowsdata.androidAcrWindowsDataModule
import kurou.kodriver.core.appupdatedata.androidAppUpdateDataModule
import kurou.kodriver.core.appupdatedata.cleanupStaleAppUpdateFiles
import kurou.kodriver.core.devicevolumedata.deviceVolumeDataModule
import kurou.kodriver.core.feedbackdata.feedbackDataModule
import kurou.kodriver.core.gt7ps5data.gt7Ps5DataModule
import kurou.kodriver.core.iracingwindowsdata.androidIracingWindowsDataModule
import kurou.kodriver.core.iracingwindowsdata.iracingWindowsPreferencesDataModule
import kurou.kodriver.core.lmuwindowsdata.androidLmuWindowsDataModule
import kurou.kodriver.core.serverdiscoverydata.serverDiscoveryDataModule
import kurou.kodriver.core.speechrecognitiondata.speechRecognitionDataModule
import kurou.kodriver.core.telemetrylogdata.telemetryLogDataModule
import kurou.kodriver.core.texttospeechdata.textToSpeechDataModule
import kurou.kodriver.core.windowsstartupdata.windowsStartupDataModule
import kurou.kodriver.data.androidDataModule
import kurou.kodriver.data.registerReadoutItemKeys
import kurou.kodriver.presentation.featureModules
import org.koin.core.context.startKoin
import org.koin.core.qualifier.named
import org.koin.dsl.module

private const val SENTRY_DSN =
    "https://93dc09daf8552c39b0eea61b4f1319ee@o4511575800676352.ingest.us.sentry.io/4511575816667136"

/**
 * KoDriverApplication の Android Application 実装。
 */
public class KoDriverApplication : Application() {
    // ANDROID_ID は Sentry の端末単位のクラッシュ集計用の識別子としてのみ使用する。
    // 広告・トラッキング用途ではないため、HardwareIds 警告は抑止する。
    @SuppressLint("HardwareIds")
    override fun onCreate() {
        super.onCreate()
        registerReadoutItemKeys()
        // アプリ内更新で取り残された APK の一時ファイルを削除する
        cleanupStaleAppUpdateFiles(this)
        SentryAndroid.init(this) { options ->
            options.dsn = SENTRY_DSN
            options.isEnabled = !BuildConfig.DEBUG
            options.environment = "android"
        }
        Sentry.setUser(
            User().apply {
                id = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
            },
        )
        startKoin {
            // composition root: データ層モジュール（:core:*data）＋ 全 feature の Koin モジュール
            // （featureModules）＋ アプリバージョン定数（named("appVersion")。server-connection 等が get で解決）を束ねる。
            modules(
                listOf(
                    androidDataModule(this@KoDriverApplication),
                    androidAppUpdateDataModule(this@KoDriverApplication),
                    telemetryLogDataModule(this@KoDriverApplication),
                    feedbackDataModule,
                    androidLmuWindowsDataModule(this@KoDriverApplication),
                    androidAceWindowsDataModule(this@KoDriverApplication),
                    androidAcrWindowsDataModule(this@KoDriverApplication),
                    androidIracingWindowsDataModule,
                    iracingWindowsPreferencesDataModule(this@KoDriverApplication.filesDir.absolutePath),
                    gt7Ps5DataModule,
                    deviceVolumeDataModule,
                    serverDiscoveryDataModule,
                    speechRecognitionDataModule,
                    textToSpeechDataModule,
                    windowsStartupDataModule,
                ) +
                    featureModules +
                    listOf(module { single(named("appVersion")) { BuildConfig.VERSION_NAME } }),
            )
        }
    }
}
