package kurou.kodriver.domain.acrwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository

/** ACR のステージ残り距離の読み上げ距離（メートル）を監視する。 */
public class ObserveAcrWindowsRemainingDistanceThresholdUseCase(
    private val repository: AcrWindowsRemainingDistancePreferencesRepository,
) {
    public operator fun invoke(): Flow<Int> = repository.observeThresholdMeters()
}
