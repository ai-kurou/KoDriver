package kurou.kodriver.domain.acrwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository

/** ACR のコースを何等分した位置で読み上げるかを監視する。 */
public class ObserveAcrWindowsStageProgressDivisionsUseCase(
    private val repository: AcrWindowsRemainingDistancePreferencesRepository,
) {
    public operator fun invoke(): Flow<Int> = repository.observeProgressDivisions()
}
