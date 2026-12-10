package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressurePreferencesRepository
import kurou.kodriver.domain.model.PressureKpa

/** ACR のタイヤ空気圧低下警告の閾値を保存する。 */
public class SaveAcrWindowsTyrePressureLowThresholdUseCase(
    private val repository: AcrWindowsTyrePressurePreferencesRepository,
) {
    public suspend operator fun invoke(pressure: PressureKpa): Unit = repository.saveLowThresholdKpa(pressure)
}
