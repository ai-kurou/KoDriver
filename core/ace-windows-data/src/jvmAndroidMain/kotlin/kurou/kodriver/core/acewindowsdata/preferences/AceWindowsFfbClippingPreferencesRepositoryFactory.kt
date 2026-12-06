package kurou.kodriver.core.acewindowsdata.preferences

import kurou.kodriver.domain.acewindows.repository.AceWindowsFfbClippingPreferencesRepository

/**
 * AceWindowsFfbClippingPreferences Repository の永続化実装を生成する。
 */
internal fun createAceWindowsFfbClippingPreferencesRepository(
    directory: String,
): AceWindowsFfbClippingPreferencesRepository =
    AceWindowsFfbClippingPreferencesRepositoryImpl(
        dataStore = createAceWindowsFfbClippingPreferencesDataStore(directory),
    )
