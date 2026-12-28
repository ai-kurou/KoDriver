package kurou.kodriver

import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kurou.kodriver.core.acewindowsdata.desktopAceWindowsPreferencesDataModule
import kurou.kodriver.core.acrwindowsdata.acrWindowsDataModule
import kurou.kodriver.core.acrwindowsdata.desktopAcrWindowsPreferencesDataModule
import kurou.kodriver.core.appupdatedata.desktopAppUpdateDataModule
import kurou.kodriver.core.devicevolumedata.deviceVolumeDataModule
import kurou.kodriver.core.feedbackdata.feedbackDataModule
import kurou.kodriver.core.gt7ps5data.gt7Ps5DataModule
import kurou.kodriver.core.iracingwindowsdata.iracingWindowsDataModule
import kurou.kodriver.core.iracingwindowsdata.iracingWindowsPreferencesDataModule
import kurou.kodriver.core.lmuwindowsdata.desktopLmuWindowsPreferencesDataModule
import kurou.kodriver.core.lmuwindowsrestapidata.lmuWindowsRestApiDataModule
import kurou.kodriver.core.serverdiscoverydata.serverDiscoveryDataModule
import kurou.kodriver.core.speechrecognitiondata.speechRecognitionDataModule
import kurou.kodriver.core.telemetrylogdata.telemetryLogDataModule
import kurou.kodriver.core.texttospeechdata.textToSpeechDataModule
import kurou.kodriver.core.windowshotkeydata.windowsHotkeyDataModule
import kurou.kodriver.core.windowsstartupdata.windowsStartupDataModule
import kurou.kodriver.data.desktopDataModule
import kurou.kodriver.domain.acewindows.model.AceWindowsBrakeTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData
import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagData
import kurou.kodriver.domain.acewindows.model.AceWindowsFuelData
import kurou.kodriver.domain.acewindows.model.AceWindowsMyBestLapData
import kurou.kodriver.domain.acewindows.model.AceWindowsOverallPositionData
import kurou.kodriver.domain.acewindows.model.AceWindowsRemainingFuelLapsData
import kurou.kodriver.domain.acewindows.model.AceWindowsStatusData
import kurou.kodriver.domain.acewindows.model.AceWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsVehicleApproachData
import kurou.kodriver.domain.acewindows.repository.AceWindowsBrakeTemperatureRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsCarGapRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFfbClippingRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFlagRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFuelRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsMyBestLapRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsOverallPositionRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsRemainingFuelLapsRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsStatusRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsTyreCarcassTemperatureRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsVehicleApproachRepository
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsEmptyReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsVehicleApproachReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.SaveAceWindowsRemainingFuelLapsEmptyReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.SaveAceWindowsRemainingFuelLapsReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.SaveAceWindowsRemainingFuelReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.SaveAceWindowsTyreTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.SaveAceWindowsVehicleApproachReadoutTextUseCase
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutSettingsResetter
import kurou.kodriver.domain.debug.repository.DebugStateCardOrderPreferencesRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutHotkeyRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutRequestRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutSetPreferencesRepository
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.serverconnection.repository.ServerIpPreferencesRepository
import kurou.kodriver.domain.serverconnection.repository.ServerVersionRepository
import kurou.kodriver.feature.lmuwindowsnarrator.fakeLmuWindowsNarratorModule
import kurou.kodriver.presentation.featureModules
import org.junit.AfterClass
import org.junit.BeforeClass
import org.junit.Test
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.test.check.checkKoinModules
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertSame

/**
 * Main.kt の composition root（desktopDataModule + 各 :core:*data モジュール + featureModules +
 * appVersion 定数）と同一のモジュール構成を、Koin の `checkKoinModules()` で実際に解決してみることで検証する。
 *
 * 登録漏れ・型不一致・依存解決不能な構成があっても、これまでは実際にその画面/機能を操作するまで
 * 実行時エラーとして顕在化しなかった（#1445）。このテストは Main.kt が束ねるモジュール一覧が変わった
 * ときに追随して更新すること。
 *
 * 以下の実体はダミー実装で置き換える（`AppTest` と同じ方針。理由は各項目のコメントを参照）。
 * - `:core:lmu-windows-rest-api-data` の `lmuWindowsRestApiDataModule` は実体をそのまま使う（HttpClient を生成するだけで通信しない）。
 * - `:core:lmu-windows-data` の `lmuWindowsDataModule` → `fakeLmuWindowsNarratorModule`（`AppTest` でも使用）。
 * - `:core:ace-windows-data` の `aceWindowsDataModule` → このファイル内のダミー実装。
 *   どちらも共有メモリ読み取り用の JNA（kernel32）バインディングが、コンストラクタのデフォルト引数
 *   評価時に `isWindows` 判定より先にネイティブライブラリのロードを試みるため、Windows 以外の環境
 *   （macOS/Linuxでのユニットテスト実行環境含む）では `UnsatisfiedLinkError` になる。
 * - `ServerIpPreferencesRepository`・`ServerVersionRepository` はダミー実装で補う。
 *   `feature:other-server-ip-detail`・`feature:server-connection` は Android から Desktop 版サーバーへ
 *   接続する画面用のモジュールで、`OtherListItems.nonAndroid.kt` が Desktop では一覧から隠しており
 *   実際には get() で解決されない。実体は Android 版の `AndroidDataModule` にのみ登録される
 *   （意図的な非対称）。featureModules はプラットフォーム間で共有されるため Koin モジュール自体は
 *   Desktop 構成にも含まれ、グラフ検証のためにここで補う。
 */
class DesktopKoinModuleGraphTest {
    companion object {
        private lateinit var tempDirectory: Path
        private val directory: String
            get() = tempDirectory.toString()

        @BeforeClass
        @JvmStatic
        fun setUpDirectory() {
            tempDirectory = Files.createTempDirectory("kodriver-module-graph-test")
        }

        @AfterClass
        @JvmStatic
        fun tearDownDirectory() {
            tempDirectory.toFile().deleteRecursively()
        }
    }

    @Test
    fun `自動読み上げ設定のresetterを全データモジュールから取得できる`() {
        val application =
            koinApplication {
                modules(
                    desktopDataModule(directory),
                    desktopAppUpdateDataModule,
                    telemetryLogDataModule(directory),
                    feedbackDataModule,
                    desktopLmuWindowsPreferencesDataModule(directory),
                    desktopAceWindowsPreferencesDataModule(directory),
                    iracingWindowsPreferencesDataModule(directory),
                    desktopAcrWindowsPreferencesDataModule(directory),
                    gt7Ps5DataModule,
                )
            }
        try {
            val resetters = application.koin.getAll<AutoReadoutSettingsResetter>()
            assertEquals(6, resetters.size)
            assertEquals(
                setOf(
                    "CoreAutoReadoutSettingsResetter",
                    "LmuWindowsAutoReadoutSettingsResetter",
                    "AceWindowsAutoReadoutSettingsResetter",
                    "AcrWindowsAutoReadoutSettingsResetter",
                    "IracingWindowsAutoReadoutSettingsResetter",
                    "Gt7Ps5AutoReadoutSettingsResetter",
                ),
                resetters.map { it::class.simpleName }.toSet(),
            )
            resetters.forEach { resetter ->
                assertSame(
                    resetter,
                    application.koin.getAll<AutoReadoutSettingsResetter>().single {
                        it::class == resetter::class
                    },
                )
            }
        } finally {
            application.close()
        }
    }

    @Test
    fun `手動読み上げ依頼RepositoryをDesktop構成からシングルトンとして解決できる`() {
        val application = koinApplication { modules(desktopDataModule(directory), telemetryLogDataModule(directory)) }
        try {
            val repository = application.koin.get<ManualReadoutRequestRepository>()
            assertSame(repository, application.koin.get<ManualReadoutRequestRepository>())
        } finally {
            application.close()
        }
    }

    @Test
    fun `ホットキーと永続化RepositoryをDesktop構成から解決できる`() {
        val application =
            koinApplication {
                modules(
                    desktopDataModule(directory),
                    desktopAppUpdateDataModule,
                    telemetryLogDataModule(directory),
                    feedbackDataModule,
                    desktopAceWindowsPreferencesDataModule(directory),
                    iracingWindowsPreferencesDataModule(directory),
                    desktopAcrWindowsPreferencesDataModule(directory),
                    windowsHotkeyDataModule,
                )
            }
        try {
            val manualHotkey = application.koin.get<ManualReadoutHotkeyRepository>()
            assertSame(manualHotkey, application.koin.get<ManualReadoutHotkeyRepository>())
        } finally {
            application.close()
        }
    }

    @Test
    fun `全シミュレーターのカード順序Repositoryを名前付きで解決できる`() {
        val application = koinApplication { modules(desktopDataModule(directory), telemetryLogDataModule(directory)) }
        try {
            Simulator.entries.forEach { simulator ->
                assertNotNull(application.koin.get<DebugStateCardOrderPreferencesRepository>(named(simulator.id)))
            }
        } finally {
            application.close()
        }
    }

    @Test
    fun `全シミュレーターの読み上げセットRepositoryを名前付きで解決できる`() {
        val application = koinApplication { modules(desktopDataModule(directory), telemetryLogDataModule(directory)) }
        try {
            Simulator.entries.forEach { simulator ->
                assertNotNull(application.koin.get<ManualReadoutSetPreferencesRepository>(named(simulator.id)))
            }
        } finally {
            application.close()
        }
    }

    @Test
    fun `ACE燃料残り周回数の文言Observeを名前付きで解決できる`() {
        val application =
            koinApplication {
                modules(
                    listOf(
                        desktopDataModule(directory),
                        desktopAppUpdateDataModule,
                        telemetryLogDataModule(directory),
                        feedbackDataModule,
                        desktopAceWindowsPreferencesDataModule(directory),
                        iracingWindowsPreferencesDataModule(directory),
                        desktopAcrWindowsPreferencesDataModule(directory),
                        desktopLmuWindowsPreferencesDataModule(directory),
                    ) + featureModules,
                )
            }
        try {
            assertNotNull(
                application.koin.get<ObserveAceWindowsRemainingFuelLapsReadoutTextUseCase>(
                    named(Simulator.AceWindows.id),
                ),
            )
            assertNotNull(
                application.koin.get<ObserveAceWindowsRemainingFuelLapsEmptyReadoutTextUseCase>(
                    named(Simulator.AceWindows.id),
                ),
            )
        } finally {
            application.close()
        }
    }

    @Test
    fun `ACE車両接近文言UseCaseをNarratorと詳細の両構成で解決できる`() {
        val application =
            koinApplication {
                modules(
                    listOf(
                        desktopDataModule(directory),
                        desktopAppUpdateDataModule,
                        telemetryLogDataModule(directory),
                        feedbackDataModule,
                        desktopAceWindowsPreferencesDataModule(directory),
                        iracingWindowsPreferencesDataModule(directory),
                        desktopAcrWindowsPreferencesDataModule(directory),
                        desktopLmuWindowsPreferencesDataModule(directory),
                    ) + featureModules,
                )
            }
        try {
            assertNotNull(application.koin.get<ObserveAceWindowsVehicleApproachReadoutTextUseCase>())
            assertNotNull(
                application.koin.get<ObserveAceWindowsVehicleApproachReadoutTextUseCase>(
                    named(Simulator.AceWindows.id),
                ),
            )
            assertNotNull(application.koin.get<SaveAceWindowsVehicleApproachReadoutTextUseCase>())
        } finally {
            application.close()
        }
    }

    @Test
    fun `ACEタイヤ過熱文言UseCaseをNarratorと詳細の両構成で解決できる`() {
        val application =
            koinApplication {
                modules(
                    listOf(
                        desktopDataModule(directory),
                        desktopAppUpdateDataModule,
                        telemetryLogDataModule(directory),
                        feedbackDataModule,
                        desktopAceWindowsPreferencesDataModule(directory),
                        iracingWindowsPreferencesDataModule(directory),
                        desktopAcrWindowsPreferencesDataModule(directory),
                        desktopLmuWindowsPreferencesDataModule(directory),
                    ) + featureModules,
                )
            }
        try {
            assertNotNull(application.koin.get<ObserveAceWindowsTyreTemperatureOverheatReadoutTextUseCase>())
            assertNotNull(application.koin.get<SaveAceWindowsTyreTemperatureOverheatReadoutTextUseCase>())
            assertNotNull(
                application.koin.get<ObserveAceWindowsTyreTemperatureOverheatReadoutTextUseCase>(
                    named(Simulator.AceWindows.id),
                ),
            )
        } finally {
            application.close()
        }
    }

    @Test
    fun `ACE燃料残量文言UseCaseをNarratorと詳細の両構成で解決できる`() {
        val application =
            koinApplication {
                modules(
                    listOf(
                        desktopDataModule(directory),
                        desktopAppUpdateDataModule,
                        telemetryLogDataModule(directory),
                        feedbackDataModule,
                        desktopAceWindowsPreferencesDataModule(directory),
                        iracingWindowsPreferencesDataModule(directory),
                        desktopAcrWindowsPreferencesDataModule(directory),
                        desktopLmuWindowsPreferencesDataModule(directory),
                    ) + featureModules,
                )
            }
        try {
            assertNotNull(application.koin.get<ObserveAceWindowsRemainingFuelReadoutTextUseCase>())
            assertNotNull(application.koin.get<SaveAceWindowsRemainingFuelReadoutTextUseCase>())
            assertNotNull(
                application.koin.get<ObserveAceWindowsRemainingFuelReadoutTextUseCase>(
                    named(Simulator.AceWindows.id),
                ),
            )
        } finally {
            application.close()
        }
    }

    @Test
    fun `ACE燃料残り周回数の通常と燃料なし文言の保存UseCaseを解決できる`() {
        val application =
            koinApplication {
                modules(
                    listOf(
                        desktopDataModule(directory),
                        desktopAppUpdateDataModule,
                        telemetryLogDataModule(directory),
                        feedbackDataModule,
                        desktopAceWindowsPreferencesDataModule(directory),
                        iracingWindowsPreferencesDataModule(directory),
                        desktopAcrWindowsPreferencesDataModule(directory),
                        desktopLmuWindowsPreferencesDataModule(directory),
                    ) + featureModules,
                )
            }
        try {
            assertNotNull(application.koin.get<SaveAceWindowsRemainingFuelLapsReadoutTextUseCase>())
            assertNotNull(application.koin.get<SaveAceWindowsRemainingFuelLapsEmptyReadoutTextUseCase>())
        } finally {
            application.close()
        }
    }

    @Suppress("DEPRECATION") // verify() はコンストラクタ DSL の静的検証で、ラムダ DSL の定義を解決検証できないため移行しない
    @Test
    fun `Desktop構成のKoinモジュールグラフが解決可能である`() {
        checkKoinModules(
            listOf(
                desktopDataModule(directory),
                desktopAppUpdateDataModule,
                telemetryLogDataModule(directory),
                feedbackDataModule,
                desktopAceWindowsPreferencesDataModule(directory),
                iracingWindowsPreferencesDataModule(directory),
                desktopAcrWindowsPreferencesDataModule(directory),
                desktopLmuWindowsPreferencesDataModule(directory),
                gt7Ps5DataModule,
                deviceVolumeDataModule,
                serverDiscoveryDataModule,
                speechRecognitionDataModule,
                textToSpeechDataModule,
                windowsStartupDataModule,
                lmuWindowsRestApiDataModule,
                acrWindowsDataModule,
                iracingWindowsDataModule,
            ) +
                featureModules +
                listOf(
                    fakeLmuWindowsNarratorModule,
                    // Source は生成時にネイティブ API を呼ばないため実際のホットキーバインドを検証する。
                    windowsHotkeyDataModule,
                    module {
                        single(named("appVersion")) { "test" }
                        single<ServerIpPreferencesRepository> {
                            object : ServerIpPreferencesRepository {
                                override fun serverIp() = flowOf<String?>(null)

                                override suspend fun saveServerIp(ip: String) = Unit
                            }
                        }
                        single<ServerVersionRepository> {
                            object : ServerVersionRepository {
                                override suspend fun fetchVersion(ip: String) = Result.success("test")
                            }
                        }
                        single<AceWindowsFuelRepository> {
                            object : AceWindowsFuelRepository {
                                override fun fuelStream() = emptyFlow<AceWindowsFuelData>()

                                override suspend fun isConnected() = false
                            }
                        }
                        single<AceWindowsFlagRepository> {
                            object : AceWindowsFlagRepository {
                                override fun flagStream() = emptyFlow<AceWindowsFlagData>()
                            }
                        }
                        single<AceWindowsStatusRepository> {
                            object : AceWindowsStatusRepository {
                                override fun statusStream() = emptyFlow<AceWindowsStatusData>()
                            }
                        }
                        single<AceWindowsMyBestLapRepository> {
                            object : AceWindowsMyBestLapRepository {
                                override fun myBestLapStream() = emptyFlow<AceWindowsMyBestLapData>()
                            }
                        }
                        single<AceWindowsFfbClippingRepository> {
                            object : AceWindowsFfbClippingRepository {
                                override fun ffbClippingStream() = emptyFlow<AceWindowsFfbClippingData>()
                            }
                        }
                        single<AceWindowsCarGapRepository> {
                            object : AceWindowsCarGapRepository {
                                override fun carGapStream() = emptyFlow<AceWindowsCarGapData>()
                            }
                        }
                        single<AceWindowsOverallPositionRepository> {
                            object : AceWindowsOverallPositionRepository {
                                override fun overallPositionStream() = emptyFlow<AceWindowsOverallPositionData>()
                            }
                        }
                        single<AceWindowsRemainingFuelLapsRepository> {
                            object : AceWindowsRemainingFuelLapsRepository {
                                override fun remainingFuelLapsStream() = emptyFlow<AceWindowsRemainingFuelLapsData>()
                            }
                        }
                        single<AceWindowsBrakeTemperatureRepository> {
                            object : AceWindowsBrakeTemperatureRepository {
                                override fun brakeTemperatureStream() = emptyFlow<AceWindowsBrakeTemperatureData>()
                            }
                        }
                        single<AceWindowsTyreCarcassTemperatureRepository> {
                            object : AceWindowsTyreCarcassTemperatureRepository {
                                override fun tyreCarcassTemperatureStream() =
                                    emptyFlow<AceWindowsTyreCarcassTemperatureData>()
                            }
                        }
                        single<AceWindowsVehicleApproachRepository> {
                            object : AceWindowsVehicleApproachRepository {
                                override fun vehicleApproachStream() = emptyFlow<AceWindowsVehicleApproachData>()
                            }
                        }
                    },
                ),
        ) {
            // 開始音ダイアログ・手動読み上げ一覧/詳細のシミュレーター ID。
            // 詳細の setId にも同じ String を注入し、存在しないセットとして解決する。
            withInstance(Simulator.LmuWindows.id)
        }
    }
}
