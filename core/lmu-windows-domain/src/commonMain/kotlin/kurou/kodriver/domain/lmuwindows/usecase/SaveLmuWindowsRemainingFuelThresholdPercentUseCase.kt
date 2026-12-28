package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsRemainingFuelPreferencesRepository

public class SaveLmuWindowsRemainingFuelThresholdPercentUseCase(
    private val repository: LmuWindowsRemainingFuelPreferencesRepository,
) {
    public suspend operator fun invoke(percent: Int): Unit = repository.saveThresholdPercent(percent)
}
