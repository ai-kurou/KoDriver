package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository

/**
 * 状態の `CarLeftRight`・`IsOnTrack`・`SessionState` を流す。
 * 継続時間の判定には同じ値でも定期的な通知が必要なため、`distinctUntilChanged` はかけない。
 */
public class ObserveIracingWindowsVehicleApproachUseCase(
    private val repository: IracingWindowsStatusRepository,
) {
    public operator fun invoke(): Flow<IracingWindowsVehicleApproachData> =
        repository.statusStream().map {
            IracingWindowsVehicleApproachData(it.carLeftRight, it.isOnTrack, it.sessionState)
        }
}
