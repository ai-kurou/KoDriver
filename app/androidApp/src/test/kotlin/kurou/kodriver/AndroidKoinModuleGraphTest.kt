package kurou.kodriver

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import kurou.kodriver.core.acewindowsdata.androidAceWindowsDataModule
import kurou.kodriver.core.acrwindowsdata.androidAcrWindowsDataModule
import kurou.kodriver.core.appupdatedata.androidAppUpdateDataModule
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
import kurou.kodriver.presentation.featureModules
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.test.check.checkKoinModules
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * KoDriverApplication.kt の composition root（androidDataModule + gt7Ps5DataModule +
 * deviceVolumeDataModule + windowsStartupDataModule + featureModules + appVersion 定数）と
 * 同一のモジュール構成を、Koin の `checkKoinModules()` で実際に解決してみることで検証する。
 *
 * 登録漏れ・型不一致・依存解決不能な構成があっても、これまでは実際にその画面/機能を操作するまで
 * 実行時エラーとして顕在化しなかった（#1445）。このテストは KoDriverApplication.kt が束ねる
 * モジュール一覧が変わったときに追随して更新すること。
 *
 * Android 版は LMU/ACE 系の実データを Windows 共有メモリではなく KoDriver サーバーへの
 * WebSocket 経由で取得するため（`lmuWindowsDataModule`/`aceWindowsDataModule` を含まない）、
 * `DesktopKoinModuleGraphTest` と異なりダミー実装での置き換えは不要。
 *
 * Android リソースを含めると Manifest の KoDriverApplication が起動して Koin を開始してしまうため、
 * `@Config` で素の Application を指定して実行する。
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class AndroidKoinModuleGraphTest {
    @Suppress("DEPRECATION") // verify() はコンストラクタ DSL の静的検証で、ラムダ DSL の定義を解決検証できないため移行しない
    @Test
    fun `Android構成のKoinモジュールグラフが解決可能である`() {
        val context = ApplicationProvider.getApplicationContext<Application>()

        // 手動一覧の送信 UseCase と LMU Narrator の購読 UseCase も実 DataModule の依頼 Repository で解決する。
        checkKoinModules(
            listOf(
                androidDataModule(context),
                androidAppUpdateDataModule(context),
                telemetryLogDataModule(context),
                feedbackDataModule,
                androidLmuWindowsDataModule(context),
                androidAceWindowsDataModule(context),
                androidAcrWindowsDataModule(context),
                androidIracingWindowsDataModule,
                iracingWindowsPreferencesDataModule(context.filesDir.absolutePath),
                gt7Ps5DataModule,
                deviceVolumeDataModule,
                serverDiscoveryDataModule,
                speechRecognitionDataModule,
                textToSpeechDataModule,
                windowsStartupDataModule,
            ) +
                featureModules +
                listOf(module { single(named("appVersion")) { "test" } }),
        ) {
            // 開始音ダイアログ・手動読み上げ一覧/詳細のシミュレーター ID。
            // 詳細の setId にも同じ String を注入し、存在しないセットとして解決する。
            withInstance("lmu_windows")
        }
    }
}
