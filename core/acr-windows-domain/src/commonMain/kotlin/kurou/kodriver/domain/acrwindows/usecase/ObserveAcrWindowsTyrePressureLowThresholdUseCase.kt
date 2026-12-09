package kurou.kodriver.domain.acrwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressurePreferencesRepository
import kurou.kodriver.domain.model.PressureKpa

/** ACR のタイヤ空気圧低下警告の閾値を監視する。 */
public class ObserveAcrWindowsTyrePressureLowThresholdUseCase(
    private val repository: AcrWindowsTyrePressurePreferencesRepository,
) {
    public operator fun invoke(): Flow<PressureKpa> = repository.observeLowThresholdKpa()
}
