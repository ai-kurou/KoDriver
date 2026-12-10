package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository

/** ACR のステージ残り距離の読み上げ距離（メートル）を保存する。 */
public class SaveAcrWindowsRemainingDistanceThresholdUseCase(
    private val repository: AcrWindowsRemainingDistancePreferencesRepository,
) {
    public suspend operator fun invoke(meters: Int): Unit = repository.saveThresholdMeters(meters)
}
