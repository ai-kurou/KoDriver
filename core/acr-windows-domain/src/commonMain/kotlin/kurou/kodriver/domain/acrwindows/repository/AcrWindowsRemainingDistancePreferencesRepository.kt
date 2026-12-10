package kurou.kodriver.domain.acrwindows.repository

import kotlinx.coroutines.flow.Flow

/** ACR のステージ残り距離の読み上げ距離を永続化する。 */
public interface AcrWindowsRemainingDistancePreferencesRepository {
    public suspend fun resetToDefault()

    public fun observeThresholdMeters(): Flow<Int>

    public suspend fun saveThresholdMeters(meters: Int)
}
