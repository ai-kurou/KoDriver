package kurou.kodriver.feature.main

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kurou.kodriver.domain.acrwindows.usecase.CheckAcrWindowsConnectionUseCase
import kurou.kodriver.domain.model.CONNECTION_CHECK_INTERVAL_MS_DEFAULT

/**
 * AcrWindowsBanner の接続状態を監視する実装。
 */
internal class AcrWindowsLocalBannerConnectionChecker(
    private val checkAcrWindowsConnection: CheckAcrWindowsConnectionUseCase,
) : AcrWindowsBannerConnectionChecker {
    override fun statusFlow(): Flow<ConnectionBannerVmStatus> =
        flow {
            while (true) {
                val isConnected =
                    try {
                        checkAcrWindowsConnection()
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
