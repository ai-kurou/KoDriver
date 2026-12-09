package kurou.kodriver.data.preferences

import kurou.kodriver.domain.repository.AutoSwitchSimulatorEnabledPreferencesRepository

/** AutoSwitchSimulatorEnabledPreferences Repository の永続化実装を生成する。 */
internal fun createAutoSwitchSimulatorEnabledPreferencesRepository(
    directory: String,
): AutoSwitchSimulatorEnabledPreferencesRepository =
    AutoSwitchSimulatorEnabledPreferencesRepositoryImpl(createAutoSwitchSimulatorEnabledPreferencesDataStore(directory))
