package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.engine.AcrWindowsRemainingDistance
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

/** ACR のステージ進捗から、今回読み上げるべき残り距離の音声イベントを決定する UseCase。 */
public class DetermineAcrWindowsRemainingDistanceReadoutUseCase {
    /**
     * 残り距離が設定値以下に入ったときに1回だけ読み上げる。
     * 次のときは読み上げず、状態も変えない。
     * - ステージ長が 0（取得できない）、または走行距離がステージ長を超えている（ステージ長の誤り）
     * - 走行距離が有限でない
     * 最初に受信した時点で既に設定値以下の場合は、読み上げ済みとして扱う（途中参加で読み上げ直さない）。
     * 走行距離が前回より減った場合はステージのやり直しとみなし、読み上げ済みを解除する。
     */
    public fun determineRemainingDistance(
        state: AcrWindowsNarratorState,
        data: AcrWindowsStageProgressData,
        settings: AcrWindowsNarratorReadoutSettings,
    ): AcrWindowsNarratorReadoutDecision {
        val distance = data.distanceTraveledMeters
        val remaining = data.stageLengthMeters - distance
        if (!distance.isFinite() || data.stageLengthMeters <= 0f || remaining < 0f) {
            return AcrWindowsNarratorReadoutDecision(state, emptyList())
        }
        val previousDistance = state.previousDistanceTraveledMeters
        val restarted = previousDistance != null && distance < previousDistance
        val wasAnnounced = state.remainingDistanceAnnounced && !restarted
        val nextAnnounced = remaining <= settings.remainingDistanceMeters
        val shouldAnnounce =
            previousDistance != null && !wasAnnounced && nextAnnounced &&
                settings.enabledStates.readoutEnabled(AcrWindowsReadoutItemKey.RemainingDistance.Root)
        return AcrWindowsNarratorReadoutDecision(
            state =
                state.copy(
                    remainingDistanceAnnounced = nextAnnounced,
                    previousDistanceTraveledMeters = distance,
                ),
            events =
                if (shouldAnnounce) {
                    listOf(
                        AcrWindowsRemainingDistance(settings.remainingDistanceMeters),
                    )
                } else {
                    emptyList()
                },
        )
    }
}
