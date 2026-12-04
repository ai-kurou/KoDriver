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
 * 前回値との比較（[AceWindowsNarratorState.previousBestLapTimeMs]）と読み上げ済みベスト
 * （[AceWindowsNarratorState.personalBestMs]）の2段構えで二重読み上げを防ぐ。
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
        val stateWithCurrentBestLap = sessionState.copy(previousBestLapTimeMs = current, previousLapCount = currentLap)
        val previous = sessionState.previousBestLapTimeMs
        if (previous == null) return AceWindowsNarratorReadoutDecision(stateWithCurrentBestLap, emptyList())
        if (current <= 0) return AceWindowsNarratorReadoutDecision(stateWithCurrentBestLap, emptyList())
        if (previous > 0 && current >= previous) {
            return AceWindowsNarratorReadoutDecision(stateWithCurrentBestLap, emptyList())
        }
        if (current >= sessionState.personalBestMs) {
            return AceWindowsNarratorReadoutDecision(stateWithCurrentBestLap, emptyList())
        }
        if (!settings.enabledStates.readoutEnabled(AceWindowsReadoutItemKey.MyBestLap.Root) ||
            !settings.enabledStates.readoutEnabled(AceWindowsReadoutItemKey.MyBestLap.DetailEnabled)
        ) {
            return AceWindowsNarratorReadoutDecision(stateWithCurrentBestLap, emptyList())
        }

        return AceWindowsNarratorReadoutDecision(
            state = stateWithCurrentBestLap.copy(personalBestMs = current),
            events = listOf(AceWindowsMyBestLap(lapTimeMs = current)),
        )
    }
}
