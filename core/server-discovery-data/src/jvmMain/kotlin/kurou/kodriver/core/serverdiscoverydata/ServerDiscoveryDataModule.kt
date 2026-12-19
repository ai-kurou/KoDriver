package kurou.kodriver.core.serverdiscoverydata

import kurou.kodriver.domain.serverconnection.repository.Ps5ConsoleDiscoveryRepository
import kurou.kodriver.domain.serverconnection.repository.ServerConnectivityRepository
import kurou.kodriver.domain.serverconnection.repository.WindowsServerDiscoveryRepository
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * LAN 内の KoDriver サーバーに関する Repository のバインドを行う Koin モジュール（:core:server-discovery-data）。
 *
 * 提供: ServerConnectivityRepository、WindowsServerDiscoveryRepository、Ps5ConsoleDiscoveryRepository。
 */
public val serverDiscoveryDataModule: Module =
    module {
        factory<ServerConnectivityRepository> { TcpServerConnectivityRepository() }
        factory<Ps5ConsoleDiscoveryRepository> { UdpPs5ConsoleDiscoveryRepository() }
        factory<WindowsServerDiscoveryRepository> { JmdnsWindowsServerDiscoveryRepository() }
    }
