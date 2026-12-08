package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.model.Celsius

public class SaveAcrWindowsBrakeTemperatureHighThresholdUseCase(
    private val repository: AcrWindowsBrakeTemperaturePreferencesRepository,
) {
    public suspend operator fun invoke(celsius: Celsius): Unit = repository.saveHighThresholdCelsius(celsius)
}
