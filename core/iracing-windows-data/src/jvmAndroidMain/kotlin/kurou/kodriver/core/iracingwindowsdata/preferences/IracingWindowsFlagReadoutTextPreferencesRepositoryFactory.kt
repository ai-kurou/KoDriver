package kurou.kodriver.core.iracingwindowsdata.preferences

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagReadoutTextPreferencesRepository

/** IracingWindowsFlagReadoutTextPreferences Repository の永続化実装を生成する。 */
internal fun createIracingWindowsFlagReadoutTextPreferencesRepository(
    directory: String,
): IracingWindowsFlagReadoutTextPreferencesRepository =
    IracingWindowsFlagReadoutTextPreferencesRepositoryImpl(
        createIracingWindowsFlagReadoutTextPreferencesDataStore(directory),
    )
