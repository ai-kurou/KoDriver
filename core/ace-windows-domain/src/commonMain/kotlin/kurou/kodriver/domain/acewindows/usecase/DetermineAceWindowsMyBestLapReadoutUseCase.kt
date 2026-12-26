package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.AceWindowsBestLapTimeData
import kurou.kodriver.domain.engine.AceWindowsMyBestLap
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

/**
 * ACE の自己ベストラップ更新から、今回読み上げるべき音声イベントを決定する UseCase。
 *
 * 自己ベストラップ（[AceWindowsReadoutItemKey.MyBestLap.Root]）は [AceWindowsBestLapTimeData.bestLapTimeMs] の
 * 更新を [determineMyBestLap] で判定する。GT7（[DetermineGt7Ps5NarratorReadoutUseCase.determineMyBestLap]）と
 * 同じく、共有メモリのベストラップタイムは Int（milliseconds）でセッション内の値を都度返すため、
 * 観測した最速値（[AceWindowsNarratorState.personalBestMs]）より速い値だけを読み上げる。
 */
public class DetermineAceWindowsMyBestLapReadoutUseCase {
    /** 未受信または未計測の自己ベストラップは手動読み上げのデータなしとして扱う。 */
    public fun currentBestLapTimeMs(data: AceWindowsBestLapTimeData?): Int? = data?.bestLapTimeMs?.takeIf { it > 0 }

    public fun determineMyBestLap(
        state: AceWindowsNarratorState,
        data: AceWindowsBestLapTimeData,
        settings: AceWindowsNarratorReadoutSettings,
    ): AceWindowsNarratorReadoutDecision {
        val current = data.bestLapTimeMs
        val currentLap = data.currentLap
        val sessionState =
            if (state.previousLapCount != null && currentLap < state.previousLapCount) {
                state.copy(personalBestMs = Int.MAX_VALUE, previousBestLapTimeMs = null)
            } else {
                state
            }
        // 読み上げの有無にかかわらず観測した最速値を記録し、0からの復帰を更新と誤認しないようにする。
        val personalBestMs =
            if (current > 0) minOf(sessionState.personalBestMs, current) else sessionState.personalBestMs
        val observedState =
            sessionState.copy(
                personalBestMs = personalBestMs,
                previousBestLapTimeMs = current,
                previousLapCount = currentLap,
            )
        // 初回観測の値は、このアプリが更新を確認したものではないため読み上げない。
        if (sessionState.previousBestLapTimeMs == null) {
            return AceWindowsNarratorReadoutDecision(observedState, emptyList())
        }
        if (current <= 0 || current >= sessionState.personalBestMs) {
            return AceWindowsNarratorReadoutDecision(observedState, emptyList())
        }
        if (!settings.enabledStates.readoutEnabled(AceWindowsReadoutItemKey.MyBestLap.Root) ||
            !settings.enabledStates.readoutEnabled(AceWindowsReadoutItemKey.MyBestLap.DetailEnabled)
        ) {
            return AceWindowsNarratorReadoutDecision(observedState, emptyList())
        }

        return AceWindowsNarratorReadoutDecision(
            state = observedState,
            events = listOf(AceWindowsMyBestLap(lapTimeMs = current)),
        )
    }
}
