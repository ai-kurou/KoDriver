package kurou.kodriver.feature.main

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kurou.kodriver.domain.model.CONNECTION_CHECK_INTERVAL_MS_DEFAULT
import kurou.kodriver.domain.serverconnection.usecase.FetchServerVersionUseCase
import kurou.kodriver.domain.serverconnection.usecase.ObserveServerIpUseCase

/**
 * IracingWindowsBanner の接続状態をサーバーへの疎通で監視する実装。
 */
internal class IracingWindowsServerBannerConnectionChecker(
    private val fetchServerVersion: FetchServerVersionUseCase,
    private val observeServerIp: ObserveServerIpUseCase,
) : IracingWindowsBannerConnectionChecker {
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun statusFlow(): Flow<ConnectionBannerVmStatus> =
        observeServerIp()
            .flatMapLatest { ip ->
                if (ip == null) {
                    flowOf(ConnectionBannerVmStatus.IP_NOT_CONFIGURED)
                } else {
                    flow {
                        emit(ConnectionBannerVmStatus.UNCHECKED)
                        while (true) {
                            val result = fetchServerVersion(ip)
                            emit(
                                if (result.isSuccess) {
                                    ConnectionBannerVmStatus.CONNECTED
                                } else {
                                    ConnectionBannerVmStatus.DISCONNECTED
                                },
                            )
                            delay(CONNECTION_CHECK_INTERVAL_MS_DEFAULT)
                        }
                    }
                }
            }
}
