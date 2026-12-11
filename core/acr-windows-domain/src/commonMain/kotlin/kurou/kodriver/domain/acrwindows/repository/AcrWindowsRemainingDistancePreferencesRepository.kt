package kurou.kodriver.domain.acrwindows.repository

import kotlinx.coroutines.flow.Flow

/** ACR のステージ残り距離の読み上げ距離と、コースを等分した位置の読み上げ（等分数）、各読み上げ文言を永続化する。 */
public interface AcrWindowsRemainingDistancePreferencesRepository {
    public suspend fun resetToDefault()

    public fun observeThresholdMeters(): Flow<Int>

    public suspend fun saveThresholdMeters(meters: Int)

    public fun observeProgressDivisions(): Flow<Int>

    public suspend fun saveProgressDivisions(divisions: Int)

    public fun observeDistanceReadoutText(): Flow<String>

    public suspend fun saveDistanceReadoutText(text: String)

    public fun observeProgressReadoutText(): Flow<String>

    public suspend fun saveProgressReadoutText(text: String)
}
