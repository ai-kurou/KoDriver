package kurou.kodriver.domain.lmuwindows.model

import kotlinx.serialization.Serializable

/**
 * LMU の共有メモリから読み取った FFB 関連のトルク値。
 *
 * デバッグ表示用に生値のまま保持する（クリッピング判定は [LmuWindowsFfbClippingData] を参照）。
 */
@Serializable
public data class LmuWindowsFfbData(
    /** generic セグメントの FFBTorque（float、先頭 +68）。 */
    val ffbTorque: Float,
    /** プレイヤー車両の Telemetry の mSteeringShaftTorque（double、車両先頭 +452）。 */
    val steeringShaftTorque: Double,
) {
    /** FFBTorque の絶対値が 1.0 以上（クリッピング）かどうか。判定は [LmuWindowsFfbClippingData] に従う。 */
    val isClipping: Boolean
        get() = LmuWindowsFfbClippingData(ffbTorque).isClipping
}
