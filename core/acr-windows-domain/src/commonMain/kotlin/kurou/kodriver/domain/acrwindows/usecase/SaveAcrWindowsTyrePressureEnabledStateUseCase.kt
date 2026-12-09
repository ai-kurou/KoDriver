package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressurePreferencesRepository
import kurou.kodriver.domain.model.ReadoutItemKey

/** ACR のタイヤ空気圧警告の有効状態を保存する。 */
public class SaveAcrWindowsTyrePressureEnabledStateUseCase(
    private val repository: AcrWindowsTyrePressurePreferencesRepository,
) {
    public suspend operator fun invoke(
        key: ReadoutItemKey,
        enabled: Boolean,
    ): Unit = repository.saveEnabledState(key, enabled)
}
