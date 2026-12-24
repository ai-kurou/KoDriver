package kurou.kodriver.core.iracingwindowsdata.preferences

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachReadoutTextPreferencesRepository

/** IracingWindowsVehicleApproachReadoutTextPreferences Repository の永続化実装を生成する。 */
internal fun createIracingWindowsVehicleApproachReadoutTextPreferencesRepository(
    directory: String,
): IracingWindowsVehicleApproachReadoutTextPreferencesRepository =
    IracingWindowsVehicleApproachReadoutTextPreferencesRepositoryImpl(
        createIracingWindowsVehicleApproachReadoutTextPreferencesDataStore(directory),
    )
