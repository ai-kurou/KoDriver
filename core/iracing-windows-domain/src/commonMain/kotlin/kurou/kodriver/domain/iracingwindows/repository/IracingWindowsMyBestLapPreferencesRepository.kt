package kurou.kodriver.domain.iracingwindows.repository

import kotlinx.coroutines.flow.Flow

public interface IracingWindowsMyBestLapPreferencesRepository {
    public suspend fun resetToDefault()

    public fun observeReadoutText(): Flow<String>

    public suspend fun saveReadoutText(text: String)
}
