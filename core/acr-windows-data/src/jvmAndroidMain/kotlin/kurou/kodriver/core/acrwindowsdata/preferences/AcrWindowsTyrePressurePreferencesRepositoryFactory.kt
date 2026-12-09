package kurou.kodriver.core.acrwindowsdata.preferences

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * AcrWindowsTyrePressurePreferences Repository の永続化実装を生成する。
 */
internal fun createAcrWindowsTyrePressurePreferencesRepository(
    directory: String,
    scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
): AcrWindowsTyrePressurePreferencesRepositoryImpl =
    AcrWindowsTyrePressurePreferencesRepositoryImpl(
        dataStore = createAcrWindowsTyrePressurePreferencesDataStore(directory, scope),
    )
