package kurou.kodriver.feature.main

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.serverconnection.usecase.FetchServerVersionUseCase
import kurou.kodriver.domain.serverconnection.usecase.ObserveServerIpUseCase

class AcrServerBannerConnectionCheckerTest : ServerBannerConnectionCheckerTestContract() {
    override fun createStatusFlow(
        fetchServerVersion: FetchServerVersionUseCase,
        observeServerIp: ObserveServerIpUseCase,
    ): Flow<ConnectionBannerVmStatus> =
        AcrServerBannerConnectionChecker(fetchServerVersion, observeServerIp).statusFlow()
}
