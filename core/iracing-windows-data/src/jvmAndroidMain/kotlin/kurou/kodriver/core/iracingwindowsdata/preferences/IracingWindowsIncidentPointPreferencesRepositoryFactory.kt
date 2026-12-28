package kurou.kodriver.core.iracingwindowsdata.preferences

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsIncidentPointPreferencesRepository

/**
 * IracingWindowsIncidentPointPreferences Repository の永続化実装を生成する。
 */
internal fun createIracingWindowsIncidentPointPreferencesRepository(
    directory: String,
): IracingWindowsIncidentPointPreferencesRepository =
    IracingWindowsIncidentPointPreferencesRepositoryImpl(
        createIracingWindowsIncidentPointPreferencesDataStore(directory),
    )
