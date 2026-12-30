package kurou.kodriver.domain.iracingwindows.model

/** ピットリミッターの入れ忘れの判定が、次の判定へ持ち越す状態。 */
public data class IracingWindowsPitLimiterState(
    /** ピットロードの今回の走行で、読み上げたかリミッターが入ったか。停車・ピットロード外で戻る。 */
    val isHandled: Boolean = false,
    /** 直前の判定でも、走行中でリミッターが入っていなかったか。 */
    val isPending: Boolean = false,
)
