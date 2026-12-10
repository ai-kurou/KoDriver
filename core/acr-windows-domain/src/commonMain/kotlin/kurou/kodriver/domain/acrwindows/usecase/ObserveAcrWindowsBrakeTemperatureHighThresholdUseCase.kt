package kurou.kodriver.domain.acrwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.model.Celsius

public class ObserveAcrWindowsBrakeTemperatureHighThresholdUseCase(
    private val repository: AcrWindowsBrakeTemperaturePreferencesRepository,
) {
    public operator fun invoke(): Flow<Celsius> = repository.observeHighThresholdCelsius()
}
