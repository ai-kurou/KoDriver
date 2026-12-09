package kurou.kodriver.feature.othervolumedetail

import kurou.kodriver.domain.model.DEVICE_VOLUME_MIN
import kurou.kodriver.domain.model.LOW_VOLUME_WARNING_ENABLED_DEFAULT
import kurou.kodriver.domain.model.SOUND_VOLUME_DEFAULT

/**
 * OtherVolumeDetail 画面の表示状態。
 */
public data class OtherVolumeDetailUiState(
    val volume: Int = SOUND_VOLUME_DEFAULT,
    val deviceVolume: Int = DEVICE_VOLUME_MIN,
    val isPreviewing: Boolean = false,
    val lowVolumeWarningEnabled: Boolean = LOW_VOLUME_WARNING_ENABLED_DEFAULT,
)
