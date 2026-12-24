package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsMyBestLapSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsMyBestLapState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled
import kotlin.math.roundToInt

private const val MILLIS_PER_SECOND = 1000

public data class IracingWindowsMyBestLapReadoutDecision(
    val state: IracingWindowsMyBestLapState,
    val events: List<IracingWindowsMyBestLapSpeechEvent>,
)

/**
 * iRacing の自己ベストラップ更新から、今回読み上げるべき音声イベントを決定する UseCase。
 *
 * [IracingWindowsTelemetryData.bestLapTimeSeconds] の短縮を更新とみなす。初回の受信は読み上げず、
 * 前回値との比較と読み上げ済みベストの2段構えで二重読み上げを防ぐ。
 * 周回番号が戻った場合は新しいセッションとみなして状態を作り直す。
 */
public class DetermineIracingWindowsMyBestLapReadoutUseCase {
    public fun determineMyBestLap(
        state: IracingWindowsMyBestLapState,
        telemetry: IracingWindowsTelemetryData,
        enabledStates: Map<ReadoutItemKey, Boolean>,
    ): IracingWindowsMyBestLapReadoutDecision {
        val current = (telemetry.bestLapTimeSeconds * MILLIS_PER_SECOND).roundToInt()
        val previousLap = state.previousLap
        val session =
            if (previousLap != null && telemetry.lap < previousLap) IracingWindowsMyBestLapState() else state
        val next = session.copy(previousBestLapTimeMs = current, previousLap = telemetry.lap)
        val previous = session.previousBestLapTimeMs
        val improved =
            previous != null &&
                current > 0 &&
                (previous <= 0 || current < previous) &&
                current < session.personalBestMs
        val enabled =
            enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.MyBestLap.Root) &&
                enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.MyBestLap.DetailEnabled)
        return if (improved && enabled) {
            IracingWindowsMyBestLapReadoutDecision(
                next.copy(personalBestMs = current),
                listOf(IracingWindowsMyBestLapSpeechEvent(current)),
            )
        } else {
            IracingWindowsMyBestLapReadoutDecision(next, emptyList())
        }
    }
}
