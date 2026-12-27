package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentCountData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository

/** 状態のインシデント数を、変化したときだけ流す。 */
public class ObserveIracingWindowsIncidentCountUseCase(
    private val repository: IracingWindowsStatusRepository,
) {
    public operator fun invoke(): Flow<IracingWindowsIncidentCountData> =
        repository
            .statusStream()
            .map {
                IracingWindowsIncidentCountData(
                    myIncidentCount = it.myIncidentCount,
                    driverIncidentCount = it.driverIncidentCount,
                    teamIncidentCount = it.teamIncidentCount,
                )
            }.distinctUntilChanged()
}
