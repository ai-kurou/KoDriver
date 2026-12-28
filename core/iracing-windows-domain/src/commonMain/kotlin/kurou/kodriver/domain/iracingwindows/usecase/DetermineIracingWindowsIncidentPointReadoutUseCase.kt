package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsIncidentPointSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentCountData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentPointState
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

public data class IracingWindowsIncidentPointReadoutDecision(
    val state: IracingWindowsIncidentPointState,
    val events: List<IracingWindowsIncidentPointSpeechEvent>,
)

/**
 * iRacing のインシデント数から、今回読み上げるべき音声イベントを決定する UseCase。
 *
 * チームの累計ポイントが前回より増えたときに読み上げる。初回の受信と、セッション切り替えなどで
 * 値が減った場合は読み上げない。無効中も状態は進め、再有効化だけでは読み上げない。
 */
public class DetermineIracingWindowsIncidentPointReadoutUseCase {
    public fun determineIncidentPoint(
        state: IracingWindowsIncidentPointState,
        incidentCount: IracingWindowsIncidentCountData,
        enabledStates: Map<ReadoutItemKey, Boolean>,
    ): IracingWindowsIncidentPointReadoutDecision {
        val points = incidentCount.teamIncidentCount
        val previous = state.previousPoints
        val enabled =
            enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.IncidentPoint.Root) &&
                enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.IncidentPoint.DetailEnabled)
        val events =
            if (previous != null && points > previous && enabled) {
                listOf(IracingWindowsIncidentPointSpeechEvent(points))
            } else {
                emptyList()
            }
        return IracingWindowsIncidentPointReadoutDecision(IracingWindowsIncidentPointState(points), events)
    }
}
