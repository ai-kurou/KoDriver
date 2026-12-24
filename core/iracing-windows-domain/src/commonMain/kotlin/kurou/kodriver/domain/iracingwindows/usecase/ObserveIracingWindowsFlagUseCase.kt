package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository

/** 状態の `SessionFlags` から作ったフラッグ状態を、変化したときだけ流す。 */
public class ObserveIracingWindowsFlagUseCase(
    private val repository: IracingWindowsStatusRepository,
) {
    public operator fun invoke(): Flow<IracingWindowsFlagData> =
        repository
            .statusStream()
            .map { IracingWindowsFlagData.fromSessionFlags(it.sessionFlags) }
            .distinctUntilChanged()
}
