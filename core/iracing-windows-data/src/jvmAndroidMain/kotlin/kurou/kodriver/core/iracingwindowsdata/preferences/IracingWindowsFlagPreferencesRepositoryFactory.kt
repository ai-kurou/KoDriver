package kurou.kodriver.core.iracingwindowsdata.preferences

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagPreferencesRepository

/** IracingWindowsFlagPreferences Repository の永続化実装を生成する。 */
internal fun createIracingWindowsFlagPreferencesRepository(directory: String): IracingWindowsFlagPreferencesRepository =
    IracingWindowsFlagPreferencesRepositoryImpl(createIracingWindowsFlagPreferencesDataStore(directory))
