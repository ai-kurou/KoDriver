package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository

/** 状態の `EngineWarnings` から作ったエンジン警告の状態を、変化したときだけ流す。 */
public class ObserveIracingWindowsEngineWarningUseCase(
    private val repository: IracingWindowsStatusRepository,
) {
    public operator fun invoke(): Flow<IracingWindowsEngineWarningData> =
        repository
            .statusStream()
            .map { IracingWindowsEngineWarningData.fromEngineWarnings(it.engineWarnings) }
            .distinctUntilChanged()
}
