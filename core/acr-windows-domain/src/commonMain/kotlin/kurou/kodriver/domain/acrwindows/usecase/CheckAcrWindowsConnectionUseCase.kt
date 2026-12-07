package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository

public class CheckAcrWindowsConnectionUseCase(
    private val repository: AcrWindowsVehicleRepository,
) {
    public suspend operator fun invoke(): Boolean = repository.isConnected()
}
