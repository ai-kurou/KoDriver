package kurou.kodriver.domain.serverconnection.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole
import kurou.kodriver.domain.serverconnection.repository.Ps5ConsoleDiscoveryRepository

public class DiscoverPs5ConsolesUseCase(
    private val repository: Ps5ConsoleDiscoveryRepository,
) {
    public operator fun invoke(): Flow<List<DiscoveredConsole>> = repository.discover()
}
