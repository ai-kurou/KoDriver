package kurou.kodriver.domain.iracingwindows.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentPointTarget

public interface IracingWindowsIncidentPointPreferencesRepository {
    public suspend fun resetToDefault()

    public fun observeReadoutText(): Flow<String>

    public suspend fun saveReadoutText(text: String)

    public fun observeTarget(): Flow<IracingWindowsIncidentPointTarget>

    public suspend fun saveTarget(target: IracingWindowsIncidentPointTarget)
}
