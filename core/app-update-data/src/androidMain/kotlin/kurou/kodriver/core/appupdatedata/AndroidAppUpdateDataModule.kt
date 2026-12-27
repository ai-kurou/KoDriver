package kurou.kodriver.core.appupdatedata

import android.content.Context
import kurou.kodriver.domain.repository.AppInstaller
import kurou.kodriver.domain.repository.AppUpdateDownloader
import kurou.kodriver.domain.repository.AppUpdateRepository
import org.koin.core.module.Module
import org.koin.dsl.module
import java.nio.file.Files

/** Android 版のアプリ更新（確認・ダウンロード・インストール）の Repository バインドを行う Koin モジュール。 */
public fun androidAppUpdateDataModule(context: Context): Module =
    module {
        // GitHub リリースの確認
        single<AppUpdateRepository> { GitHubAppReleaseRepository(installerExtension = ".apk") }
        // アプリ更新の APK のダウンロード・ハッシュ検証（アプリ専用のキャッシュ領域に保存する）。
        // 取り残しはアプリ起動時に cleanupStaleAppUpdateFiles で削除する。
        single<AppUpdateDownloader> {
            HttpAppUpdateDownloader(
                installerFileName = "KoDriver-update.apk",
                directory = {
                    Files
                        .createTempDirectory(
                            context.cacheDir.toPath(),
                            APP_UPDATE_DIRECTORY_PREFIX,
                        ).toFile()
                },
            )
        }
        // アプリ内更新の APK を PackageInstaller でインストールする（登録するとその他タブの更新ボタンが有効になる）。
        single<AppInstaller> { PackageInstallerAppInstaller(context) }
    }
