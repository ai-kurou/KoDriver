package kurou.kodriver.domain.iracingwindows.model

import kotlinx.serialization.Serializable

/**
 * iRacing のテレメトリ（最小限の変数）。共有メモリに変数がない場合は 0 になる。
 * ラップタイムは、iRacing が計測前に返す負の値をそのまま持つ。
 */
@Serializable
public data class IracingWindowsTelemetryData(
    /** 変数 `Speed`（m/s）。 */
    val speedMetersPerSecond: Float,
    /** 変数 `RPM`。 */
    val rpm: Float,
    /** 変数 `Gear`。-1 がリバース、0 がニュートラル、1 以上が前進ギア。 */
    val gear: Int,
    /** 変数 `Lap`。現在走行中の周回番号。 */
    val lap: Int,
    /** 変数 `LapCompleted`。完了した周回数。 */
    val lapCompleted: Int,
    /** 変数 `LapLastLapTime`（秒）。 */
    val lastLapTimeSeconds: Float,
    /** 変数 `LapBestLapTime`（秒）。 */
    val bestLapTimeSeconds: Float,
    /** 変数 `FuelLevel`（L）。 */
    val fuelLevelLiters: Float,
    /** 変数 `FuelLevelPct`（0〜1）。 */
    val fuelLevelPercent: Float,
    /**
     * 変数 `SteeringWheelPctTorque`。FFB の出力が最大に対して占める割合（0〜1、符号なし）。
     * 旧版のサーバーは配信しないため、受信側は 0 として扱う。
     */
    val steeringWheelPctTorque: Float = 0f,
)
