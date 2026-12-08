package kurou.kodriver.core.acrwindowsdata.preferences

/**
 * AcrWindowsTyrePressurePreferences Repository の永続化実装を生成する。
 */
internal fun createAcrWindowsTyrePressurePreferencesRepository(
    directory: String,
): AcrWindowsTyrePressurePreferencesRepositoryImpl =
    AcrWindowsTyrePressurePreferencesRepositoryImpl(
        dataStore = createAcrWindowsTyrePressurePreferencesDataStore(directory),
    )
