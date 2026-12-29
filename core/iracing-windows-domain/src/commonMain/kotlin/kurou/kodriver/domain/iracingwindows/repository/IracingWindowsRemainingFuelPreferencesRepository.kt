package kurou.kodriver.domain.iracingwindows.repository

import kotlinx.coroutines.flow.Flow

public interface IracingWindowsRemainingFuelPreferencesRepository {
    public suspend fun resetToDefault()

    public fun observeThresholdPercent(): Flow<Int>

    public suspend fun saveThresholdPercent(percent: Int)

    public fun observeReadoutText(): Flow<String>

    public suspend fun saveReadoutText(text: String)
}
