package kurou.kodriver.domain.lmuwindows.model

import kotlinx.serialization.Serializable
import kotlin.math.abs

/**
 * LMU の共有メモリから読み取った FFB の出力値（generic セグメントの FFBTorque）。
 * 符号は力の向きを表し、絶対値が 1.0 に達した状態が FFB のクリッピングを表す（実機で確認済み）。
 */
@Serializable
public data class LmuWindowsFfbClippingData(
    /** FFB の出力値（-1.0〜1.0 の符号付き、絶対値 1.0 がクリッピング）。 */
    val ffbTorque: Float,
) {
    /** FFB がクリッピングしている（出力値の絶対値が 1.0 以上）かどうか。非有限値は false。 */
    val isClipping: Boolean
        get() = ffbTorque.isFinite() && abs(ffbTorque) >= CLIPPING_THRESHOLD
}

/** クリッピングとみなす FFB 出力値の絶対値の下限。 */
private const val CLIPPING_THRESHOLD: Float = 1.0f
