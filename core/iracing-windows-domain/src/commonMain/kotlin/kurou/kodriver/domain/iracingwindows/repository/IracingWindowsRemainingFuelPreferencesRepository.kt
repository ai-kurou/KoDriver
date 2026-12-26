package kurou.kodriver.domain.iracingwindows.repository

import kotlinx.coroutines.flow.Flow

public interface IracingWindowsRemainingFuelPreferencesRepository {
    public suspend fun resetToDefault()

    public fun observeThresholdPercentage(): Flow<Int>

    public suspend fun saveThresholdPercentage(percentage: Int)

    public fun observeReadoutText(): Flow<String>

    public suspend fun saveReadoutText(text: String)
}
