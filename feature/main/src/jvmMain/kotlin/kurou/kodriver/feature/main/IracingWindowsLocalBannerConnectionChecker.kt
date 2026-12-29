package kurou.kodriver.feature.main

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kurou.kodriver.domain.iracingwindows.usecase.CheckIracingWindowsConnectionUseCase
import kurou.kodriver.domain.model.CONNECTION_CHECK_INTERVAL_MS_DEFAULT

/**
 * IracingWindowsBanner の接続状態を監視する実装。
 */
internal class IracingWindowsLocalBannerConnectionChecker(
    private val checkIracingWindowsConnection: CheckIracingWindowsConnectionUseCase,
) : IracingWindowsBannerConnectionChecker {
    override fun statusFlow(): Flow<ConnectionBannerVmStatus> =
        flow {
            while (true) {
                val isConnected =
                    try {
                        checkIracingWindowsConnection()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        false
                    }
                emit(if (isConnected) ConnectionBannerVmStatus.CONNECTED else ConnectionBannerVmStatus.DISCONNECTED)
                delay(CONNECTION_CHECK_INTERVAL_MS_DEFAULT)
            }
        }
}
