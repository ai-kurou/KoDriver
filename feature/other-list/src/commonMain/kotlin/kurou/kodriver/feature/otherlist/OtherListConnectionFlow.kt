package kurou.kodriver.feature.otherlist

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5UdpPortUseCase
import kurou.kodriver.domain.model.SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT
import kurou.kodriver.domain.serverconnection.usecase.ObserveConsoleAddressUseCase
import kurou.kodriver.domain.serverconnection.usecase.ObserveServerIpUseCase
import kurou.kodriver.domain.usecase.ObserveSharedMemoryPollingIntervalUseCase

/** 接続情報の観測と表示状態を管理する。実行のライフサイクルは呼び出し元に従う。 */
internal class OtherListConnectionFlow(
    observeServerIp: ObserveServerIpUseCase?,
    observeConsoleAddress: ObserveConsoleAddressUseCase,
    observeGt7Ps5UdpPort: ObserveGt7Ps5UdpPortUseCase,
    observeSharedMemoryPollingInterval: ObserveSharedMemoryPollingIntervalUseCase?,
) {
    private val serverIpFlow =
        if (observeServerIp == null) {
            flowOf(null)
        } else {
            observeServerIp()
        }

    private val sharedMemoryPollingIntervalFlow =
        observeSharedMemoryPollingInterval?.invoke() ?: flowOf(SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT)

    public val uiState: Flow<OtherListConnectionUiState> =
        combine(
            serverIpFlow,
            observeConsoleAddress(),
            observeGt7Ps5UdpPort(),
            sharedMemoryPollingIntervalFlow,
        ) { serverIp, consoleAddress, consolePort, pollingIntervalMs ->
            OtherListConnectionUiState(serverIp, consoleAddress, consolePort, pollingIntervalMs)
        }
}
