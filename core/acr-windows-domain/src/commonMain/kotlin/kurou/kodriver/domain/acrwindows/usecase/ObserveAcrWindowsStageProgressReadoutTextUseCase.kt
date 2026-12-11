package kurou.kodriver.domain.acrwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository

/** ACR のコースの区切りの読み上げ文言を監視する。 */
public class ObserveAcrWindowsStageProgressReadoutTextUseCase(
    private val repository: AcrWindowsRemainingDistancePreferencesRepository,
) {
    public operator fun invoke(): Flow<String> = repository.observeProgressReadoutText()
}
