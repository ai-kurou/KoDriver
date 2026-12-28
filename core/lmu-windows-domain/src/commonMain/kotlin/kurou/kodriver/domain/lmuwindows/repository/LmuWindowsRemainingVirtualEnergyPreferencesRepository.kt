package kurou.kodriver.domain.lmuwindows.repository

import kotlinx.coroutines.flow.Flow

public interface LmuWindowsRemainingVirtualEnergyPreferencesRepository {
    public suspend fun resetToDefault()

    public fun observeThresholdPercent(): Flow<Int>

    public suspend fun saveThresholdPercent(percent: Int)

    public fun observeReadoutText(): Flow<String>

    public suspend fun saveReadoutText(text: String)
}
