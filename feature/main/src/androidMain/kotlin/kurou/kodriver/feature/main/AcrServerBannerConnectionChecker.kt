package kurou.kodriver.feature.main

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * KoDriver サーバーは ACR の配信に未対応のため、常に未接続を通知する。
 */
internal class AcrServerBannerConnectionChecker : AcrBannerConnectionChecker {
    override fun statusFlow(): Flow<ConnectionBannerVmStatus> = flowOf(ConnectionBannerVmStatus.DISCONNECTED)
}
