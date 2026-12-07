package kurou.kodriver.domain.acewindows.model

import kotlinx.serialization.Serializable
import kotlin.math.abs

/**
 * Assetto Corsa EVO の Windows 共有メモリから読み取った FFB 強度。
 * 符号は力の向きを表し、絶対値が 1.0 に達した状態が FFB のクリッピングを表す。
 */
@Serializable
public data class AceWindowsFfbClippingData(
    /** FFB 強度（-1.0〜1.0 の符号付き、絶対値 1.0 がクリッピング）。 */
    val ffbStrength: Float,
) {
    /** FFB がクリッピングしている（強度の絶対値が 1.0 以上）かどうか。 */
    val isClipping: Boolean
        get() = abs(ffbStrength) >= CLIPPING_THRESHOLD
}

/** クリッピングとみなす FFB 強度の絶対値の下限。 */
private const val CLIPPING_THRESHOLD: Float = 1.0f
