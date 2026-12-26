package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsRemainingFuelSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsRemainingFuelState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled
import kotlin.math.roundToInt

private const val PERCENT_PER_RATIO = 100f

public data class IracingWindowsRemainingFuelReadoutDecision(
    val state: IracingWindowsRemainingFuelState,
    val events: List<IracingWindowsRemainingFuelSpeechEvent>,
)

/**
 * iRacing の燃料残量から、今回読み上げるべき音声イベントを決定する UseCase。
 *
 * 残量が閾値以下になった時点で1回だけ警告し、給油で閾値を上回ると再び警告できるようにする。
 * 無効中も状態は進め、再有効化だけでは読み上げない。
 * 0以下・100%超・非有限の値は、変数がない場合などのデータなしとして状態を変えない。
 */
public class DetermineIracingWindowsRemainingFuelReadoutUseCase {
    public fun determineRemainingFuel(
        state: IracingWindowsRemainingFuelState,
        telemetry: IracingWindowsTelemetryData,
        thresholdPercentage: Int,
        enabledStates: Map<ReadoutItemKey, Boolean>,
    ): IracingWindowsRemainingFuelReadoutDecision {
        val percent = telemetry.fuelLevelPercent * PERCENT_PER_RATIO
        if (!percent.isFinite() || percent <= 0f || percent > PERCENT_PER_RATIO) {
            return IracingWindowsRemainingFuelReadoutDecision(state, emptyList())
        }
        // %へ掛け戻すと丸め誤差で境界値（30%ちょうど等）が閾値を超えるため、割合同士で比較する。
        val isLow = telemetry.fuelLevelPercent <= thresholdPercentage / PERCENT_PER_RATIO
        val enabled =
            enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.RemainingFuel.Root) &&
                enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.RemainingFuel.DetailEnabled)
        val events =
            if (isLow && !state.warned && enabled) {
                listOf(IracingWindowsRemainingFuelSpeechEvent(percent.roundToInt()))
            } else {
                emptyList()
            }
        return IracingWindowsRemainingFuelReadoutDecision(IracingWindowsRemainingFuelState(warned = isLow), events)
    }
}
