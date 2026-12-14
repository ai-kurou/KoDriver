package kurou.kodriver.domain.usecase

import kurou.kodriver.domain.repository.AppInstaller

/** 検証済みのインストーラーを起動する。起動できた場合は true。 */
public class InstallAppUpdateUseCase(
    private val installer: AppInstaller,
) {
    public suspend operator fun invoke(filePath: String): Boolean = installer.install(filePath)
}
