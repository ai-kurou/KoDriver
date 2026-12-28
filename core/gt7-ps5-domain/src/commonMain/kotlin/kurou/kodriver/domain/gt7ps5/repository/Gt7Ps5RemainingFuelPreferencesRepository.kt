package kurou.kodriver.domain.gt7ps5.repository

import kotlinx.coroutines.flow.Flow

public interface Gt7Ps5RemainingFuelPreferencesRepository {
    public suspend fun resetToDefault()

    public fun observeThresholdPercent(): Flow<Int>

    public suspend fun saveThresholdPercent(percent: Int)

    public fun observeReadoutText(): Flow<String>

    public suspend fun saveReadoutText(text: String)
}
