package kurou.kodriver.domain.acrwindows.model

import kotlinx.serialization.Serializable

/**
 * ACR のステージの走行距離とステージ長。
 *
 * [stageLengthMeters] は一部のステージで誤った値（別ステージの長さ）が入ることがあるため、
 * 進捗率や残り距離に使う場合は呼び出し側で補正すること。
 * 取得できないときは 0 になる。
 */
@Serializable
public data class AcrWindowsStageProgressData(
    val distanceTraveledMeters: Float,
    val stageLengthMeters: Float,
)
