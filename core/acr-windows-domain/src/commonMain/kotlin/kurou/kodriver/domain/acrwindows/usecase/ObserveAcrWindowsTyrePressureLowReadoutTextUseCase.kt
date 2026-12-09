package kurou.kodriver.domain.acrwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressureReadoutTextPreferencesRepository

/** ACR のタイヤ空気圧低下警告の読み上げ文言を監視する。 */
public class ObserveAcrWindowsTyrePressureLowReadoutTextUseCase(
    private val repository: AcrWindowsTyrePressureReadoutTextPreferencesRepository,
) {
    public operator fun invoke(): Flow<String> = repository.observeLowReadoutText()
}
