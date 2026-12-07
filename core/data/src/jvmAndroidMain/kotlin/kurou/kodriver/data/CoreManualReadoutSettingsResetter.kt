package kurou.kodriver.data

import kurou.kodriver.domain.manualreadout.repository.ManualReadoutPlayButtonLayoutEnabledPreferencesRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutSetPreferencesRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutSettingsResetter

internal class CoreManualReadoutSettingsResetter(
    private val manualReadoutSetPreferencesRepositories: List<ManualReadoutSetPreferencesRepository>,
    private val manualReadoutPlayButtonLayoutEnabledPreferencesRepository:
        ManualReadoutPlayButtonLayoutEnabledPreferencesRepository,
) : ManualReadoutSettingsResetter {
    override suspend fun resetToDefault() {
        manualReadoutSetPreferencesRepositories.forEach { it.resetToDefault() }
        manualReadoutPlayButtonLayoutEnabledPreferencesRepository.resetToDefault()
    }
}
