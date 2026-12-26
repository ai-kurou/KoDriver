package kurou.kodriver.core.appupdatedata

import kurou.kodriver.domain.repository.AppInstaller
import kurou.kodriver.domain.repository.AppUpdateDownloader
import kurou.kodriver.domain.repository.AppUpdateRepository
import org.koin.core.module.Module
import org.koin.dsl.module
import java.io.File

// jpackage 以外（IDE など）の起動では java.exe になり、再起動しても KoDriver は起動しないため対象にしない
private fun currentCommand(): String? =
    ProcessHandle
        .current()
        .info()
        .command()
        .orElse(null)
        ?.takeIf { File(it).name.equals("KoDriver.exe", ignoreCase = true) }

/** Desktop 版のアプリ更新（確認・ダウンロード・インストール）の Repository バインドを行う Koin モジュール。 */
public val desktopAppUpdateDataModule: Module =
    module {
        // アプリ更新確認（GitHub リリース API を叩くネットワーク実装）
        single<AppUpdateRepository> { GitHubAppReleaseRepository() }
        // アプリ更新のインストーラーのダウンロード・ハッシュ検証
        single<AppUpdateDownloader> { HttpAppUpdateDownloader() }
        // インストーラー起動後のアプリ終了依頼（Main.kt が購読して exitApplication する）
        single { AppExitRequester() }
        // MSI の起動と再起動（Windows のみ。他 OS では起動できないことを返す）
        single<AppInstaller> {
            WindowsAppInstaller(
                isWindows = System.getProperty("os.name").orEmpty().startsWith("Windows"),
                currentPid = ProcessHandle.current().pid(),
                appPath = System.getProperty("jpackage.app-path") ?: currentCommand(),
                exitRequester = get(),
            )
        }
    }
