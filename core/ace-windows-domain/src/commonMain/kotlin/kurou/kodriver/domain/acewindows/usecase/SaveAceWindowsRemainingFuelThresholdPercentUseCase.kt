package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.repository.AceWindowsRemainingFuelPreferencesRepository

public class SaveAceWindowsRemainingFuelThresholdPercentUseCase(
    private val repository: AceWindowsRemainingFuelPreferencesRepository,
) {
    public suspend operator fun invoke(percent: Int): Unit = repository.saveThresholdPercent(percent)
}
