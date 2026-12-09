package kurou.kodriver.domain.usecase

import kurou.kodriver.domain.repository.AutoSwitchSimulatorEnabledPreferencesRepository

public class SaveAutoSwitchSimulatorEnabledUseCase(
    private val repository: AutoSwitchSimulatorEnabledPreferencesRepository,
) {
    public suspend operator fun invoke(enabled: Boolean) {
        repository.saveAutoSwitchSimulatorEnabled(enabled)
    }
}
