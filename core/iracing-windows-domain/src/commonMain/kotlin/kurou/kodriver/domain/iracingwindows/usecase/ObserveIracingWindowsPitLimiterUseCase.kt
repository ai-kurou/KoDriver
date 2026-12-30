package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsPitLimiterData
import kurou.kodriver.domain.iracingwindows.model.isPitLimiterActive
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository

/** 状態から、ピットリミッターの入れ忘れの判定に使う値を流す UseCase。値はすべて同じフレームのもの。 */
public class ObserveIracingWindowsPitLimiterUseCase(
    private val statusRepository: IracingWindowsStatusRepository,
) {
    public operator fun invoke(): Flow<IracingWindowsPitLimiterData> =
        statusRepository.statusStream().map { status ->
            IracingWindowsPitLimiterData(
                isOnTrack = status.isOnTrack,
                onPitRoad = status.onPitRoad,
                isLimiterActive = status.isPitLimiterActive,
                speedMetersPerSecond = status.speedMetersPerSecond,
            )
        }
}
