package kurou.kodriver.domain.acrwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository

public class ObserveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase(
    private val repository: AcrWindowsBrakeTemperaturePreferencesRepository,
) {
    public operator fun invoke(): Flow<String> = repository.observeOverheatReadoutText()
}
