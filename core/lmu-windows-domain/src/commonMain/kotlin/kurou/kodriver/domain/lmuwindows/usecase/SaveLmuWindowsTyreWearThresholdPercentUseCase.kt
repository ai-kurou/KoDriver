package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsTyreWearPreferencesRepository

public class SaveLmuWindowsTyreWearThresholdPercentUseCase(
    private val repository: LmuWindowsTyreWearPreferencesRepository,
) {
    public suspend operator fun invoke(percent: Int): Unit = repository.saveThresholdPercent(percent)
}
