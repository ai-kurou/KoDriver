package kurou.kodriver.core.iracingwindowsdata.preferences

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachPreferencesRepository

/** IracingWindowsVehicleApproachPreferences Repository の永続化実装を生成する。 */
internal fun createIracingWindowsVehicleApproachPreferencesRepository(
    directory: String,
): IracingWindowsVehicleApproachPreferencesRepository =
    IracingWindowsVehicleApproachPreferencesRepositoryImpl(
        createIracingWindowsVehicleApproachPreferencesDataStore(directory),
    )
