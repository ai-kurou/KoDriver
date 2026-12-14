package kurou.kodriver.data.release

import kurou.kodriver.domain.repository.AppInstaller

/** インストーラーの起動は未実装（後続の PR で `msiexec` の起動に置き換える）。常に起動できないことを返す。 */
internal class UnsupportedAppInstaller : AppInstaller {
    override suspend fun install(filePath: String): Boolean = false
}
