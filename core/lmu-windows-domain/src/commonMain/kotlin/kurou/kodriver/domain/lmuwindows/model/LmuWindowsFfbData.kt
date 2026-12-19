package kurou.kodriver.domain.lmuwindows.model

import kotlinx.serialization.Serializable

/**
 * LMU の共有メモリから読み取った FFB 関連のトルク値。
 *
 * 単位・値の範囲は実機で未確認のため、生値のまま保持する（デバッグ表示用）。
 */
@Serializable
public data class LmuWindowsFfbData(
    /** generic セグメントの FFBTorque（float、先頭 +68）。 */
    val ffbTorque: Float,
    /** プレイヤー車両の Telemetry の mSteeringShaftTorque（double、車両先頭 +452）。 */
    val steeringShaftTorque: Double,
)
