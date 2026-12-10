package kurou.kodriver.core.acrwindowsdata.preferences

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository

/**
 * AcrWindowsBrakeTemperaturePreferences Repository の永続化実装を生成する。
 */
internal fun createAcrWindowsBrakeTemperaturePreferencesRepository(
    directory: String,
    scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
): AcrWindowsBrakeTemperaturePreferencesRepository =
    AcrWindowsBrakeTemperaturePreferencesRepositoryImpl(
        dataStore = createAcrWindowsBrakeTemperaturePreferencesDataStore(directory, scope),
    )
