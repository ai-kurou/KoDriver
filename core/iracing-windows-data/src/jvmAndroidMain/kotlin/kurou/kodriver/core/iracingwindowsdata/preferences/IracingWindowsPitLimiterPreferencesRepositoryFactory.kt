package kurou.kodriver.core.iracingwindowsdata.preferences

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsPitLimiterPreferencesRepository

/**
 * IracingWindowsPitLimiterPreferences Repository の永続化実装を生成する。
 */
internal fun createIracingWindowsPitLimiterPreferencesRepository(
    directory: String,
): IracingWindowsPitLimiterPreferencesRepository =
    IracingWindowsPitLimiterPreferencesRepositoryImpl(createIracingWindowsPitLimiterPreferencesDataStore(directory))
