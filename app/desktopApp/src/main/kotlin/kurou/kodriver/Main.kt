package kurou.kodriver

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowDecoration
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import io.sentry.Sentry
import io.sentry.protocol.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kurou.kodriver.core.acewindowsdata.aceWindowsDataModule
import kurou.kodriver.core.acewindowsdata.desktopAceWindowsPreferencesDataModule
import kurou.kodriver.core.acrwindowsdata.acrWindowsDataModule
import kurou.kodriver.core.acrwindowsdata.desktopAcrWindowsPreferencesDataModule
import kurou.kodriver.core.appupdatedata.APP_UPDATE_FAILED_ARGUMENT
import kurou.kodriver.core.appupdatedata.AppExitRequester
import kurou.kodriver.core.appupdatedata.cleanupStaleAppUpdateFiles
import kurou.kodriver.core.appupdatedata.desktopAppUpdateDataModule
import kurou.kodriver.core.devicevolumedata.deviceVolumeDataModule
import kurou.kodriver.core.feedbackdata.feedbackDataModule
import kurou.kodriver.core.gt7ps5data.gt7Ps5DataModule
import kurou.kodriver.core.iracingwindowsdata.iracingWindowsDataModule
import kurou.kodriver.core.iracingwindowsdata.iracingWindowsPreferencesDataModule
import kurou.kodriver.core.lmuwindowsdata.desktopLmuWindowsPreferencesDataModule
import kurou.kodriver.core.lmuwindowsdata.lmuWindowsDataModule
import kurou.kodriver.core.lmuwindowsrestapidata.lmuWindowsRestApiDataModule
import kurou.kodriver.core.serverdiscoverydata.serverDiscoveryDataModule
import kurou.kodriver.core.speechrecognitiondata.speechRecognitionDataModule
import kurou.kodriver.core.telemetrylogdata.telemetryLogDataModule
import kurou.kodriver.core.texttospeechdata.textToSpeechDataModule
import kurou.kodriver.core.windowshotkeydata.windowsHotkeyDataModule
import kurou.kodriver.core.windowsstartupdata.windowsStartupDataModule
import kurou.kodriver.data.AnonymousUserId
import kurou.kodriver.data.desktopDataModule
import kurou.kodriver.data.registerReadoutItemKeys
import kurou.kodriver.generated.resources.Res
import kurou.kodriver.generated.resources.launcher
import kurou.kodriver.presentation.AppScreen
import kurou.kodriver.presentation.AppUpdateFailedDialog
import kurou.kodriver.presentation.DesktopSplashHost
import kurou.kodriver.presentation.featureModules
import kurou.kodriver.presentation.rememberMainWindowBounds
import kurou.kodriver.presentation.rememberMainWindowBoundsSaver
import org.jetbrains.compose.resources.painterResource
import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.core.qualifier.named
import org.koin.dsl.module
import java.awt.Dimension
import java.io.File

/** スプラッシュウィンドウの大きさ（16:9）。右側に置く正方形の背景写真が崩れない横長にする。 */
private val SPLASH_WINDOW_SIZE = DpSize(720.dp, 405.dp)
private val kodriverDirectory = "${System.getProperty("user.home")}/.kodriver"

private suspend fun startKoDriverServer(koin: Koin): KoDriverServer =
    withContext(Dispatchers.IO) {
        val server = createKoDriverServer(koin)
        server.startOrStop()
        Runtime.getRuntime().addShutdownHook(Thread { server.stop() })
        server
    }

private fun initSentry() {
    Sentry.init { options ->
        configureSentry(
            options,
            appPath = System.getProperty("jpackage.app-path"),
            appVersion = APP_VERSION,
            disableSentry = System.getenv("KODRIVER_DISABLE_SENTRY"),
        )
    }
}

/** 起動中の失敗は、Sentry を無効にしていても原因を追えるよう標準エラーにも出す。 */
private fun reportStartupError(throwable: Throwable) {
    System.err.println(throwable.stackTraceToString())
    Sentry.captureException(throwable)
}

/**
 * 多重起動するとサーバーのポート・ホットキー・読み上げが競合するため、2つ目以降は何もせず終了させる。
 * 起動を続ける場合は確保したロックを返し、続行できなければ `null` を返す。
 * 匿名IDの生成が並行して走らないよう、IDの取得より先にロックを確保する。
 */
private fun acquireSingleInstanceLock(): SingleInstanceLock? {
    val lock = SingleInstanceLock(File(kodriverDirectory))
    if (!acquireSingleInstance(lock::tryAcquire, Sentry::captureException)) return null
    Sentry.setUser(
        User().apply { id = AnonymousUserId.getOrCreate(kodriverDirectory) },
    )
    return lock
}

/** 保存先ディレクトリを必要とするデータ層モジュール。 */
private fun desktopPreferencesModules(directory: String) =
    listOf(
        desktopDataModule(directory),
        desktopAppUpdateDataModule,
        telemetryLogDataModule(directory),
        feedbackDataModule,
        desktopAceWindowsPreferencesDataModule(directory),
        desktopAcrWindowsPreferencesDataModule(directory),
        desktopLmuWindowsPreferencesDataModule(directory),
        iracingWindowsPreferencesDataModule(directory),
    )

/**
 * アプリ内更新でインストーラーを起動した後、終了依頼を受けてアプリを終了する（MSI に上書きされるのを待たせない）。
 */
@Composable
private fun ExitOnRequest(
    exitRequester: AppExitRequester,
    exit: () -> Unit,
) {
    LaunchedEffect(exitRequester) { exitRequester.requests.collect { exit() } }
}

/**
 * スプラッシュの後に開くメインウィンドウ。[updateFailed] なら、アプリ内更新の失敗を閉じるまで表示する。
 */
@Composable
private fun MainWindow(
    state: WindowState,
    updateFailed: Boolean,
    onCloseRequest: () -> Unit,
) {
    var showUpdateFailed by remember { mutableStateOf(updateFailed) }
    Window(
        onCloseRequest = onCloseRequest,
        title = "KoDriver",
        state = state,
        icon = painterResource(Res.drawable.launcher),
    ) {
        SideEffect { window.minimumSize = Dimension(600, 500) }
        AppScreen(
            overlayContent = {
                if (showUpdateFailed) AppUpdateFailedDialog(onDismiss = { showUpdateFailed = false })
            },
        )
    }
}

/**
 * アプリケーションを起動するエントリーポイント。[args] に [APP_UPDATE_FAILED_ARGUMENT] があれば、更新の失敗を知らせる。
 */
@OptIn(ExperimentalComposeUiApi::class)
public fun main(args: Array<String>) {
    registerReadoutItemKeys()
    initSentry()
    val singleInstanceLock = acquireSingleInstanceLock() ?: return
    // 二重起動した側が更新中のファイルを消さないよう、ロックの取得後に削除する
    cleanupStaleAppUpdateFiles()

    var koin: Koin? = null
    var server: KoDriverServer? = null
    try {
        application {
            val windowState = rememberWindowState(size = DpSize(1000.dp, 600.dp))
            var koinReady by remember { mutableStateOf(false) }
            var splashFinished by remember { mutableStateOf(false) }
            var boundsRestored by remember { mutableStateOf(false) }
            // Koin はウィンドウより後に初期化されるため、位置・サイズの復元と保存は準備完了後に始める。
            // スプラッシュの表示中に復元を済ませ、メインウィンドウは最初から保存した位置・サイズで開く。
            if (koinReady) {
                MainWindowBoundsPersistence(
                    windowState = windowState,
                    savedBounds = rememberMainWindowBounds(),
                    onBoundsChange = rememberMainWindowBoundsSaver(),
                    onRestored = { boundsRestored = true },
                )
            }
            if (koinReady) ExitOnRequest(requireNotNull(koin).get<AppExitRequester>()) { exitApplication() }
            if (splashFinished && boundsRestored) {
                MainWindow(
                    state = windowState,
                    updateFailed = APP_UPDATE_FAILED_ARGUMENT in args,
                    onCloseRequest = { exitApplication() },
                )
                // Narrator Overlay はデスクトップアプリのみの機能（Android版には存在しない）。メインウィンドウと同じ
                // application スコープ内で開くため、exitApplication() 時にこのウィンドウも一緒に閉じる。
                // 表示ON/OFFはその他タブの「オーバーレイ設定」で切り替えられる。
                NarratorOverlayWindowHost()
            } else {
                // 起動中は、枠なし・角丸のスプラッシュ専用ウィンドウだけを画面中央に表示する。
                // 角の外側と背景を透けさせるため、ウィンドウを透過にする（透過には枠なしが必須）。
                Window(
                    onCloseRequest = { exitApplication() },
                    title = "KoDriver",
                    state =
                        rememberWindowState(
                            size = SPLASH_WINDOW_SIZE,
                            position = WindowPosition.Aligned(Alignment.Center),
                        ),
                    icon = painterResource(Res.drawable.launcher),
                    decoration = WindowDecoration.Undecorated(),
                    transparent = true,
                    resizable = false,
                ) {
                    DesktopSplashHost(
                        appVersion = APP_VERSION,
                        initializeModules = {
                            withContext(Dispatchers.Default) {
                                koin =
                                    startKoin {
                                        // composition root: データ層モジュール（:core:*data）＋ 全 feature の Koin モジュール
                                        // （featureModules）＋ アプリバージョン定数（named("appVersion")。server-connection 等が
                                        // get で解決）を束ねる。
                                        modules(
                                            desktopPreferencesModules(kodriverDirectory) +
                                                listOf(
                                                    lmuWindowsDataModule,
                                                    lmuWindowsRestApiDataModule,
                                                    gt7Ps5DataModule,
                                                    aceWindowsDataModule,
                                                    acrWindowsDataModule,
                                                    iracingWindowsDataModule,
                                                    deviceVolumeDataModule,
                                                    serverDiscoveryDataModule,
                                                    speechRecognitionDataModule,
                                                    textToSpeechDataModule,
                                                    windowsStartupDataModule,
                                                    windowsHotkeyDataModule,
                                                ) +
                                                featureModules +
                                                listOf(module { single(named("appVersion")) { APP_VERSION } }),
                                        )
                                    }.koin
                                koinReady = true
                            }
                        },
                        startServer = {
                            server = startKoDriverServer(requireNotNull(koin))
                        },
                        onFinished = { splashFinished = true },
                        onServerStartError = { reportStartupError(it) },
                        onError = { throwable ->
                            reportStartupError(throwable)
                            exitApplication()
                        },
                    )
                }
            }
        }
    } finally {
        try {
            server?.stop()
        } finally {
            singleInstanceLock.release()
        }
    }
}
