package kurou.kodriver.core.iracingwindowsdata.preferences

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsMyBestLapPreferencesRepository

/**
 * IracingWindowsMyBestLapPreferences Repository の永続化実装を生成する。
 */
internal fun createIracingWindowsMyBestLapPreferencesRepository(
    directory: String,
): IracingWindowsMyBestLapPreferencesRepository =
    IracingWindowsMyBestLapPreferencesRepositoryImpl(createIracingWindowsMyBestLapPreferencesDataStore(directory))
