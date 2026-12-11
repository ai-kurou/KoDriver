package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.engine.AcrWindowsRemainingDistance
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

// 設定距離の外へこの距離を超えて戻ったときだけ、ステージのやり直しとみなす（境界付近の揺らぎで読み直さない）。
private const val RESTART_MARGIN_METERS = 100f

/** ACR のステージ進捗から、今回読み上げるべき残り距離の音声イベントを決定する UseCase。 */
public class DetermineAcrWindowsRemainingDistanceReadoutUseCase {
    /**
     * 残り距離が設定値以下に入ったときに1回だけ読み上げる（一覧の [AcrWindowsReadoutItemKey.RemainingDistance.Root] と詳細ペインの
     * [AcrWindowsReadoutItemKey.RemainingDistance.DetailEnabled] がともに有効なときだけ）。
     * 次のときは読み上げず、状態も変えない。
     * - ステージ長が 0（取得できない）、または走行距離がステージ長を超えている（ステージ長の誤り）
     * - 走行距離が負、または有限でない
     * 最初に受信した時点で既に設定値以下の場合は、読み上げ済みとして扱う（途中参加で読み上げ直さない）。
     * 走行距離が前回より減り、かつ残り距離が設定値より [RESTART_MARGIN_METERS] 以上大きくなった場合だけ、
     * ステージのやり直しとみなして読み上げ済みを解除する。後退や走行距離の揺らぎ、ステージ長だけが更新された場合は解除しない。
     */
    public fun determineRemainingDistance(
        state: AcrWindowsNarratorState,
        data: AcrWindowsStageProgressData,
        settings: AcrWindowsNarratorReadoutSettings,
    ): AcrWindowsNarratorReadoutDecision {
        val distance = data.distanceTraveledMeters
        val remaining = data.stageLengthMeters - distance
        if (!distance.isFinite() || distance < 0f || data.stageLengthMeters <= 0f || remaining < 0f) {
            return AcrWindowsNarratorReadoutDecision(state, emptyList())
        }
        val previousDistance = state.previousDistanceTraveledMeters
        val restarted =
            previousDistance != null && distance < previousDistance &&
                remaining > settings.remainingDistanceMeters + RESTART_MARGIN_METERS
        val wasAnnounced = state.remainingDistanceAnnounced && !restarted
        val inRange = remaining <= settings.remainingDistanceMeters
        val nextAnnounced = wasAnnounced || inRange
        val shouldAnnounce =
            previousDistance != null && !wasAnnounced && inRange &&
                settings.enabledStates.readoutEnabled(AcrWindowsReadoutItemKey.RemainingDistance.Root) &&
                settings.enabledStates.readoutEnabled(AcrWindowsReadoutItemKey.RemainingDistance.DetailEnabled)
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
