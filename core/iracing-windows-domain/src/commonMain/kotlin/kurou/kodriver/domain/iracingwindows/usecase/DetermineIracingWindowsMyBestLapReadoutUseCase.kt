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
 * 読み上げの有無にかかわらず観測した最速値を記録し、0からの復帰や無効中の更新を後から読み上げないようにする。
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
        val personalBestMs = if (current > 0) minOf(session.personalBestMs, current) else session.personalBestMs
        val next =
            session.copy(previousBestLapTimeMs = current, personalBestMs = personalBestMs, previousLap = telemetry.lap)
        // 初回観測の値は、このアプリが更新を確認したものではないため読み上げない。
        val improved =
            session.previousBestLapTimeMs != null && current > 0 && current < session.personalBestMs
        val enabled =
            enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.MyBestLap.Root) &&
                enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.MyBestLap.DetailEnabled)
        val events =
            if (improved && enabled) listOf(IracingWindowsMyBestLapSpeechEvent(current)) else emptyList()
        return IracingWindowsMyBestLapReadoutDecision(next, events)
    }
}
