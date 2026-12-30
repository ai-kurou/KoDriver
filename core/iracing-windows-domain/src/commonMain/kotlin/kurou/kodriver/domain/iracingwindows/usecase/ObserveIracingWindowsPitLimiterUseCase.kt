package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsPitLimiterData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsTelemetryRepository

private const val PIT_SPEED_LIMITER_BIT = 0x0010

/** 状態とテレメトリから、ピットリミッターの入れ忘れの判定に使う値を流す UseCase。 */
public class ObserveIracingWindowsPitLimiterUseCase(
    private val statusRepository: IracingWindowsStatusRepository,
    private val telemetryRepository: IracingWindowsTelemetryRepository,
) {
    public operator fun invoke(): Flow<IracingWindowsPitLimiterData> =
        combine(statusRepository.statusStream(), telemetryRepository.telemetryStream()) { status, telemetry ->
            IracingWindowsPitLimiterData(
                isOnTrack = status.isOnTrack,
                onPitRoad = status.onPitRoad,
                isLimiterActive = status.engineWarnings and PIT_SPEED_LIMITER_BIT != 0,
                speedMetersPerSecond = telemetry.speedMetersPerSecond,
            )
        }
}
