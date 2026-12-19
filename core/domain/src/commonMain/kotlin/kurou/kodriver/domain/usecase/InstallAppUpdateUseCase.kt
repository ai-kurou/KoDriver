package kurou.kodriver.domain.usecase

import kurou.kodriver.domain.model.AppInstallFailure
import kurou.kodriver.domain.repository.AppInstaller

/** 検証済みのインストーラーを起動する。起動できた場合は true。 */
public class InstallAppUpdateUseCase(
    private val installer: AppInstaller,
) {
    public suspend operator fun invoke(filePath: String): Boolean = installer.install(filePath)

    /** ダウンロードの前に、インストーラーを起動する権限があるか。 */
    public suspend fun isPermitted(): Boolean = installer.isInstallPermitted()

    /** 未許可の権限を許可する画面を開く。 */
    public fun requestPermission(): Unit = installer.requestInstallPermission()

    /** インストーラーの起動後に OS 側のインストールが失敗するまで待つ。通知しない環境では null。 */
    public suspend fun awaitFailure(): AppInstallFailure? = installer.awaitInstallFailure()
}
