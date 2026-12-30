package kurou.kodriver.domain.iracingwindows.model

/** ピットリミッターの入れ忘れの判定に使う値。 */
public data class IracingWindowsPitLimiterData(
    /** 変数 `IsOnTrack`。 */
    val isOnTrack: Boolean,
    /** 変数 `OnPitRoad`。 */
    val onPitRoad: Boolean,
    /** `EngineWarnings` の `pitSpeedLimiter` ビットが立っているか。 */
    val isLimiterActive: Boolean,
    /** 変数 `Speed`（m/s）。 */
    val speedMetersPerSecond: Float,
)
