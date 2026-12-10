package kurou.kodriver.domain.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.repository.SimulatorProcessRepository

/** シミュレーターのプロセスが起動したことを検出して流す。購読開始時点で既に起動中のものは流さない。 */
public class ObserveLaunchedSimulatorUseCase(
    private val repository: SimulatorProcessRepository,
) {
    public operator fun invoke(): Flow<Simulator> = repository.observeLaunchedSimulators()
}
