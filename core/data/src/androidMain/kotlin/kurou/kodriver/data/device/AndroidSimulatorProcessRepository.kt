package kurou.kodriver.data.device

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.repository.SimulatorProcessRepository

/** Android では他アプリのプロセスを検出できないため、何も流さない。 */
internal class AndroidSimulatorProcessRepository : SimulatorProcessRepository {
    override fun observeLaunchedSimulators(): Flow<Simulator> = emptyFlow()
}
