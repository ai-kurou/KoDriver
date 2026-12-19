package kurou.kodriver.feature.lmuwindowsdebugstatedetail

import kotlin.math.round

/** FFB トルクを小数3桁に整形し、非有限値は取得不能として `--` にする。 */
internal fun formatFfbTorque(value: Double): String =
    if (value.isFinite()) (round(value * 1000) / 1000).toString() else "--"
