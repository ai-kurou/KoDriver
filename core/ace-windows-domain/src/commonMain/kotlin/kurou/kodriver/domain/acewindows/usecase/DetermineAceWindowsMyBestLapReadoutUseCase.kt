package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.AceWindowsBestLapTimeData
import kurou.kodriver.domain.engine.AceWindowsMyBestLap
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.MyBestLapState
import kurou.kodriver.domain.model.readoutEnabled
import kurou.kodriver.domain.usecase.determineMyBestLapState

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
        val decision =
            determineMyBestLapState(
                state =
                    MyBestLapState(
                        previousBestLapTimeMs = state.previousBestLapTimeMs?.toLong(),
                        personalBestMs = state.personalBestMs.takeIf { it != Int.MAX_VALUE }?.toLong(),
                        previousLapCount = state.previousLapCount,
                    ),
                // Int の上限値は未記録を表すため、更新の対象にしない。
                currentBestLapTimeMs = current.takeIf { it != Int.MAX_VALUE }?.toLong() ?: 0L,
                currentLapCount = currentLap,
            )
        val observedState =
            state.copy(
                personalBestMs = decision.state.personalBestMs?.toInt() ?: Int.MAX_VALUE,
                previousBestLapTimeMs = current,
                previousLapCount = currentLap,
            )
        if (!decision.improved) {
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
