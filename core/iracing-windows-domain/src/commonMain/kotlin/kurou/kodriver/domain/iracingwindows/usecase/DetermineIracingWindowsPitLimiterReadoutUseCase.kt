package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.model.IracingWindowsPitLimiterData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsPitLimiterState

private const val MOVING_SPEED_METERS_PER_SECOND = 1.0f
private const val STOPPED_SPEED_METERS_PER_SECOND = 0.1f

/** ピットロードをリミッターなしで走っていることを知らせるかを判定する UseCase。 */
public class DetermineIracingWindowsPitLimiterReadoutUseCase {
    /**
     * ピットロードを 1m/s 以上で走っていてリミッターが入っていない判定が2回続いたら、1回だけ知らせる。
     * 状態と速度は別々に届き、片方だけ新しい組み合わせになり得るため、1回では知らせない。
     * 走行中に一度でもリミッターが入れば、その後切っても知らせない（出口の手前で切る場合のため）。
     * ピットロード外・コース外・停車（0.1m/s 以下）で状態を戻すため、ピット作業後の発進は改めて判定する。
     */
    public fun determinePitLimiter(
        state: IracingWindowsPitLimiterState,
        data: IracingWindowsPitLimiterData,
    ): IracingWindowsPitLimiterReadoutDecision {
        val isReset =
            !data.isOnTrack || !data.onPitRoad || data.speedMetersPerSecond <= STOPPED_SPEED_METERS_PER_SECOND
        if (isReset) return IracingWindowsPitLimiterReadoutDecision(IracingWindowsPitLimiterState())
        if (data.speedMetersPerSecond < MOVING_SPEED_METERS_PER_SECOND) {
            return IracingWindowsPitLimiterReadoutDecision(state)
        }
        if (state.isHandled || data.isLimiterActive) {
            return IracingWindowsPitLimiterReadoutDecision(IracingWindowsPitLimiterState(isHandled = true))
        }
        return IracingWindowsPitLimiterReadoutDecision(
            state = IracingWindowsPitLimiterState(isHandled = state.isPending, isPending = true),
            shouldAnnounce = state.isPending,
        )
    }
}

/** 判定結果。[state] は次回の判定に渡す。 */
public data class IracingWindowsPitLimiterReadoutDecision(
    val state: IracingWindowsPitLimiterState,
    val shouldAnnounce: Boolean = false,
)
