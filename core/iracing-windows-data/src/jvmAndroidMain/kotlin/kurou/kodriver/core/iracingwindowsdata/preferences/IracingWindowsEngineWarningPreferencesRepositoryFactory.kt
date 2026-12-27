package kurou.kodriver.core.iracingwindowsdata.preferences

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsEngineWarningPreferencesRepository

/**
 * IracingWindowsEngineWarningPreferences Repository の永続化実装を生成する。
 */
internal fun createIracingWindowsEngineWarningPreferencesRepository(
    directory: String,
): IracingWindowsEngineWarningPreferencesRepository =
    IracingWindowsEngineWarningPreferencesRepositoryImpl(
        createIracingWindowsEngineWarningPreferencesDataStore(directory),
    )
