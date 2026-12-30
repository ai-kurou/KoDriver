package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsPitLimiterSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsPitLimiterData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsPitLimiterState
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

private const val MOVING_SPEED_METERS_PER_SECOND = 1.0f
private const val STOPPED_SPEED_METERS_PER_SECOND = 0.1f

/** ピットロードをリミッターなしで走っていることを知らせるかを判定する UseCase。 */
public class DetermineIracingWindowsPitLimiterReadoutUseCase {
    /**
     * ピットロードを 1m/s 以上で走っていてリミッターが入っていなければ、1回だけ知らせる。
     * 走行中に一度でもリミッターが入れば、その後切っても知らせない（出口の手前で切る場合のため）。
     * ピットロード外・コース外・停車（0.1m/s 以下）で状態を戻すため、ピット作業後の発進は改めて判定する。
     * 項目が無効な間も状態は進め、再有効化だけでは知らせない。
     */
    public fun determinePitLimiter(
        state: IracingWindowsPitLimiterState,
        data: IracingWindowsPitLimiterData,
        enabledStates: Map<ReadoutItemKey, Boolean>,
    ): IracingWindowsPitLimiterReadoutDecision {
        val isReset =
            !data.isOnTrack || !data.onPitRoad || data.speedMetersPerSecond <= STOPPED_SPEED_METERS_PER_SECOND
        if (isReset) return IracingWindowsPitLimiterReadoutDecision(IracingWindowsPitLimiterState())
        if (data.speedMetersPerSecond < MOVING_SPEED_METERS_PER_SECOND) {
            return IracingWindowsPitLimiterReadoutDecision(state)
        }
        val shouldAnnounce =
            !state.isHandled && !data.isLimiterActive &&
                enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.PitLimiter.Root) &&
                enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.PitLimiter.DetailEnabled)
        return IracingWindowsPitLimiterReadoutDecision(
            state = IracingWindowsPitLimiterState(isHandled = true),
            events = if (shouldAnnounce) listOf(IracingWindowsPitLimiterSpeechEvent()) else emptyList(),
        )
    }
}

/** 判定結果。[state] は次回の判定に渡す。 */
public data class IracingWindowsPitLimiterReadoutDecision(
    val state: IracingWindowsPitLimiterState,
    val events: List<IracingWindowsPitLimiterSpeechEvent> = emptyList(),
)
