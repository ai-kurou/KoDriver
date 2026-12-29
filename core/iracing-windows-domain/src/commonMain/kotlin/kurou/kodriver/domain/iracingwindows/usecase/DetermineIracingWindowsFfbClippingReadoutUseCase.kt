package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsFfbClippingSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

/** iRacing の FFB クリッピングが発生した瞬間（非クリッピングからクリッピングへの変化）を判定する UseCase。 */
public class DetermineIracingWindowsFfbClippingReadoutUseCase {
    /** [wasClipping] は前回の判定結果。項目が無効な間も状態は進め、再有効化だけでは読まない。 */
    public fun determineFfbClipping(
        wasClipping: Boolean,
        telemetry: IracingWindowsTelemetryData,
        enabledStates: Map<ReadoutItemKey, Boolean>,
    ): IracingWindowsFfbClippingReadoutDecision {
        val isClipping = telemetry.steeringWheelPctTorque >= CLIPPING_THRESHOLD
        val shouldAnnounce =
            !wasClipping && isClipping &&
                enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.FfbClipping.Root) &&
                enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.FfbClipping.DetailEnabled)
        return IracingWindowsFfbClippingReadoutDecision(
            isClipping = isClipping,
            events = if (shouldAnnounce) listOf(IracingWindowsFfbClippingSpeechEvent()) else emptyList(),
        )
    }

    public companion object {
        /** クリッピングとみなす FFB 出力の割合の下限。 */
        public const val CLIPPING_THRESHOLD: Float = 1.0f
    }
}

/** FFB クリッピングの判定結果。[isClipping] は次回の判定に渡す。 */
public data class IracingWindowsFfbClippingReadoutDecision(
    val isClipping: Boolean,
    val events: List<IracingWindowsFfbClippingSpeechEvent>,
)
