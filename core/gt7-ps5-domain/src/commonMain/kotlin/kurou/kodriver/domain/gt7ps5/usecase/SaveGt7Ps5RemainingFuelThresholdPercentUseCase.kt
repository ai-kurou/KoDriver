package kurou.kodriver.domain.gt7ps5.usecase

import kurou.kodriver.domain.gt7ps5.repository.Gt7Ps5RemainingFuelPreferencesRepository

public class SaveGt7Ps5RemainingFuelThresholdPercentUseCase(
    private val repository: Gt7Ps5RemainingFuelPreferencesRepository,
) {
    public suspend operator fun invoke(percent: Int): Unit = repository.saveThresholdPercent(percent)
}
