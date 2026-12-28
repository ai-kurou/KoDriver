package kurou.kodriver.core.iracingwindowsdata.preferences

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelLapsPreferencesRepository

/**
 * IracingWindowsRemainingFuelLapsPreferences Repository の永続化実装を生成する。
 */
internal fun createIracingWindowsRemainingFuelLapsPreferencesRepository(
    directory: String,
): IracingWindowsRemainingFuelLapsPreferencesRepository =
    IracingWindowsRemainingFuelLapsPreferencesRepositoryImpl(
        createIracingWindowsRemainingFuelLapsPreferencesDataStore(directory),
    )
