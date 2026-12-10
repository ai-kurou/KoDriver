package kurou.kodriver.core.acrwindowsdata.preferences

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository

/**
 * AcrWindowsRemainingDistancePreferences Repository の永続化実装を生成する。
 */
internal fun createAcrWindowsRemainingDistancePreferencesRepository(
    directory: String,
    scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
): AcrWindowsRemainingDistancePreferencesRepository =
    AcrWindowsRemainingDistancePreferencesRepositoryImpl(
        dataStore = createAcrWindowsRemainingDistancePreferencesDataStore(directory, scope),
    )
