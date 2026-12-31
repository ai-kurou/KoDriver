package kurou.kodriver.domain.iracingwindows.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.model.ReadoutItemKey

public interface IracingWindowsVehicleApproachPreferencesRepository {
    public suspend fun resetToDefault()

    public fun observeEnabledStates(): Flow<Map<ReadoutItemKey, Boolean>>

    public suspend fun saveEnabledState(
        key: ReadoutItemKey,
        enabled: Boolean,
    )

    public fun observeSustainedDurationSeconds(): Flow<Int>

    public suspend fun saveSustainedDurationSeconds(seconds: Int)

    public fun observeSkipFirstLap(): Flow<Boolean>

    public suspend fun saveSkipFirstLap(skip: Boolean)
}
