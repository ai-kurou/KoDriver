package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsRemainingVirtualEnergyPreferencesRepository

public class SaveLmuWindowsRemainingVirtualEnergyThresholdPercentUseCase(
    private val repository: LmuWindowsRemainingVirtualEnergyPreferencesRepository,
) {
    public suspend operator fun invoke(percent: Int): Unit = repository.saveThresholdPercent(percent)
}
