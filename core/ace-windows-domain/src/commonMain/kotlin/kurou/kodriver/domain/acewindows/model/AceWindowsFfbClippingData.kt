package kurou.kodriver.domain.acewindows.model

import kotlinx.serialization.Serializable

/**
 * Assetto Corsa EVO の Windows 共有メモリから読み取った FFB 強度。
 * 1.0 に達した状態が FFB のクリッピングを表す。
 */
@Serializable
public data class AceWindowsFfbClippingData(
    /** FFB 強度（0.0〜1.0、1.0 がクリッピング）。 */
    val ffbStrength: Float,
) {
    /** FFB がクリッピングしている（強度が 1.0 以上）かどうか。 */
    val isClipping: Boolean
        get() = ffbStrength >= CLIPPING_THRESHOLD

    public companion object {
        /** クリッピングとみなす FFB 強度の下限。 */
        public const val CLIPPING_THRESHOLD: Float = 1.0f
    }
}
