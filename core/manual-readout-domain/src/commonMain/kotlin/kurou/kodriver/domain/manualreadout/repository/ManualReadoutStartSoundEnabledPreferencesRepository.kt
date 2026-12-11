package kurou.kodriver.domain.manualreadout.repository

import kotlinx.coroutines.flow.Flow

public interface ManualReadoutStartSoundEnabledPreferencesRepository {
    public fun observeManualReadoutStartSoundEnabled(): Flow<Boolean>

    public suspend fun saveManualReadoutStartSoundEnabled(enabled: Boolean)

    public suspend fun resetToDefault()
}
