package kurou.kodriver.domain.acrwindows.model

import kotlinx.serialization.Serializable
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.WheelIndex

/**
 * ACR の Physics 共有メモリから読み取る車両の状態。
 *
 * メニュー・ポーズ・ステージ終了画面・リプレイでは Physics が全 0 になるため、その間は [isActive] が false になり、
 * 数値は 0、ホイールごとの値は空になる。
 *
 * [gear] は -1 がリバース、0 がニュートラル、1 以上が前進ギア。
 */
@Serializable
public data class AcrWindowsVehicleData(
    val isActive: Boolean,
    val speedKmh: Float,
    val engineRpm: Int,
    val gear: Int,
    val brakeTemperatures: Map<WheelIndex, CelsiusReading>,
    val tyrePressures: Map<WheelIndex, PressureKpa>,
)
