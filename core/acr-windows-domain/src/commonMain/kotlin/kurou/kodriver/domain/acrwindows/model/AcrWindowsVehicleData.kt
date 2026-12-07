package kurou.kodriver.domain.acrwindows.model

import kotlinx.serialization.Serializable

/**
 * ACR の Physics 共有メモリから読み取る車両の状態。
 *
 * メニュー・ポーズ・ステージ終了画面・リプレイでは Physics が全 0 になるため、その間は [isActive] が false になり、
 * 他の値はすべて 0 になる。
 *
 * [gear] は -1 がリバース、0 がニュートラル、1 以上が前進ギア。
 */
@Serializable
public data class AcrWindowsVehicleData(
    val isActive: Boolean,
    val speedKmh: Float,
    val engineRpm: Int,
    val gear: Int,
)
