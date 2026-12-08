package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressurePreferencesRepository
import kurou.kodriver.domain.model.PressureKpa

/** ACR のタイヤ空気圧上昇警告の閾値を保存する。 */
public class SaveAcrWindowsTyrePressureHighThresholdUseCase(
    private val repository: AcrWindowsTyrePressurePreferencesRepository,
) {
    public suspend operator fun invoke(pressure: PressureKpa): Unit = repository.saveHighThresholdKpa(pressure)
}
