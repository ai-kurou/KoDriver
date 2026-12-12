package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.WheelIndex

/** 警告文言の `{wheel}` に読み上げる輪名。 */
internal fun WheelIndex.acrWindowsReadoutName(): String =
    when (this) {
        WheelIndex.FRONT_LEFT -> "フロントレフト"
        WheelIndex.FRONT_RIGHT -> "フロントライト"
        WheelIndex.REAR_LEFT -> "リアレフト"
        WheelIndex.REAR_RIGHT -> "リアライト"
    }
