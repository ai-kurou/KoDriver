package kurou.kodriver.feature.lmuwindowsdebugstatedetail

import kotlin.math.abs
import kotlin.math.round

/** FFB トルクを小数3桁に整形し、非有限値は取得不能として `--` にする。 */
internal fun formatFfbTorque(value: Double): String =
    if (value.isFinite()) (round(value * 1000) / 1000).toString() else "--"

/** FFBTorque を正規化値（-1〜1）とみなしたとき、絶対値が 1.0 以上ならクリッピングと判定する。非有限値は false。 */
internal fun isFfbNormalizedClipping(value: Float): Boolean = value.isFinite() && abs(value) >= 1.0f
