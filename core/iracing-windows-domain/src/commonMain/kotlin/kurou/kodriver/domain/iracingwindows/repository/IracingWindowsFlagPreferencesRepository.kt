package kurou.kodriver.domain.iracingwindows.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.model.ReadoutItemKey

public interface IracingWindowsFlagPreferencesRepository {
    public suspend fun resetToDefault()

    public fun observeFlagEnabledStates(): Flow<Map<ReadoutItemKey, Boolean>>

    public suspend fun saveFlagEnabledState(
        key: ReadoutItemKey,
        enabled: Boolean,
    )
}
