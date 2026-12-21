package kurou.kodriver.core.lmuwindowsdata.preferences

import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFfbClippingPreferencesRepository

/**
 * LmuWindowsFfbClippingPreferences Repository の永続化実装を生成する。
 */
internal fun createLmuWindowsFfbClippingPreferencesRepository(
    directory: String,
): LmuWindowsFfbClippingPreferencesRepository =
    LmuWindowsFfbClippingPreferencesRepositoryImpl(
        dataStore = createLmuWindowsFfbClippingPreferencesDataStore(directory),
    )
