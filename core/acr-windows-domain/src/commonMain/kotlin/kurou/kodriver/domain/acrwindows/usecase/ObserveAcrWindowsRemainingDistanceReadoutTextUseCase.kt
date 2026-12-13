package kurou.kodriver.domain.acrwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository

/** ACR の残り距離の読み上げ文言を監視する。 */
public class ObserveAcrWindowsRemainingDistanceReadoutTextUseCase(
    private val repository: AcrWindowsRemainingDistancePreferencesRepository,
) {
    public operator fun invoke(): Flow<String> = repository.observeDistanceReadoutText()
}
