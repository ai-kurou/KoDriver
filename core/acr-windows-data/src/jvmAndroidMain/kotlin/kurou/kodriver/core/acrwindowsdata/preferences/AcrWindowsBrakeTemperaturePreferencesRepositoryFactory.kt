package kurou.kodriver.core.acrwindowsdata.preferences

import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository

/**
 * AcrWindowsBrakeTemperaturePreferences Repository の永続化実装を生成する。
 */
internal fun createAcrWindowsBrakeTemperaturePreferencesRepository(
    directory: String,
): AcrWindowsBrakeTemperaturePreferencesRepository =
    AcrWindowsBrakeTemperaturePreferencesRepositoryImpl(
        dataStore = createAcrWindowsBrakeTemperaturePreferencesDataStore(directory),
    )
