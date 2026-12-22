package kurou.kodriver.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kurou.kodriver.domain.model.DEVICE_VOLUME_WARNING_THRESHOLD_DEFAULT
import kurou.kodriver.domain.model.LowVolumeWarning
import kurou.kodriver.domain.model.SOUND_VOLUME_WARNING_THRESHOLD_DEFAULT

public class ObserveLowVolumeWarningUseCase(
    private val observeDeviceVolume: ObserveDeviceVolumeUseCase,
    private val observeSoundVolume: ObserveSoundVolumeUseCase,
    private val observeSilentOutputCause: ObserveSilentOutputCauseUseCase,
    private val observeEnabled: ObserveLowVolumeWarningEnabledUseCase,
) {
    public operator fun invoke(): Flow<LowVolumeWarning?> =
        combine(
            observeDeviceVolume(),
            observeSoundVolume(),
            observeSilentOutputCause(),
            observeEnabled(),
        ) { deviceVolume, soundVolume, silentCause, enabled ->
            if (!enabled) return@combine null
            if (silentCause != null) return@combine LowVolumeWarning.Silent(silentCause)
            val warningDeviceVolume = deviceVolume.takeIf { it < DEVICE_VOLUME_WARNING_THRESHOLD_DEFAULT }
            val warningSoundVolume = soundVolume.takeIf { it < SOUND_VOLUME_WARNING_THRESHOLD_DEFAULT }
            if (warningDeviceVolume == null && warningSoundVolume == null) {
                null
            } else {
                LowVolumeWarning.LowVolume(warningDeviceVolume, warningSoundVolume)
            }
        }
}
