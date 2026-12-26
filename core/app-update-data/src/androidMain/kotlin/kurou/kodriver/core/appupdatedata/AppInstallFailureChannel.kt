package kurou.kodriver.core.appupdatedata

import kotlinx.coroutines.channels.Channel
import kurou.kodriver.domain.model.AppInstallFailure

/** [AppInstallResultReceiver] が受けたインストール失敗を、[PackageInstallerAppInstaller] の待機側へ渡す。 */
internal object AppInstallFailureChannel {
    val failures = Channel<AppInstallFailure>(Channel.CONFLATED)
}
