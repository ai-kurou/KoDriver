package kurou.kodriver.core.iracingwindowsdata.preferences

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFfbClippingPreferencesRepository

/**
 * IracingWindowsFfbClippingPreferences Repository の永続化実装を生成する。
 */
internal fun createIracingWindowsFfbClippingPreferencesRepository(
    directory: String,
): IracingWindowsFfbClippingPreferencesRepository =
    IracingWindowsFfbClippingPreferencesRepositoryImpl(createIracingWindowsFfbClippingPreferencesDataStore(directory))
