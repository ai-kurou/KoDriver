package kurou.kodriver.domain.manualreadout.usecase

import kurou.kodriver.domain.manualreadout.repository.ManualReadoutStartSoundEnabledPreferencesRepository

public class SaveManualReadoutStartSoundEnabledUseCase(
    private val repository: ManualReadoutStartSoundEnabledPreferencesRepository,
) {
    public suspend operator fun invoke(enabled: Boolean) {
        repository.saveManualReadoutStartSoundEnabled(enabled)
    }
}
