package kurou.kodriver.domain.manualreadout.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutStartSoundEnabledPreferencesRepository

public class ObserveManualReadoutStartSoundEnabledUseCase(
    private val repository: ManualReadoutStartSoundEnabledPreferencesRepository,
) {
    public operator fun invoke(): Flow<Boolean> = repository.observeManualReadoutStartSoundEnabled()
}
