package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsMyBestLapSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsMyBestLapState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.MyBestLapState
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled
import kurou.kodriver.domain.usecase.determineMyBestLapState
import kotlin.math.roundToInt

private const val MILLIS_PER_SECOND = 1000

public data class IracingWindowsMyBestLapReadoutDecision(
    val state: IracingWindowsMyBestLapState,
    val events: List<IracingWindowsMyBestLapSpeechEvent>,
)

/**
 * iRacing の自己ベストラップ更新から、今回読み上げるべき音声イベントを決定する UseCase。
 *
 * [IracingWindowsTelemetryData.bestLapTimeSeconds] をミリ秒に変換し、[determineMyBestLapState] で更新を判定する。
 */
public class DetermineIracingWindowsMyBestLapReadoutUseCase {
    public fun determineMyBestLap(
        state: IracingWindowsMyBestLapState,
        telemetry: IracingWindowsTelemetryData,
        enabledStates: Map<ReadoutItemKey, Boolean>,
    ): IracingWindowsMyBestLapReadoutDecision {
        val current = (telemetry.bestLapTimeSeconds * MILLIS_PER_SECOND).roundToInt()
        val decision =
            determineMyBestLapState(
                state =
                    MyBestLapState(
                        previousBestLapTimeMs = state.previousBestLapTimeMs?.toLong(),
                        personalBestMs = state.personalBestMs.takeIf { it != Int.MAX_VALUE }?.toLong(),
                        previousLapCount = state.previousLap,
                    ),
                // Int の上限値は未記録を表すため、更新の対象にしない。
                currentBestLapTimeMs = current.takeIf { it != Int.MAX_VALUE }?.toLong() ?: 0L,
                currentLapCount = telemetry.lap,
            )
        val next =
            state.copy(
                personalBestMs = decision.state.personalBestMs?.toInt() ?: Int.MAX_VALUE,
                previousBestLapTimeMs = current,
                previousLap = telemetry.lap,
            )
        val enabled =
            enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.MyBestLap.Root) &&
                enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.MyBestLap.DetailEnabled)
        val events =
            if (decision.improved && enabled) listOf(IracingWindowsMyBestLapSpeechEvent(current)) else emptyList()
        return IracingWindowsMyBestLapReadoutDecision(next, events)
    }
}
