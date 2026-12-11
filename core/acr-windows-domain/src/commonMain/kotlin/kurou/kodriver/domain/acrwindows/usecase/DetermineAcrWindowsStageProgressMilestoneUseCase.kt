package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.engine.AcrWindowsStageProgressMilestone
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled
import kotlin.math.floor

// 区切り位置のちょうど上でも取りこぼさないための許容値。
private const val FRACTION_EPSILON = 1e-4f

// 読み上げ済みの位置よりこの距離を超えて戻ったときだけ、ステージのやり直しとみなす。
private const val RESTART_MARGIN_METERS = 100f

/** ACR のステージ進捗から、コースを等分した位置の通過を読み上げるイベントを決定する UseCase。 */
public class DetermineAcrWindowsStageProgressMilestoneUseCase {
    /**
     * コースを [AcrWindowsNarratorReadoutSettings.stageProgressDivisions] 等分した位置（1/N〜(N-1)/N）を通過したときに1回ずつ読み上げる
     * （一覧の [AcrWindowsReadoutItemKey.RemainingDistance.Root] と詳細ペインの
     * [AcrWindowsReadoutItemKey.RemainingDistance.ProgressDetailEnabled] がともに有効なときだけ）。
     * 一度に複数の区切りを越えた場合は、最後の区切りだけを読み上げる。
     * 次のときは読み上げず、状態も変えない。
     * - ステージ長が 0（取得できない）、または走行距離がステージ長を超えている（ステージ長の誤り）
     * - 走行距離が負、または有限でない
     * 最初に受信した時点で既に通過済みの区切りは、読み上げ済みとして扱う（途中参加で読み上げ直さない）。
     * 走行距離が前回より減り、かつ読み上げ済みの位置より [RESTART_MARGIN_METERS] を超えて手前になった場合だけ、
     * ステージのやり直しとみなして読み上げ済みの位置を現在の区切りまで戻す。
     * 前回の走行距離はこの UseCase では更新しない（[DetermineAcrWindowsRemainingDistanceReadoutUseCase] が更新する）。
     */
    public fun determineStageProgress(
        state: AcrWindowsNarratorState,
        data: AcrWindowsStageProgressData,
        settings: AcrWindowsNarratorReadoutSettings,
    ): AcrWindowsNarratorReadoutDecision {
        val distance = data.distanceTraveledMeters
        val length = data.stageLengthMeters
        if (!isValid(distance, length)) {
            return AcrWindowsNarratorReadoutDecision(state, emptyList())
        }
        val divisions = settings.stageProgressDivisions
        val passed = floor(distance / length * divisions + FRACTION_EPSILON).toInt().coerceIn(0, divisions - 1)
        val passedFraction = passed.toFloat() / divisions
        val announced = state.announcedStageProgressFraction
        val previousDistance = state.previousDistanceTraveledMeters
        val restarted =
            previousDistance != null && distance < previousDistance &&
                distance / length < announced - RESTART_MARGIN_METERS / length
        val shouldAnnounce =
            previousDistance != null && !restarted && passed >= 1 && passedFraction > announced + FRACTION_EPSILON &&
                isEnabled(settings)
        val nextAnnounced =
            if (previousDistance == null ||
                restarted
            ) {
                passedFraction
            } else {
                maxOf(announced, passedFraction)
            }
        return AcrWindowsNarratorReadoutDecision(
            state = state.copy(announcedStageProgressFraction = nextAnnounced),
            events =
                if (shouldAnnounce) {
                    listOf(AcrWindowsStageProgressMilestone(passed, divisions))
                } else {
                    emptyList()
                },
        )
    }

    private fun isValid(
        distance: Float,
        length: Float,
    ): Boolean = distance.isFinite() && distance >= 0f && length > 0f && length - distance >= 0f

    private fun isEnabled(settings: AcrWindowsNarratorReadoutSettings): Boolean =
        settings.enabledStates.readoutEnabled(AcrWindowsReadoutItemKey.RemainingDistance.Root) &&
            settings.enabledStates.readoutEnabled(AcrWindowsReadoutItemKey.RemainingDistance.ProgressDetailEnabled)
}
