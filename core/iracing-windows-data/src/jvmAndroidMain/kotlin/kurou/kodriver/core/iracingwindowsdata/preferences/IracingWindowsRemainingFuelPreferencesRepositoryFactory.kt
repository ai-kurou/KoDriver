package kurou.kodriver.core.iracingwindowsdata.preferences

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelPreferencesRepository

/**
 * IracingWindowsRemainingFuelPreferences Repository の永続化実装を生成する。
 */
internal fun createIracingWindowsRemainingFuelPreferencesRepository(
    directory: String,
): IracingWindowsRemainingFuelPreferencesRepository =
    IracingWindowsRemainingFuelPreferencesRepositoryImpl(
        createIracingWindowsRemainingFuelPreferencesDataStore(directory),
    )
